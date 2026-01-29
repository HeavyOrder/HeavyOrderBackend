package kr.co.heavyorder.api.infra.repository;

import kr.co.heavyorder.api.domain.product.Product;
import kr.co.heavyorder.api.web.dto.PartResponseDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByName(String name);
    List<Product> findBySupplierId(Long supplierId);
    List<Product> findByNameContainingAndSupplierId(String name, Long supplierId);
    List<Product> findByNameContaining(String keyword);
    @Query("SELECT p FROM Product p " +
            "JOIN p.supplier s " +
            "WHERE (:productName IS NULL OR p.name LIKE %:productName%) " +
            "AND (:companyName IS NULL OR s.businessName LIKE %:companyName%)")
    List<Product> searchProducts(@Param("productName") String productName,
                                         @Param("companyName") String companyName);
}
