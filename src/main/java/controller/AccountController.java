package controller;



import DTO.AccountDTO;
import Entity.Role;
import Entity.User;
import Service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    @Autowired
    private AccountService accountService;

    // Create a new account
    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public AccountDTO createAccount(@RequestBody AccountDTO accountDTO) {
        Long accountNumber = accountDTO.getAccountNumber();  // accountNumber is a String in AccountDTO
        BigDecimal balance = accountDTO.getBalance();
        Role role = accountDTO.getRole();  // Assuming role is being passed in the request body

        return accountService.createAccount(accountNumber, balance, role);
    }


    // Get account by account number
    @GetMapping("/{accountNumber}")
    public AccountDTO getAccount(@PathVariable Long accountNumber) {
        return accountService.getAccountByAccountNumber(accountNumber);
    }

    // Get all accounts
    @GetMapping
    public List<AccountDTO> getAllAccounts() {
        return accountService.getAllAccounts();
    }

    // Update account balance
    @PutMapping("/update-balance")
    public AccountDTO updateBalance(@RequestBody Map<String, Object> payload) {
        Long accountNumber = Long.valueOf(payload.get("accountNumber").toString());
        BigDecimal newBalance = new BigDecimal(payload.get("newBalance").toString());
        return accountService.updateBalance(accountNumber, newBalance);
    }

    // Delete account

    @DeleteMapping("/delete")
    public void deleteAccount(@RequestBody Map<String, Object> payload) {
        Long accountNumber = Long.valueOf(payload.get("accountNumber").toString());
        accountService.deleteAccount(accountNumber);
    }

}

