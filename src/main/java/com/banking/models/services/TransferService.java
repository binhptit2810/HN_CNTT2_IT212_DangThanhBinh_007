package com.banking.models.services;

import com.banking.exceptions.BusinessException;
import com.banking.exceptions.DailyLimitExceededException;
import com.banking.models.entities.BankAccount;
import com.banking.models.entities.TransactionHistory;
import com.banking.models.repositories.BankAccountRepository;
import com.banking.models.repositories.TransactionHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final BankAccountRepository bankAccountRepository;
    private final TransactionHistoryRepository transactionHistoryRepository;

    @Transactional
    public void transfer(String sourceAccountNumber, String targetAccountNumber, BigDecimal amount, String description) {
        // Validation check: source account cannot be target account
        if (sourceAccountNumber.equals(targetAccountNumber)) {
            throw new BusinessException(400, "Source account and target account cannot be the same");
        }

        // 1. Load tài khoản với Pessimistic Lock để tránh tranh chấp số dư (Race Condition)
        BankAccount sourceAccount = bankAccountRepository.findByAccountNumberWithLock(sourceAccountNumber)
                .orElseThrow(() -> new BusinessException(400, "Source account not found"));

        BankAccount targetAccount = bankAccountRepository.findByAccountNumberWithLock(targetAccountNumber)
                .orElseThrow(() -> new BusinessException(400, "Target account not found"));

        // 2. Lấy Daily Limit
        BigDecimal dailyLimit = sourceAccount.getDailyLimit();

        // 3. Query tổng tiền giao dịch hôm nay
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(LocalTime.MAX);
        BigDecimal todaySum = transactionHistoryRepository.sumAmountBySourceAccountIdAndDate(
                sourceAccount.getId(),
                TransactionHistory.TransactionStatus.SUCCESS,
                TransactionHistory.TransactionType.TRANSFER,
                startOfDay,
                endOfDay);
        if (todaySum == null) {
            todaySum = BigDecimal.ZERO;
        }

        // 4. Kiểm tra: todaySum + transferAmount > dailyLimit
        if (todaySum.add(amount).compareTo(dailyLimit) > 0) {
            throw new DailyLimitExceededException();
        }

        // Kiểm tra số dư khả dụng
        if (sourceAccount.getBalance().compareTo(amount) < 0) {
            throw new BusinessException(400, "Insufficient balance");
        }

        // 5. Trừ tiền và Cộng tiền
        sourceAccount.setBalance(sourceAccount.getBalance().subtract(amount));
        targetAccount.setBalance(targetAccount.getBalance().add(amount));

        bankAccountRepository.save(sourceAccount);
        bankAccountRepository.save(targetAccount);

        // 6. Lưu TransactionHistory
        TransactionHistory history = TransactionHistory.builder()
                .transactionNumber(UUID.randomUUID().toString())
                .sourceAccount(sourceAccount)
                .targetAccount(targetAccount)
                .amount(amount)
                .description(description)
                .status(TransactionHistory.TransactionStatus.SUCCESS)
                .type(TransactionHistory.TransactionType.TRANSFER)
                .build();

        transactionHistoryRepository.save(history);
    }
}
