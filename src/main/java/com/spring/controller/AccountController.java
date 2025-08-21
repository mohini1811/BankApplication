package com.spring.controller;
import com.spring.model.Account;
import com.spring.service.AccountService;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public Account createAccount(@RequestBody @Valid Account account) {
        return accountService.createAccount(account);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','VIEWER')")
    public Account getAccount(@PathVariable Long id) {
        return accountService.getAccount(id);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','VIEWER')")
    public List<Account> getAll() {
        return accountService.getAllAccounts();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Account updateAccount(@PathVariable Long id, @RequestBody @Valid Account account) {
        return accountService.updateAccount(id, account);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteAccount(@PathVariable Long id) {
        accountService.deleteAccount(id);
    }

    @PostMapping("/transfer")
    @PreAuthorize("hasRole('ADMIN')")
    public void transfer(@RequestParam String fromAccountNo,
                         @RequestParam String toAccountNo,
                         @RequestParam double amount) {
        accountService.transfer(fromAccountNo, toAccountNo, amount);
    }
}

