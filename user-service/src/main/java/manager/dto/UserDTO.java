package manager.dto;


import jakarta.validation.constraints.*;

public class UserDTO {
	
	private Long id;

    @NotBlank(message = "Name is required")
    private String name;


    @Positive(message = "Monthly budget must be positive")
    private Double monthlyBudgetLimit;

    private boolean fallbackApplied;
    private String statusMessage;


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

    public boolean isFallbackApplied() {
        return fallbackApplied;
    }

    public void setFallbackApplied(boolean fallbackApplied) {
        this.fallbackApplied = fallbackApplied;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
    }
}
