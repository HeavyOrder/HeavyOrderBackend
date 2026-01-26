package kr.co.heavyorder.api.infra.repository;

import kr.co.heavyorder.api.domain.order.PurchaseOrder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
class PurchaseOrderRepositoryTest {
    @Autowired
    private PurchaseOrderRepository orderRepository;

    @Test
    void findByBuyerId() {
        List<PurchaseOrder> orders = orderRepository.findByBuyerId(2L);
        assertThat(orders).isNotEmpty();
        for (PurchaseOrder order : orders) {
            assertThat(order.getBuyer().getId()).isEqualTo(2L);
        }
    }

    @Test
    void findBySupplierId() {
        List<PurchaseOrder> orders = orderRepository.findBySupplierId(1L);
        assertThat(orders).isNotEmpty();
        for (PurchaseOrder order : orders) {
            assertThat(order.getSupplier().getId()).isEqualTo(1L);
        }
    }
}
