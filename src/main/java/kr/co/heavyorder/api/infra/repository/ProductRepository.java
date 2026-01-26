package kr.co.heavyorder.api.infra.repository;

import kr.co.heavyorder.api.domain.product.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByName(String name);
    List<Product> findBySupplierId(Long supplierId);
    List<Product> findByNameContaining(String keyword);
}
