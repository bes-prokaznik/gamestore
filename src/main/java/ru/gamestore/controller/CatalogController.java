package ru.gamestore.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import ru.gamestore.model.Product;
import ru.gamestore.model.User;
import ru.gamestore.model.enums.Category;
import ru.gamestore.model.enums.Platform;
import ru.gamestore.service.CartService;
import ru.gamestore.service.ProductService;
import ru.gamestore.service.UserService;

import java.util.ArrayList;
import java.util.List;

/**
 * Каталог товаров.
 * Заголовок каталога — платформа (Sony PlayStation, Microsoft Xbox, Nintendo),
 * столбец — категория (Консоли, Игры, Карты оплаты).
 * Фильтры: возрастной рейтинг, жанр, язык, наличие в магазине.
 * Сортировка: по алфавиту, по цене, по наличию.
 */
@Controller
@RequiredArgsConstructor
public class CatalogController {

    private final ProductService productService;
    private final CartService cartService;
    private final UserService userService;

    @GetMapping("/catalog")
    public String catalogAll(Authentication auth, Model model,
                             @org.springframework.web.bind.annotation.RequestParam(required = false) Platform platform,
                             @org.springframework.web.bind.annotation.RequestParam(required = false) Category category,
                             @org.springframework.web.bind.annotation.RequestParam(required = false) String ageRating,
                             @org.springframework.web.bind.annotation.RequestParam(required = false) String genre,
                             @org.springframework.web.bind.annotation.RequestParam(required = false) String language,
                             @org.springframework.web.bind.annotation.RequestParam(required = false) Integer minStock,
                             @org.springframework.web.bind.annotation.RequestParam(required = false) String search,
                             @org.springframework.web.bind.annotation.RequestParam(defaultValue = "name") String sort,
                             @org.springframework.web.bind.annotation.RequestParam(defaultValue = "1") int page) {
        return show(auth, model, platform, category, ageRating, genre, language, minStock, search, sort, page);
    }

    /** Каталог выбранной платформы: /catalog/playstation */
    @GetMapping("/catalog/{platform}")
    public String catalogPlatform(@PathVariable Platform platform, Authentication auth, Model model,
                                  @org.springframework.web.bind.annotation.RequestParam(name = "platform", required = false) String platformParam,
                                  @org.springframework.web.bind.annotation.RequestParam(required = false) Category category,
                                  @org.springframework.web.bind.annotation.RequestParam(required = false) String ageRating,
                                  @org.springframework.web.bind.annotation.RequestParam(required = false) String genre,
                                  @org.springframework.web.bind.annotation.RequestParam(required = false) String language,
                                  @org.springframework.web.bind.annotation.RequestParam(required = false) Integer minStock,
                                  @org.springframework.web.bind.annotation.RequestParam(required = false) String search,
                                  @org.springframework.web.bind.annotation.RequestParam(defaultValue = "name") String sort,
                                  @org.springframework.web.bind.annotation.RequestParam(defaultValue = "1") int page) {
        Platform effective = resolvePlatform(platform, platformParam);
        return show(auth, model, effective, category, ageRating, genre, language, minStock, search, sort, page);
    }

    /** Каталог платформы и категории: /catalog/playstation/games */
    @GetMapping("/catalog/{platform}/{category}")
    public String catalogCategory(@PathVariable Platform platform, @PathVariable Category category,
                                  Authentication auth, Model model,
                                  @org.springframework.web.bind.annotation.RequestParam(name = "platform", required = false) String platformParam,
                                  @org.springframework.web.bind.annotation.RequestParam(required = false) String ageRating,
                                  @org.springframework.web.bind.annotation.RequestParam(required = false) String genre,
                                  @org.springframework.web.bind.annotation.RequestParam(required = false) String language,
                                  @org.springframework.web.bind.annotation.RequestParam(required = false) Integer minStock,
                                  @org.springframework.web.bind.annotation.RequestParam(required = false) String search,
                                  @org.springframework.web.bind.annotation.RequestParam(defaultValue = "name") String sort,
                                  @org.springframework.web.bind.annotation.RequestParam(defaultValue = "1") int page) {
        Platform effective = resolvePlatform(platform, platformParam);
        return show(auth, model, effective, category, ageRating, genre, language, minStock, search, sort, page);
    }

    /** Платформа из формы главнее пути: пустой выбор («Любая») сбрасывает фильтр. */
    private Platform resolvePlatform(Platform pathPlatform, String platformParam) {
        if (platformParam == null) return pathPlatform;   // параметра нет в запросе — берём из пути
        if (platformParam.isBlank()) return null;         // выбрана «Любая» — сбрасываем фильтр
        return Platform.valueOf(platformParam);           // выбрана конкретная платформа
    }

    private String show(Authentication auth, Model model, Platform platform, Category category,
                        String ageRating, String genre, String language, Integer minStock,
                        String search, String sort, int page) {
        User user = null;
        if (auth != null) {
            try { user = userService.getByEmail(auth.getName()); } catch (Exception ignored) {}
        }
        if (user != null) {
            model.addAttribute("cartCount", cartService.getCount(user));
        }

        Page<Product> products = productService.search(
                platform, category, ageRating, genre, language, minStock, search, sort, page);

        model.addAttribute("products", products);
        model.addAttribute("platform", platform);
        model.addAttribute("category", category);
        model.addAttribute("platformTitle", platform == null ? "Весь каталог" : platform.getDisplayName());
        model.addAttribute("categoryTitle", category == null ? null : category.getDisplayName());
        model.addAttribute("filters", new CatalogFilters(ageRating, genre, language, minStock, search, sort));
        model.addAttribute("page", page);
        model.addAttribute("totalPages", products.getTotalPages());
        model.addAttribute("baseQuery", buildBaseQuery(platform, category));
        model.addAttribute("filterQuery", buildFilterQuery(ageRating, genre, language, minStock, search, sort));
        return "catalog";
    }

    private String buildBaseQuery(Platform platform, Category category) {
        StringBuilder sb = new StringBuilder("/catalog");
        if (platform != null) sb.append('/').append(platform.name());
        if (category != null) sb.append('/').append(category.name());
        return sb.toString();
    }

    private String buildFilterQuery(String ageRating, String genre, String language,
                                    Integer minStock, String search, String sort) {
        List<String> parts = new ArrayList<>();
        if (ageRating != null && !ageRating.isBlank()) parts.add("ageRating=" + ageRating);
        if (genre != null && !genre.isBlank()) parts.add("genre=" + genre);
        if (language != null && !language.isBlank()) parts.add("language=" + language);
        if (minStock != null) parts.add("minStock=" + minStock);
        if (search != null && !search.isBlank()) parts.add("search=" + search);
        if (sort != null && !sort.isBlank()) parts.add("sort=" + sort);
        return parts.isEmpty() ? "" : "?" + String.join("&", parts);
    }

    /** Простой держатель значений фильтров для формы. */
    public record CatalogFilters(String ageRating, String genre, String language,
                                 Integer minStock, String search, String sort) {}
}