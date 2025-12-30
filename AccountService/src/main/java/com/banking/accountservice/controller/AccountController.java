package com.banking.accountservice.controller;

import com.banking.accountservice.model.*;
import com.banking.accountservice.service.AccountService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private static final Logger logger =
            LoggerFactory.getLogger(AccountController.class);

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<AccountResponseDto> createAccount(@Valid @RequestBody CreateAccountRequestDto dto) {
        logger.info("POST /api/accounts called | holderName={}", dto.getHolderName());
        Account account = accountService.createAccount(dto.getHolderName());

        AccountResponseDto response = new AccountResponseDto(
                        account.getAccountNumber(),
                        account.getHolderName(),
                        account.getBalance(),
                        account.getStatus()
                );

        logger.info("Account created successfully | accountNumber={}", account.getAccountNumber());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<AccountResponseDto> getAccountByAccountNumber(@PathVariable String accountNumber) {
        logger.info("GET /api/accounts/{} called", accountNumber);
        Account account = accountService.getAccountByAccountNumber(accountNumber);
        AccountResponseDto response =
                new AccountResponseDto(
                        account.getAccountNumber(),
                        account.getHolderName(),
                        account.getBalance(),
                        account.getStatus()
                );
        logger.info("Account fetched successfully | accountNumber={}", accountNumber);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{accountNumber}/balance")
    public ResponseEntity<AccountResponseDto> updateBalance(@Valid @PathVariable String accountNumber, @RequestBody UpdateBalanceDto dto) {
        logger.info("PUT /api/accounts/{}/balance called | amount={}", accountNumber, dto.getAmount());
        Account account = accountService.updateBalance(accountNumber, dto.getAmount());
        AccountResponseDto response =
                new AccountResponseDto(
                        account.getAccountNumber(),
                        account.getHolderName(),
                        account.getBalance(),
                        account.getStatus()
                );

        logger.info("Balance updated successfully | accountNumber={}, newBalance={}", accountNumber, account.getBalance());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{accountNumber}/status")
    public ResponseEntity<AccountResponseDto> updateStatus(@Valid @PathVariable String accountNumber, @RequestBody UpdateAccountStatusDto dto) {
        logger.info("PUT /api/accounts/{}/status called | status={}", accountNumber, dto.getStatus());
        Account account = accountService.updateStatus(accountNumber, dto.getStatus());
        AccountResponseDto response =
                new AccountResponseDto(
                        account.getAccountNumber(),
                        account.getHolderName(),
                        account.getBalance(),
                        account.getStatus()
                );

        logger.info("Account status updated successfully | accountNumber={}, status={}", accountNumber, dto.getStatus());
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<Account>> getAllAccounts() {
        logger.info("GET /api/accounts called");
        List<Account> accounts = accountService.getAllAccounts();
        logger.info("Total accounts returned={}", accounts.size());
        return ResponseEntity.ok(accounts);
    }
}
