package ru.gamestore.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.gamestore.model.*;
import ru.gamestore.model.enums.*;
import ru.gamestore.repository.*;
import ru.gamestore.dto.ReviewForm;
import ru.gamestore.service.ReviewService;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Наполняет базу данных демо-данными при первом запуске:
 * пользователи, товары всех платформ, акции и отзывы.
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PromotionRepository promotionRepository;
    private final ReviewRepository reviewRepository;
    private final PasswordEncoder passwordEncoder;
    private final ReviewService reviewService;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;


    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) return;

        // ---- Пользователи ----
        User admin = new User(adminEmail, passwordEncoder.encode(adminPassword), "Администратор", Role.ROLE_ADMIN);
        User user = new User("user@example.ru", passwordEncoder.encode("user123"), "Иван Петров", Role.ROLE_USER);
        user.setBonusBalance(500);
        userRepository.save(admin);
        userRepository.save(user);

        // ---- Акции ----
        Promotion newYear = new Promotion();
        newYear.setTitle("Новогодние скидки");
        newYear.setDescription("До -30% на игры и консоли в праздничной акции «Новый год»!");
        newYear.setDiscountPercent(30);
        newYear.setBannerImage("banner-newyear.svg");
        newYear.setValidFrom(LocalDate.now().minusDays(5));
        newYear.setValidUntil(LocalDate.now().plusDays(30));
        newYear.setActive(true);
        promotionRepository.save(newYear);

        Promotion halloween = new Promotion();
        halloween.setTitle("Хэллоуин");
        halloween.setDescription("Страшно выгодно: хорроры и ужастики со скидкой 20%");
        halloween.setDiscountPercent(20);
        halloween.setBannerImage("banner-halloween.svg");
        halloween.setValidFrom(LocalDate.now().minusDays(10));
        halloween.setValidUntil(LocalDate.now().plusDays(10));
        halloween.setActive(false); // включается в админ-панели
        promotionRepository.save(halloween);

        // ---- Товары: Sony PlayStation ----
        Product ps5 = product("PlayStation 5 Slim Digital Edition", Platform.PLAYSTATION, Category.CONSOLE,
                new BigDecimal("54990"), "Игровая консоль Sony PlayStation 5 Slim без дисковода. Скорость загрузок SSD, графика 4K, тактильный геймпад DualSense.",
                "18+", "—", "Русский", 12, 5, "ps5-1.svg,ps5-2.svg");
        Product ps5Pro = product("PlayStation 5 Pro", Platform.PLAYSTATION, Category.CONSOLE,
                new BigDecimal("84990"), "Самая мощная консоль PlayStation: улучшенный GPU, трассировка лучей, 2 ТБ SSD.",
                "18+", "—", "Русский", 4, 7, "ps5-1.svg,ps5-3.svg");
        Product spiderMan2 = product("Marvel's Spider-Man 2", Platform.PLAYSTATION, Category.GAME,
                new BigDecimal("5990"), "Питер Паркер и Майлз Моралес снова защищают Нью-Йорк. Эксклюзив для PlayStation 5.",
                "16+", "Экшен", "Русский", 25, 10, "game-ps-1.svg,game-ps-2.svg");
        Product gow = product("God of War Ragnarök", Platform.PLAYSTATION, Category.GAME,
                new BigDecimal("4490"), "Кратос и Атрей отправляются в девять миров, чтобы предотвратить Рагнарёк.",
                "18+", "Экшен", "Русский", 18, 8, "game-ps-2.svg,game-ps-1.svg");
        Product psn1000 = product("Карта оплаты PSN 1000 ₽", Platform.PLAYSTATION, Category.PAYCARD,
                new BigDecimal("1050"), "Подарочная карта PlayStation Store номиналом 1000 рублей.",
                "0+", "—", "—", 40, 2, "card-ps.svg");
        Product psn5000 = product("Карта оплаты PSN 5000 ₽", Platform.PLAYSTATION, Category.PAYCARD,
                new BigDecimal("5150"), "Подарочная карта PlayStation Store номиналом 5000 рублей.",
                "0+", "—", "—", 30, 2, "card-ps.svg");
        saveAll(ps5, ps5Pro, spiderMan2, gow, psn1000, psn5000);
        spiderMan2.getPromotions().add(newYear);
        gow.getPromotions().add(halloween);
        productRepository.save(spiderMan2);
        productRepository.save(gow);

        // ---- Товары: Microsoft Xbox ----
        Product xsx = product("Xbox Series X 1TB", Platform.XBOX, Category.CONSOLE,
                new BigDecimal("52990"), "Флагманская консоль Microsoft: 12 терафлопс, быстрая загрузка, Game Pass в комплекте на 1 месяц.",
                "18+", "—", "Русский", 10, 6, "xbox-1.svg,xbox-2.svg");
        Product xss = product("Xbox Series S 512GB", Platform.XBOX, Category.CONSOLE,
                new BigDecimal("31990"), "Компактная цифровая консоль для игр в 1440p.",
                "18+", "—", "Русский", 15, 5, "xbox-2.svg,xbox-1.svg");
        Product halo = product("Halo Infinite", Platform.XBOX, Category.GAME,
                new BigDecimal("3490"), "Мастер Чиф возвращается: открытый мир Zeta Halo и мультиплеер.",
                "16+", "Шутер", "Английский", 22, 8, "game-xbox-1.svg,game-xbox-2.svg");
        Product forza = product("Forza Horizon 5", Platform.XBOX, Category.GAME,
                new BigDecimal("3990"), "Гонки по открытым просторам Мексики: сотни машин и бескрайние пейзажи.",
                "0+", "Гонки", "Русский", 20, 8, "game-xbox-2.svg,game-xbox-1.svg");
        Product gpu = product("Карта оплаты Xbox Game Pass Ultimate 3 мес.", Platform.XBOX, Category.PAYCARD,
                new BigDecimal("2990"), "Подписка Game Pass Ultimate: сотни игр, облачный гейминг, Xbox Live Gold.",
                "0+", "—", "—", 35, 3, "card-xbox.svg");
        saveAll(xsx, xss, halo, forza, gpu);
        forza.getPromotions().add(newYear);
        halo.getPromotions().add(halloween);
        productRepository.save(forza);
        productRepository.save(halo);

        // ---- Товары: Nintendo ----
        Product switchOled = product("Nintendo Switch OLED", Platform.NINTENDO, Category.CONSOLE,
                new BigDecimal("36990"), "Консоль с ярким OLED-экраном 7 дюймов: играйте дома и на ходу.",
                "6+", "—", "Русский", 14, 4, "switch-1.svg,switch-2.svg");
        Product zelda = product("The Legend of Zelda: Tears of the Kingdom", Platform.NINTENDO, Category.GAME,
                new BigDecimal("5290"), "Новое большое приключение Линка в Хайруле — стройте, летайте, исследуйте.",
                "12+", "Приключение", "Русский", 16, 5, "game-nin-1.svg,game-nin-2.svg");
        Product marioKart = product("Mario Kart 8 Deluxe", Platform.NINTENDO, Category.GAME,
                new BigDecimal("4390"), "Легендарные гонки с Марио и друзьями — идеально для компании.",
                "0+", "Гонки", "Русский", 30, 7, "game-nin-2.svg,game-nin-1.svg");
        Product eshop = product("Карта оплаты Nintendo eShop 2000 ₽", Platform.NINTENDO, Category.PAYCARD,
                new BigDecimal("2090"), "Пополнение баланса Nintendo eShop на 2000 рублей.",
                "0+", "—", "—", 25, 2, "card-nin.svg");
        saveAll(switchOled, zelda, marioKart, eshop);
        marioKart.getPromotions().add(newYear);
        productRepository.save(marioKart);

        // ---- Отзывы ----
        reviewService.rate(admin, spiderMan2.getId(), review(5, "Игра года! Летать по Нью-Йорку в костюмах — чистое удовольствие."));
        reviewService.rate(user, spiderMan2.getId(), review(4, "Отличный сюжет, но боссов хотелось бы побольше."));
        reviewService.rate(user, gow.getId(), review(5, "Атмосферно, красиво, музыка отдельный шедевр."));
        reviewService.rate(admin, forza.getId(), review(5, "Лучшая гонка в истории Xbox, десятки часов удовольствия."));
    }

    private ReviewForm review(int rating, String comment) {
        ReviewForm form = new ReviewForm();
        form.setRating(rating);
        form.setComment(comment);
        return form;
    }

    private Product product(String name, Platform platform, Category category, BigDecimal price,
                            String description, String ageRating, String genre, String language,
                            int stock, int bonusPercent, String photos) {
        Product p = new Product();
        p.setName(name);
        p.setPlatform(platform);
        p.setCategory(category);
        p.setPrice(price);
        p.setDescription(description);
        p.setAgeRating(ageRating);
        p.setGenre(genre);
        p.setLanguage(language);
        p.setStock(stock);
        p.setBonusPercent(bonusPercent);
        p.setPhotos(photos);
        return p;
    }

    private void saveAll(Product... products) {
        for (Product p : products) productRepository.save(p);
    }
}
