package manager.service;

import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import manager.dto.TransactionDTO;
import manager.dto.TransactionStatementDTO;
import manager.dto.UserDTO;
import manager.exceptions.BudgetExceededException;
import manager.exceptions.ResourceNotFoundException;
import manager.model.Transaction;
import manager.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserProfileService userProfileService;

    public TransactionService(TransactionRepository transactionRepository, UserProfileService userProfileService) {
        this.transactionRepository = transactionRepository;
        this.userProfileService = userProfileService;
    }

    public TransactionDTO addTransaction(Long userId, Transaction transaction) {
        UserDTO user = userProfileService.getRequiredUser(userId);

        if (!user.isFallbackApplied() && user.getMonthlyBudgetLimit() != null) {
            double currentMonthTotal = calculateMonthlyTotal(userId, transaction.getDate());
            if (currentMonthTotal + transaction.getAmount() > user.getMonthlyBudgetLimit()) {
                throw new BudgetExceededException("Transaction exceeds monthly budget of " + user.getMonthlyBudgetLimit());
            }
        }

        transaction.setUserId(userId);
        Transaction saved = transactionRepository.save(transaction);
        return mapToDTO(saved, user);
    }

    public TransactionStatementDTO getUserTransactions(Long userId, LocalDate startDate, LocalDate endDate,
            Pageable pageable) {
        LocalDate effectiveStart = startDate != null ? startDate : LocalDate.now().withDayOfYear(1);
        LocalDate effectiveEnd = endDate != null ? endDate : LocalDate.now().withDayOfYear(LocalDate.now().lengthOfYear());
        UserDTO user = userProfileService.getUserById(userId);

        Page<TransactionDTO> page = transactionRepository.findByUserIdAndDateBetween(userId, effectiveStart, effectiveEnd,
                pageable).map(transaction -> mapToDTO(transaction, user));

        if (page.isEmpty() && !user.isFallbackApplied()) {
            userProfileService.getRequiredUser(userId);
        }

        TransactionStatementDTO statement = new TransactionStatementDTO();
        statement.setUser(user);
        statement.setTransactions(page.getContent());
        statement.setFallbackApplied(user.isFallbackApplied());
        statement.setMessage(user.isFallbackApplied()
                ? "Transactions returned with fallback user details because user-service is down."
                : "Transactions resolved with live user-service data.");
        return statement;
    }

    private double calculateMonthlyTotal(Long userId, LocalDate date) {
        LocalDate start = date.with(TemporalAdjusters.firstDayOfMonth());
        LocalDate end = date.with(TemporalAdjusters.lastDayOfMonth());
        return transactionRepository.findByUserIdAndDateBetween(userId, start, end, Pageable.unpaged())
                .stream()
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    private TransactionDTO mapToDTO(Transaction transaction, UserDTO user) {
        return new TransactionDTO(
                transaction.getId(),
                transaction.getUserId(),
                user.getName(),
                transaction.getAmount(),
                transaction.getCategory(),
                transaction.getDate(),
                transaction.getDescription(),
                user.isFallbackApplied(),
                user.isFallbackApplied() ? user.getStatusMessage() : "User resolved from user-service");
    }
}
