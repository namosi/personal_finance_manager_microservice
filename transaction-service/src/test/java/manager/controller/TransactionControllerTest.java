package manager.controller;

import java.time.LocalDate;
import java.util.List;
import manager.dto.TransactionDTO;
import manager.dto.TransactionStatementDTO;
import manager.dto.UserDTO;
import manager.model.Category;
import manager.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(value = TransactionController.class, properties = {
        "spring.cloud.config.enabled=false",
        "spring.cloud.discovery.enabled=false",
        "eureka.client.enabled=false"
})
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransactionService transactionService;

    @Test
    void addTransaction_returnsCreatedResponse() throws Exception {
        when(transactionService.addTransaction(eq(1L), any())).thenReturn(
                new TransactionDTO(10L, 1L, "Alice", 55.0, Category.FOOD, LocalDate.parse("2026-04-11"),
                        "Lunch", false, "User resolved from user-service"));

        mockMvc.perform(post("/api/transactions/users/{userId}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "amount": 55.0,
                                  "category": "FOOD",
                                  "date": "2026-04-11",
                                  "description": "Lunch"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userName").value("Alice"))
                .andExpect(jsonPath("$.transactionId").value(10L));
    }

    @Test
    void getTransactions_returnsStatement() throws Exception {
        UserDTO user = new UserDTO();
        user.setId(1L);
        user.setName("Alice");

        TransactionStatementDTO statement = new TransactionStatementDTO();
        statement.setUser(user);
        statement.setTransactions(List.of(new TransactionDTO(10L, 1L, "Alice", 55.0, Category.FOOD,
                LocalDate.parse("2026-04-11"), "Lunch", false, "ok")));

        when(transactionService.getUserTransactions(eq(1L), any(), any(), any())).thenReturn(statement);

        mockMvc.perform(get("/api/transactions/users/{userId}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.name").value("Alice"))
                .andExpect(jsonPath("$.transactions[0].amount").value(55.0));
    }
}
