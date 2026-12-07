package com.hexagonalmini.product.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface SpringDataProductRepository extends JpaRepository<ProductEntity, Long> {
    @Modifying
    @Transactional
    @Query("delete from ProductEntity p where p.id = :id")
    int deleteProduct(@Param("id") long id);
}
