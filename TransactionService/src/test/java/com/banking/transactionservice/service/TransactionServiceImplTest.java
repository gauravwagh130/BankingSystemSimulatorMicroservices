package com.banking.transactionservice.service;

import com.banking.transactionservice.client.AccountClientAdapter;
import com.banking.transactionservice.exception.TransactionException;
import com.banking.transactionservice.model.Transaction;
import com.banking.transactionservice.model.TransactionEvent;
import com.banking.transactionservice.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountClientAdapter accountClientAdapter;

    @Spy
    @InjectMocks
    private TransactionServiceImpl transactionService;

    @Test
    void testDeposit_success() throws TransactionException {

        doNothing().when(accountClientAdapter)
                .updateBalance("GW1329", 500);

        doNothing().when(transactionService)
                .publishEvent(any(Transaction.class));

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Transaction txn = transactionService.deposit("GW1329", 500);

        assertNotNull(txn);
        assertEquals("DEPOSIT", txn.getType());
        assertEquals("SUCCESS", txn.getStatus());
    }
    @Test
    void testWithdraw_success() throws TransactionException {

        doNothing().when(accountClientAdapter)
                .updateBalance("GW1329", -300);

        doNothing().when(transactionService)
                .publishEvent(any(Transaction.class));

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Transaction txn = transactionService.withdraw("GW1329", 300);

        assertNotNull(txn);
        assertEquals("WITHDRAW", txn.getType());
        assertEquals("SUCCESS", txn.getStatus());
    }
    @Test
    void testTransfer_success() throws TransactionException {

        doNothing().when(accountClientAdapter)
                .updateBalance("SRC1234", -500);

        doNothing().when(accountClientAdapter)
                .updateBalance("DEST1234", 500);

        doNothing().when(transactionService)
                .publishEvent(any(Transaction.class));

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Transaction txn = transactionService.transfer("SRC1234", "DEST1234", 500);

        assertEquals("TRANSFER", txn.getType());
        assertEquals("SUCCESS", txn.getStatus());
    }
    @Test
    void testTransfer_creditFails_refundHappens() {

        doNothing().when(accountClientAdapter)
                .updateBalance("SRC1234", -500);

        doThrow(new RuntimeException("Credit failed"))
                .when(accountClientAdapter)
                .updateBalance("DEST1234", 500);

        doNothing().when(accountClientAdapter)
                .updateBalance("SRC1234", 500); // refund

        doNothing().when(transactionService)
                .publishEvent(any(Transaction.class));

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        assertThrows(TransactionException.class,
                () -> transactionService.transfer("SRC1234", "DEST1234", 500));

        verify(accountClientAdapter)
                .updateBalance("SRC1234", 500);
    }

    @Test
    void testGetTransactionsByAccountNumber() {

        when(transactionRepository
                .findBySourceAccountOrDestinationAccount("GW1329", "GW1329"))
                .thenReturn(List.of(new Transaction(), new Transaction()));

        List<Transaction> result =
                transactionService.getTransactionByAccountNumber("GW1329");

        assertEquals(2, result.size());
    }


}

