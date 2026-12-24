package ru.gamestore.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import ru.gamestore.model.Product;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long>,
        JpaSpecificationExecutor<Product> {

    List<Product> findByActiveTrueAndPlatformAndCategoryOrderByName(
            ru.gamestore.model.enums.Platform platform,
            ru.gamestore.model.enums.Category category);

    @Query("select p from Product p where p.active = true and lower(p.name) like lower(concat('%', :q, '%')) order by p.name")
    List<Product> searchByName(String q);
}
