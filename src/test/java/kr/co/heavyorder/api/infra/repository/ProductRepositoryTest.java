package kr.co.heavyorder.api.infra.repository;

import kr.co.heavyorder.api.domain.product.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import kr.co.heavyorder.api.support.TestcontainersConfiguration;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class ProductRepositoryTest {
    @Autowired
    private ProductRepository productRepository;

//    @Test
//    void findByName() {
//        List<Product> parts = productRepository.findByName("부품1");
//        assertThat(parts).isNotEmpty();
//        for (Product part : parts) {
//            assertThat(part.getName()).isEqualTo("부품1");
//        }
//    }
//
//    @Test
//    void findBySupplierId() {
//        List<Product> parts = productRepository.findBySupplierId(1L);
//        assertThat(parts).isNotEmpty();
//        for (Product part : parts) {
//            assertThat(part.getSupplier().getId()).isEqualTo(1L);
//        }
//    }
//
//    @Test
//    void findByNameContaining() {
//        List<Product> parts = productRepository.findByNameContaining("품");
//        assertThat(parts).isNotEmpty();
//        for (Product part : parts) {
//            assertThat(part.getName()).contains("품");
//        }
//    }
}
