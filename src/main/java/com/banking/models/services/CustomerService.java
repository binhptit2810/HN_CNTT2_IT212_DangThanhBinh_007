package com.banking.models.services;

import com.banking.exceptions.BusinessException;
import com.banking.models.dto.UpdateDailyLimitRequest;
import com.banking.models.entities.Customer;
import com.banking.models.repositories.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    @Transactional
    public void updateDailyLimit(UpdateDailyLimitRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(404, "Customer not found"));

        customer.setDailyLimit(request.getDailyLimit());
        customerRepository.save(customer);
    }
}
