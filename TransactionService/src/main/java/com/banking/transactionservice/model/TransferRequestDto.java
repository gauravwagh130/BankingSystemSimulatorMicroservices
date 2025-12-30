package com.banking.transactionservice.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public class TransferRequestDto {
    @NotBlank(message = "Account number required")
   private String sourceAccountNumber;
    @NotBlank(message = "Account number required")
   private String destinationAccountNumber;
    @Positive(message = "Amount must be positive")
   private double amount;
   public TransferRequestDto(){}
   public TransferRequestDto(String sourceAccountNumber, String destinationAccountNumber, double amount) {
       this.sourceAccountNumber = sourceAccountNumber;
       this.destinationAccountNumber = destinationAccountNumber;
       this.amount = amount;
   }

    public String getSourceAccountNumber() {
        return sourceAccountNumber;
    }

    public void setSourceAccountNumber(String sourceAccountNumber) {
        this.sourceAccountNumber = sourceAccountNumber;
    }

    public String getDestinationAccountNumber() {
        return destinationAccountNumber;
    }

    public void setDestinationAccountNumber(String destinationAccountNumber) {
        this.destinationAccountNumber = destinationAccountNumber;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }
}
