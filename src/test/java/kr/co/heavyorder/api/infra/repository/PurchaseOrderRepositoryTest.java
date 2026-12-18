package kr.co.heavyorder.api.infra.repository;

import kr.co.heavyorder.api.domain.order.PurchaseOrder;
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
class PurchaseOrderRepositoryTest {
    @Autowired
    private PurchaseOrderRepository orderRepository;

//    @Test
//    void findByBuyerId() {
//        List<PurchaseOrder> orders = orderRepository.findByBuyerId(2L);
//        assertThat(orders).isNotEmpty();
//        for (PurchaseOrder order : orders) {
//            assertThat(order.getBuyer().getId()).isEqualTo(2L);
//        }
//    }
}
