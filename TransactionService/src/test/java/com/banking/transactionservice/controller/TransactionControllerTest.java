package com.banking.transactionservice.controller;

import com.banking.transactionservice.model.Transaction;
import com.banking.transactionservice.service.TransactionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransactionService transactionService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testDeposit() throws Exception {

        Transaction txn = new Transaction();
        txn.setTransactionId("TXN-101");
        txn.setStatus("SUCCESS");

        when(transactionService.deposit("GW1329", 500))
                .thenReturn(txn);

        mockMvc.perform(post("/api/transactions/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "accountNumber": "GW1329",
                          "amount": 500
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionId").value("TXN-101"))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    void testWithdraw() throws Exception {

        Transaction txn = new Transaction();
        txn.setStatus("SUCCESS");

        when(transactionService.withdraw("GW1329", 300))
                .thenReturn(txn);

        mockMvc.perform(post("/api/transactions/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "accountNumber": "GW1329",
                          "amount": 300
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    void testTransfer() throws Exception {

        Transaction txn = new Transaction();
        txn.setStatus("SUCCESS");

        when(transactionService.transfer("SRC1234", "DEST1234", 400))
                .thenReturn(txn);

        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "sourceAccountNumber": "SRC1234",
                          "destinationAccountNumber": "DEST1234",
                          "amount": 400
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }



}
