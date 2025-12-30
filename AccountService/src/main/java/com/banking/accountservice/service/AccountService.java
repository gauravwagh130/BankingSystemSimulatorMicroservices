package com.banking.accountservice.service;

import com.banking.accountservice.model.Account;

import java.util.List;

public interface AccountService {
    Account createAccount(String holderName);
    Account getAccountByAccountNumber(String accountNumber);
    Account updateBalance(String accountNumber, double amount);
    Account updateStatus(String accountNumber, String status);
    List<Account> getAllAccounts();
}
