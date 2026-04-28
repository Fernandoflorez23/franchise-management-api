package com.accenture.franchise.infrastructure.persistence.r2dbc;

import com.accenture.franchise.domain.model.TopProductDTO; // <-- ESTE ES EL ÚNICO IMPORT QUE NECESITAMOS
import com.accenture.franchise.infrastructure.persistence.entity.ProductEntity;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductR2dbcRepository extends ReactiveCrudRepository<ProductEntity, Long> {

    @Modifying
    @Query("UPDATE products SET stock = :stock WHERE id = :id")
    Mono<Integer> updateStockById(Long id, Integer stock);

    @Modifying
    @Query("UPDATE products SET name = :name WHERE id = :id")
    Mono<Integer> updateNameById(Long id, String name);

    @Query("SELECT p.id as product_id, p.name as product_name, p.stock as stock, b.id as branch_id, b.name as branch_name " +
           "FROM products p " +
           "INNER JOIN branches b ON p.branch_id = b.id " +
           "WHERE b.franchise_id = :franchiseId " +
           "AND p.stock = (SELECT MAX(p2.stock) FROM products p2 WHERE p2.branch_id = p.branch_id)")
    Flux<TopProductDTO> findTopProductsByFranchiseId(Long franchiseId);
}