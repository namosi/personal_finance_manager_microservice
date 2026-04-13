package manager.dto;

import manager.model.Category;
import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;


public class TransactionDTO {
    private Long transactionId;
    private Long userId;
    private String userName;
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be greater than zero")
    private Double amount;
    
    @NotNull(message = "Category is required")
    private Category category;
    
    @NotNull(message = "Date is required")
    private LocalDate date;
    
    private String description;
    private boolean fallbackApplied;
    private String message;

    public TransactionDTO() {
    }

    public TransactionDTO(Long transactionId, Long userId, String userName, Double amount, Category category,
            LocalDate date, String description, boolean fallbackApplied, String message) {
        this.transactionId = transactionId;
        this.userId = userId;
        this.userName = userName;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.description = description;
        this.fallbackApplied = fallbackApplied;
        this.message = message;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Long transactionId) {
        this.transactionId = transactionId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Double getAmount() { 
    	return amount; 
    }
    
    public Category getCategory() { 
    	return category; 
    }
    
    public LocalDate getDate() { 
    	return date; 
    }
    
    public String getDescription() { 
    	return description; 
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isFallbackApplied() {
        return fallbackApplied;
    }

    public void setFallbackApplied(boolean fallbackApplied) {
        this.fallbackApplied = fallbackApplied;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
