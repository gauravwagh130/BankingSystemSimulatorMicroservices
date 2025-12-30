package com.banking.accountservice.service;

import com.banking.accountservice.exception.AccountNotFoundException;
import com.banking.accountservice.exception.InsufficientBalanceException;
import com.banking.accountservice.model.Account;
import com.banking.accountservice.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
public class AccountServiceImplTest {
    @Mock
    private AccountRepository accountRepository;
    @InjectMocks
    private AccountServiceImpl accountService;
    private Account account;
    @BeforeEach
    void setup() {
        account = new Account();
        account.setAccountNumber("GW1329");
        account.setHolderName("Gaurav Wagh");
        account.setBalance(1000.0);
        account.setStatus("ACTIVE");
        account.setCreatedAt(LocalDateTime.now());
    }
    @Test
    void testCreateAccount() {
        when(accountRepository.save(any(Account.class))).thenReturn(account);

        Account result = accountService.createAccount("Gaurav Wagh");

        assertNotNull(result);
        assertEquals("ACTIVE", result.getStatus());
        verify(accountRepository, times(1)).save(any(Account.class));
    }
    @Test
    void TestGetAccountByAccountNumber_success() {
        when(accountRepository.findByAccountNumber("GW1329"))
                .thenReturn(Optional.of(account));

        Account result = accountService.getAccountByAccountNumber("GW1329");

        assertEquals("GW1329", result.getAccountNumber());
    }
    @Test
    void testCreateAccount_invalidName() {
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount(""));
    }
    @Test
    void testGetAccount_notFound() {
        when(accountRepository.findByAccountNumber("XYZ"))
                .thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class,
                () -> accountService.getAccountByAccountNumber("XYZ"));
    }
    @Test
    void testUpdateBalance_success() {
        when(accountRepository.findByAccountNumber("GW1329"))
                .thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class)))
                .thenReturn(account);

        Account updated = accountService.updateBalance("GW1329", 500);

        assertEquals(1500.0, updated.getBalance());
    }
    @Test
    void TestUpdateBalance_debitSuccess() {
        when(accountRepository.findByAccountNumber("GW1329"))
                .thenReturn(Optional.of(account));

        Account updated = accountService.updateBalance("GW1329", -300);

        assertEquals(700.0, updated.getBalance());
    }
    @Test
    void testUpdateBalance_insufficientBalance() {
        when(accountRepository.findByAccountNumber("GW1329"))
                .thenReturn(Optional.of(account));

        assertThrows(InsufficientBalanceException.class,
                () -> accountService.updateBalance("GW1329", -2000));
    }
    @Test
    void testUpdateStatus() {
        when(accountRepository.findByAccountNumber("GW1329"))
                .thenReturn(Optional.of(account));

        Account updated = accountService.updateStatus("GW1329", "INACTIVE");

        assertEquals("INACTIVE", updated.getStatus());
    }
    @Test
    void testGetAllAccounts() {
        when(accountRepository.findAll())
                .thenReturn(List.of(account));

        List<Account> accounts = accountService.getAllAccounts();

        assertEquals(1, accounts.size());
        assertEquals("GW1329", accounts.get(0).getAccountNumber());
    }





}
