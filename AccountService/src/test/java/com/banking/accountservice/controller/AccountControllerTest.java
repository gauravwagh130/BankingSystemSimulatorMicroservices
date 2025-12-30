package com.banking.accountservice.controller;

import com.banking.accountservice.exception.AccountNotFoundException;
import com.banking.accountservice.model.Account;
import com.banking.accountservice.service.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AccountController.class)
public class AccountControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AccountService accountService;

    @Autowired
    private ObjectMapper objectMapper;

    private Account sampleAccount() {
        Account acc = new Account();
        acc.setAccountNumber("GW1329");
        acc.setHolderName("Gaurav Wagh");
        acc.setBalance(1000.0);
        acc.setStatus("ACTIVE");
        acc.setCreatedAt(LocalDateTime.now());
        return acc;
    }

    @Test
    void testCreateAccount() throws Exception {
        Account acc = sampleAccount();
        when(accountService.createAccount("Gaurav Wagh")).thenReturn(acc);

        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        { "holderName": "Gaurav Wagh" }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").value("GW1329"))
                .andExpect(jsonPath("$.holderName").value("Gaurav Wagh"))
                .andExpect(jsonPath("$.balance").value(1000.0));
    }
    @Test
    void testGetAccount() throws Exception {
        Account acc = sampleAccount();
        when(accountService.getAccountByAccountNumber("GW1329"))
                .thenReturn(acc);

        mockMvc.perform(get("/api/accounts/GW1329"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value("GW1329"))
                .andExpect(jsonPath("$.balance").value(1000.0));
    }
    @Test
    void testUpdateBalance() throws Exception {
        Account acc = sampleAccount();
        acc.setBalance(1500.0);

        when(accountService.updateBalance("GW1329", 500))
                .thenReturn(acc);

        mockMvc.perform(put("/api/accounts/GW1329/balance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        { "amount": 500 }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(1500.0));
    }

    @Test
    void testUpdateStatus() throws Exception {
        Account acc = sampleAccount();
        acc.setStatus("INACTIVE");

        when(accountService.updateStatus("GW1329", "INACTIVE"))
                .thenReturn(acc);

        mockMvc.perform(put("/api/accounts/GW1329/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        { "status": "INACTIVE" }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INACTIVE"));
    }
    @Test
    void testGetAllAccounts() throws Exception {
        when(accountService.getAllAccounts())
                .thenReturn(List.of(sampleAccount()));

        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].accountNumber").value("GW1329"));
    }
}



