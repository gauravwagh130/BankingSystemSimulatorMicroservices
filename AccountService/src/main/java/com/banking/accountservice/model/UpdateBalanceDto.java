package com.banking.accountservice.model;

public class UpdateBalanceDto {
    private double amount;
    public UpdateBalanceDto(){}
    public UpdateBalanceDto(double amount) {
        this.amount = amount;
    }
    public double getAmount() {
        return amount;
    }
}
