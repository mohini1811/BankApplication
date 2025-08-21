package com.spring.service;

import com.spring.model.Account;
import com.spring.model.AccountStatus;
import com.spring.model.AccountType;
import com.spring.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountService {

    private final AccountRepository accountRepository;

    public Account createAccount(Account account) {
        log.info("Creating new account with accountNo: {} and type: {}",
                account.getAccountNo(), account.getAccountType());
        validateMinBalance(account);
        account.setStatus(AccountStatus.ACTIVE);
        Account saved = accountRepository.save(account);
        log.info("Account created successfully with ID: {}", saved.getId());
        return saved;
    }

    public Account getAccount(Long id) {
        log.debug("Fetching account with ID: {}", id);
        return accountRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Account with ID {} not found", id);
                    return new RuntimeException("Account not found");
                });
    }

    public List<Account> getAllAccounts() {
        log.debug("Fetching all accounts");
        List<Account> accounts = accountRepository.findAll();
        log.info("Retrieved {} accounts from database", accounts.size());
        return accounts;
    }

    public Account updateAccount(Long id, Account updatedAccount) {
        log.info("Updating account with ID: {}", id);
        Account existing = getAccount(id);
        if (existing.getStatus() == AccountStatus.DELETED) {
            log.warn("Attempt to update a deleted account with ID: {}", id);
            throw new IllegalStateException("Cannot update a deleted account");
        }
        validateMinBalance(updatedAccount);
        updatedAccount.setId(id);
        Account saved = accountRepository.save(updatedAccount);
        log.info("Account with ID {} updated successfully", id);
        return saved;
    }

    public void deleteAccount(Long id) {
        log.info("Marking account with ID {} as deleted", id);
        Account account = getAccount(id);
        account.setStatus(AccountStatus.DELETED);
        accountRepository.save(account);
        log.info("Account with ID {} marked as deleted", id);
    }

    @Transactional
    public void transfer(String fromAccNo, String toAccNo, double amount) {
        log.info("Initiating transfer of {} from account {} to account {}",
                amount, fromAccNo, toAccNo);

        if (amount <= 0) {
            log.error("Invalid transfer amount: {}", amount);
            throw new IllegalArgumentException("Amount must be positive");
        }

        Account from = accountRepository.findByAccountNo(fromAccNo)
                .orElseThrow(() -> {
                    log.error("From account {} not found", fromAccNo);
                    return new RuntimeException("From account not found");
                });
        Account to = accountRepository.findByAccountNo(toAccNo)
                .orElseThrow(() -> {
                    log.error("To account {} not found", toAccNo);
                    return new RuntimeException("To account not found");
                });

        if (!from.isKycCompleted() || !to.isKycCompleted()) {
            log.error("KYC check failed for transfer from {} to {}", fromAccNo, toAccNo);
            throw new IllegalStateException("KYC must be completed to perform transaction");
        }

        validateSufficientBalance(from, amount);

        from.setBalance(from.getBalance() - amount);
        to.setBalance(to.getBalance() + amount);

        accountRepository.save(from);
        accountRepository.save(to);

        log.info("Transfer of {} from account {} to account {} completed successfully",
                amount, fromAccNo, toAccNo);
    }

    private void validateMinBalance(Account account) {
        log.debug("Validating minimum balance for account type: {}", account.getAccountType());
        if (account.getBalance() < 0)
            throw new IllegalArgumentException("Balance cannot be negative");

        if (account.getAccountType() == AccountType.SAVING && account.getBalance() < 500) {
            throw new IllegalArgumentException("Saving account requires minimum balance of 500");
        }

        if (account.getAccountType() == AccountType.CURRENT && account.getBalance() < 1000) {
            throw new IllegalArgumentException("Current account requires minimum balance of 1000");
        }
    }

    private void validateSufficientBalance(Account account, double amount) {
        double newBalance = account.getBalance() - amount;

        if (newBalance < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        double minRequired = account.getAccountType().getMinimumBalance();
        if (newBalance < minRequired) {
            throw new IllegalArgumentException(
                    String.format("Cannot go below %.2f for %s account",
                            minRequired, account.getAccountType().name().toLowerCase()));
        }
    }
}
