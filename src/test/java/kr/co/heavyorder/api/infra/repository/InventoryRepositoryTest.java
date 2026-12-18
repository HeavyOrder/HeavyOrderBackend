package kr.co.heavyorder.api.infra.repository;

import kr.co.heavyorder.api.domain.inventory.Inventory;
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
class InventoryRepositoryTest {
    @Autowired
    private InventoryRepository inventoryRepository;

//    @Test
//    void findByRepairShopId() {
//        List<Inventory> inventories = inventoryRepository.findByRepairShopId(2L);
//        for (Inventory inventory : inventories) {
//            assertThat(inventory)
//                    .extracting("quantity", "safetyQuantity")
//                    .containsExactly(100L, 10L);
//        }
//    }
//
//    @Test
//    void findByRepairShopIdAndProductId() {
//        inventoryRepository.findByRepairShopIdAndProductId(2L, 1L)
//                .ifPresent(inven -> assertThat(inven)
//                        .extracting("quantity", "safetyQuantity")
//                        .containsExactly(100L, 10L));
//    }
}
