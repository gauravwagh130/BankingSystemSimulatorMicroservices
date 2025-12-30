package com.banking.transactionservice.client;

import com.banking.transactionservice.model.UpdateBalanceDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "ACCOUNTSERVICE")
public interface AccountClient {

    @PutMapping("/api/accounts/{accountNumber}/balance")
    void updateBalance(@PathVariable String accountNumber, @RequestBody    UpdateBalanceDto dto
    );
}

