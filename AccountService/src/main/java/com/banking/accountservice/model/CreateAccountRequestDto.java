package com.banking.accountservice.model;

import jakarta.validation.constraints.NotBlank;

public class CreateAccountRequestDto {
    @NotBlank(message = "Account holder name is required")
    private String holderName;

    public String getHolderName() {
        return holderName;
    }

    public void setHolderName(String holderName) {
        this.holderName = holderName;
    }
}
