package manager.service;

import java.time.LocalDate;
import java.util.List;
import manager.dto.TransactionDTO;
import manager.dto.UserDTO;
import manager.exceptions.BudgetExceededException;
import manager.model.Transaction;
import manager.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private UserProfileService userProfileService;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void addTransaction_usesRemoteUserProfileAndPersistsUserId() {
        Long userId = 7L;
        Transaction transaction = new Transaction();
        transaction.setAmount(120.0);
        transaction.setDate(LocalDate.of(2026, 4, 11));
        transaction.setDescription("Cloud textbook");

        UserDTO user = new UserDTO();
        user.setId(userId);
        user.setName("Alice");
        user.setMonthlyBudgetLimit(500.0);

        when(userProfileService.getRequiredUser(userId)).thenReturn(user);
        when(transactionRepository.findByUserIdAndDateBetween(eq(userId), any(), any(), eq(Pageable.unpaged())))
                .thenReturn(new PageImpl<>(List.of()));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction saved = invocation.getArgument(0);
            saved.setId(99L);
            return saved;
        });

        TransactionDTO result = transactionService.addTransaction(userId, transaction);

        assertEquals(99L, result.getTransactionId());
        assertEquals(userId, result.getUserId());
        assertEquals("Alice", result.getUserName());
        verify(transactionRepository).save(transaction);
    }

    @Test
    void addTransaction_appliesFallbackWhenUserServiceIsDown() {
        Long userId = 3L;
        Transaction transaction = new Transaction();
        transaction.setAmount(45.0);
        transaction.setDate(LocalDate.of(2026, 4, 11));

        UserDTO fallbackUser = new UserDTO();
        fallbackUser.setId(userId);
        fallbackUser.setName("User details unavailable");
        fallbackUser.setFallbackApplied(true);
        fallbackUser.setStatusMessage("Fallback returned because user-service is unavailable");

        when(userProfileService.getRequiredUser(userId)).thenReturn(fallbackUser);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionDTO result = transactionService.addTransaction(userId, transaction);

        assertTrue(result.isFallbackApplied());
        assertTrue(result.getMessage().contains("Fallback"));
    }

    @Test
    void addTransaction_rejectsBudgetOverflow() {
        Long userId = 8L;
        Transaction transaction = new Transaction();
        transaction.setAmount(300.0);
        transaction.setDate(LocalDate.of(2026, 4, 11));

        UserDTO user = new UserDTO();
        user.setId(userId);
        user.setName("Bob");
        user.setMonthlyBudgetLimit(400.0);

        Transaction existing = new Transaction();
        existing.setAmount(150.0);

        when(userProfileService.getRequiredUser(userId)).thenReturn(user);
        when(transactionRepository.findByUserIdAndDateBetween(eq(userId), any(), any(), eq(Pageable.unpaged())))
                .thenReturn(new PageImpl<>(List.of(existing)));

        assertThrows(BudgetExceededException.class, () -> transactionService.addTransaction(userId, transaction));
        verify(transactionRepository, never()).save(any(Transaction.class));
    }
}
