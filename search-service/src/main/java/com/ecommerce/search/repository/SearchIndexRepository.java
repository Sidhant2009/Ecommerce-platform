package com.ecommerce.search.repository;

import com.ecommerce.search.entity.SearchIndex;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.util.Optional;

public interface SearchIndexRepository extends JpaRepository<SearchIndex, Long> {
    Optional<SearchIndex> findByProductId(Long productId);

    @Query("SELECT s FROM SearchIndex s WHERE s.isActive = true " +
           "AND (:q IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%',:q,'%')) " +
           "OR LOWER(s.description) LIKE LOWER(CONCAT('%',:q,'%')) " +
           "OR LOWER(s.tags) LIKE LOWER(CONCAT('%',:q,'%'))) " +
           "AND (:cat IS NULL OR s.category = :cat) " +
           "AND (:brand IS NULL OR s.brand = :brand) " +
           "AND (:minP IS NULL OR s.price >= :minP) " +
           "AND (:maxP IS NULL OR s.price <= :maxP) " +
           "AND (:minR IS NULL OR s.rating >= :minR)")
    Page<SearchIndex> search(String q, String cat, String brand, BigDecimal minP, BigDecimal maxP, Double minR, Pageable pageable);
}