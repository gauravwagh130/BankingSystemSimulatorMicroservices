package com.banking.notificationservice.model;

public class TransactionEvent {
    private String transactionId;
    private String type;
    private String accountNumber;
    private double amount;
    private String status;

    public TransactionEvent(){}

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public TransactionEvent(String transactionId, String type, String accountNumber, double amount, String status) {
        this.transactionId = transactionId;
        this.type = type;
        this.accountNumber = accountNumber;
        this.amount = amount;
        this.status = status;
    }

}
