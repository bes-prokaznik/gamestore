package ru.gamestore.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.gamestore.model.CartItem;
import ru.gamestore.model.Product;
import ru.gamestore.model.User;
import ru.gamestore.repository.CartItemRepository;

import java.util.List;

/**
 * Корзина покупателя.
 */
@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductService productService;

    public List<CartItem> getCart(User user) {
        List<CartItem> cart = cartItemRepository.findByUser(user);
        cart.forEach(item -> productService.fillTransient(item.getProduct()));
        return cart;
    }

    public int getCount(User user) {
        return cartItemRepository.findByUser(user).stream().mapToInt(CartItem::getQuantity).sum();
    }

    /** Добавить в корзину: не больше, чем есть на складе. */
    @Transactional
    public void addToCart(User user, Long productId, int quantity) {
        Product product = productService.getById(productId);
        if (product.getStock() <= 0) {
            throw new IllegalArgumentException("Товара нет в наличии");
        }
        CartItem item = cartItemRepository.findByUserAndProduct(user, product).orElse(null);
        int already = item == null ? 0 : item.getQuantity();
        int free = product.getStock() - already;
        if (free <= 0) {
            throw new IllegalArgumentException(
                    "В корзину больше не помещается — на складе " + product.getStock() + " шт.");
        }
        int add = Math.max(1, Math.min(quantity, free));
        if (item == null) {
            item = new CartItem();
            item.setUser(user);
            item.setProduct(product);
            item.setQuantity(add);
        } else {
            item.setQuantity(item.getQuantity() + add);
        }
        cartItemRepository.save(item);
    }

    /** Удалить позицию из корзины. */
    @Transactional
    public void removeFromCart(User user, Long productId) {
        Product product = productService.getById(productId);
        cartItemRepository.findByUserAndProduct(user, product).ifPresent(cartItemRepository::delete);
    }

    /** Изменить количество позиции. */
    @Transactional
    public void changeQuantity(User user, Long productId, int quantity) {
        Product product = productService.getById(productId);
        CartItem item = cartItemRepository.findByUserAndProduct(user, product).orElse(null);
        if (item == null) return;
        if (quantity <= 0 || product.getStock() <= 0) {
            cartItemRepository.delete(item);
        } else {
            item.setQuantity(Math.min(quantity, product.getStock()));
            cartItemRepository.save(item);
        }
    }

    public double getTotal(User user) {
        return getCart(user).stream().mapToDouble(CartItem::getSum).sum();
    }

    @Transactional
    public void clear(User user) {
        cartItemRepository.deleteByUser(user);
    }
}
