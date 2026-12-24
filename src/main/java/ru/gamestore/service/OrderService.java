package ru.gamestore.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.gamestore.model.*;
import ru.gamestore.model.enums.OrderStatus;
import ru.gamestore.repository.OrderRepository;
import ru.gamestore.repository.UserRepository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Оформление заказа и история покупок. Начисление и списание бонусов.
 */
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final UserService userService;
    private final UserRepository userRepository;

    /**
     * Оплата корзины: создаётся заказ, уменьшается наличие на складе,
     * начисляются бонусы. Часть суммы можно оплатить бонусами.
     */
    @Transactional
    public Order checkout(User user, boolean useBonus) {
        List<CartItem> cart = cartService.getCart(user);
        if (cart.isEmpty()) {
            throw new IllegalArgumentException("Корзина пуста");
        }

        double total = cart.stream().mapToDouble(CartItem::getSum).sum();

        int bonusSpent = 0;
        if (useBonus && user.getBonusBalance() > 0) {
            bonusSpent = (int) Math.min(user.getBonusBalance(), Math.floor(total / 2)); // не больше половины суммы
        }
        double payable = total - bonusSpent;

        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.PAID);
        order.setTotal(BigDecimal.valueOf(payable).setScale(2, java.math.RoundingMode.HALF_UP));
        order.setBonusSpent(bonusSpent);

        int bonusEarned = 0;
        for (CartItem item : cart) {
            Product product = item.getProduct();
            if (product.getStock() < item.getQuantity()) {
                throw new IllegalArgumentException("«" + product.getName() + "»: на складе осталось "
                        + product.getStock() + " шт., нужно " + item.getQuantity());
            }
            product.setStock(product.getStock() - item.getQuantity());

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(item.getQuantity());
            orderItem.setPrice(product.getDiscountedPrice());
            order.getItems().add(orderItem);

            bonusEarned += (int) Math.round(product.getDiscountedPrice().doubleValue()
                    * product.getBonusPercent() / 100) * item.getQuantity();
        }

        order.setBonusEarned(bonusEarned);
        orderRepository.save(order);

        userService.spendBonus(user, bonusSpent);
        userService.addBonus(user, bonusEarned);
        cartService.clear(user);

        return order;
    }

    /** История покупок пользователя. */
    public List<Order> getOrderHistory(User user) {
        return orderRepository.findByUserOrderByCreatedAtDesc(user);
    }

    /** Последний заказ — показывается в личном кабинете как «текущая покупка». */
    public Order getLastOrder(User user) {
        List<Order> history = getOrderHistory(user);
        return history.isEmpty() ? null : history.get(0);
    }
}
