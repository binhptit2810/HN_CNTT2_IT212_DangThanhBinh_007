package com.banking.controllers;

import com.banking.advice.ApiResponse;
import com.banking.models.dto.UpdateDailyLimitRequest;
import com.banking.models.services.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PutMapping("/daily-limit")
    public ResponseEntity<ApiResponse<Void>> updateDailyLimit(@Valid @RequestBody UpdateDailyLimitRequest request) {
        customerService.updateDailyLimit(request);
        return ResponseEntity.ok(ApiResponse.success(null, "Daily limit updated successfully"));
    }
}
