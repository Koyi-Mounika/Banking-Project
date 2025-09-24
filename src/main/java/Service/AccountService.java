package Service;

import DTO.AccountDTO;
import Entity.Account;
import Entity.Role;
import Entity.User;
import Repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

    @Service
    public class AccountService {

        @Autowired
        private AccountRepository accountRepository;

        // Create a new account
        public AccountDTO createAccount(Long accountNumber, BigDecimal balance, Role role) {
            // Logic to create an account
            Account account = new Account();
            account.setAccountNumber(accountNumber);
            account.setBalance(balance);
            account.setRole(role);

            accountRepository.save(account);

            // Return the AccountDTO with details
            return new AccountDTO(account.getId(), account.getAccountNumber(), account.getBalance(), account.getRole());
        }


        // Get account by accountNumber
        public AccountDTO getAccountByAccountNumber(Long accountNumber) {
            Account account = accountRepository.findByAccountNumber(accountNumber);
            return new AccountDTO(account.getId(), account.getAccountNumber(), account.getBalance(), account.getRole());
        }

        // Get all accounts
        public List<AccountDTO> getAllAccounts() {
            List<Account> accounts = accountRepository.findAll();
            return accounts.stream()
                    .map(account -> new AccountDTO(account.getId(), account.getAccountNumber(), account.getBalance(), account.getRole()))
                    .collect(Collectors.toList());
        }

        // Update account balance
        public AccountDTO updateBalance(Long accountNumber, BigDecimal newBalance) {
            Account account = accountRepository.findByAccountNumber(accountNumber);
            if (account == null) {
                throw new RuntimeException("Account not found with account number: " + accountNumber);
            }

            account.setBalance(newBalance);
            accountRepository.save(account);

            return new AccountDTO(account.getId(), account.getAccountNumber(), account.getBalance(), account.getUser().getRole());
        }


        // Delete account
        public void deleteAccount(Long accountNumber) {
            Account account = accountRepository.findByAccountNumber(accountNumber);
            if (account == null) {
                throw new RuntimeException("Account not found with account number: " + accountNumber);
            }
            accountRepository.delete(account);
        }
    }


