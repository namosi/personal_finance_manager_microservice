package manager.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "app_user")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name is required")
    private String name;
    @Positive(message = "Monthly budget must be positive")
    private Double monthlyBudgetLimit;

    public Long getId() { 
    	return id; 
    }
    
    public void setId(Long id) { 
    	this.id = id; 
    }
    
    public String getName() { 
    	return name; 
    }
    
    public void setName(String name) { 
    	this.name = name; 
    }
    
    public Double getMonthlyBudgetLimit() { 
    	return monthlyBudgetLimit;
    }
    
    public void setMonthlyBudgetLimit(Double monthlyBudgetLimit) { 
    	this.monthlyBudgetLimit = monthlyBudgetLimit; 
    }
    

}
