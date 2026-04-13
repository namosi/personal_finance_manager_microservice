package manager.repository;

import manager.model.Category;
import manager.model.Transaction;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import jakarta.persistence.EntityManager;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = {
        "spring.cloud.config.enabled=false",
        "spring.cloud.discovery.enabled=false",
        "eureka.client.enabled=false"
})
class TransactionRepositoryTest {

    @Autowired
    private TransactionRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void findByUserIdAndDateBetween_returnsResults() {

        Long userId = 41L;

        // 2. Create transactions within date range
        Transaction t1 = new Transaction();
        t1.setAmount(100.0);
        t1.setCategory(Category.FOOD);
        t1.setDate(LocalDate.of(2024, 1, 10));
        t1.setDescription("Groceries");
        t1.setUserId(userId);
        entityManager.persist(t1);

        Transaction t2 = new Transaction();
        t2.setAmount(50.0);
        t2.setCategory(Category.TRANSPORT);
        t2.setDate(LocalDate.of(2024, 1, 15));
        t2.setDescription("Bus");
        t2.setUserId(userId);
        entityManager.persist(t2);

        // 3. Transaction outside date range
        Transaction t3 = new Transaction();
        t3.setAmount(200.0);
        t3.setCategory(Category.RENT);
        t3.setDate(LocalDate.of(2023, 12, 1)); // outside range
        t3.setDescription("Old rent");
        t3.setUserId(userId);
        entityManager.persist(t3);

        entityManager.flush();

        // 4. Execute query
        Page<Transaction> result = repository.findByUserIdAndDateBetween(
                userId,
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 1, 31),
                Pageable.unpaged()
        );

        // 5. Assertions
        assertEquals(2, result.getContent().size());
        assertTrue(result.getContent().stream().anyMatch(t -> t.getDescription().equals("Groceries")));
        assertTrue(result.getContent().stream().anyMatch(t -> t.getDescription().equals("Bus")));
    }
}
