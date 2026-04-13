package manager.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

@Entity
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be greater than zero")
    private Double amount;
    
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Category is required")
    private Category category;
    
    @NotNull(message = "Date is required")
    private LocalDate date;
    private String description;

    @Column(name = "user_id", nullable = false)
    private Long userId;


    public Transaction() {}
    
    public Transaction(Double amount, Category category, LocalDate date, String description, Long userId) {
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.description = description;
        this.userId = userId;
    }

    public Long getId() { 
    	return id; 
    }
    
    public void setId(Long id) { 
    	this.id = id; 
    }
    
    public Double getAmount() { 
    	return amount; 
    }
    
    public void setAmount(Double amount) { 
    	this.amount = amount; 
    }
    
    public Category getCategory() { 
    	return category; 
    }
    
    public void setCategory(Category category) {
    	this.category = category; 
    }
    
    public LocalDate getDate() { 
    	return date; 
    }
    
    public void setDate(LocalDate date) {
    	this.date = date; 
    }
    
    public String getDescription() { 
    	return description; 
    }
    
    public void setDescription(String description) { 
    	this.description = description; 
    }
    
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
