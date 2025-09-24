package Service;

import DTO.TransactionDTO;
import Entity.Account;
import Entity.Transaction;
import Entity.User;
import Repository.AccountRepository;
import Repository.TransactionRepository;
import Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TransactionService {

    private static final BigDecimal MAX_TRANSACTION_AMOUNT = new BigDecimal("300000.00");

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private UserRepository userRepository;

    // Deposit
    public TransactionDTO deposit(Long accountNumber, BigDecimal amount) {
        Account account = accountRepository.findByAccountNumber(accountNumber);
        if (account == null) throw new RuntimeException("Account not found");

        if (amount.compareTo(MAX_TRANSACTION_AMOUNT) > 0)
            throw new RuntimeException("Transaction amount exceeds ₹3,00,000 limit.");

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        return saveTransaction("deposit", amount, account, account.getUser());
    }

    // Withdraw
    public TransactionDTO withdraw(Long accountNumber, BigDecimal amount) {
        Account account = accountRepository.findByAccountNumber(accountNumber);
        if (account == null) throw new RuntimeException("Account not found");

        if (amount.compareTo(MAX_TRANSACTION_AMOUNT) > 0)
            throw new RuntimeException("Transaction amount exceeds ₹3,00,000 limit.");

        LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);

        // Corrected repository call
        List<Transaction> todayWithdrawals = transactionRepository
                .findByAccount_IdAndTypeAndTimestampBetween(account.getId(), "withdraw", startOfDay, endOfDay);

        BigDecimal todayWithdrawnAmount = todayWithdrawals.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (todayWithdrawnAmount.add(amount).compareTo(MAX_TRANSACTION_AMOUNT) > 0)
            throw new RuntimeException("Daily withdrawal limit of ₹3,00,000 reached. Try again after 24 hours.");

        if (account.getBalance().compareTo(amount) < 0)
            throw new RuntimeException("Insufficient balance");

        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);

        return saveTransaction("withdraw", amount, account, account.getUser());
    }

    // Transfer
    public TransactionDTO transfer(Long fromAccountNumber, Long toAccountNumber, BigDecimal amount) {
        Account fromAccount = accountRepository.findByAccountNumber(fromAccountNumber);
        Account toAccount = accountRepository.findByAccountNumber(toAccountNumber);

        if (fromAccount == null || toAccount == null)
            throw new RuntimeException("One or both accounts not found.");

        if (amount.compareTo(MAX_TRANSACTION_AMOUNT) > 0)
            throw new RuntimeException("Transaction amount exceeds ₹3,00,000 limit.");

        if (fromAccount.getBalance().compareTo(amount) < 0)
            throw new RuntimeException("Insufficient funds in sender's account.");

        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        toAccount.setBalance(toAccount.getBalance().add(amount));

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        saveTransaction("transfer", amount, fromAccount, fromAccount.getUser());
        return saveTransaction("transfer", amount, toAccount, toAccount.getUser());
    }

    // Mini-statement (top 5 transactions)
    public List<TransactionDTO> miniStatement(Long accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber);
        if (account == null) throw new RuntimeException("Account not found");

        Pageable pageable = PageRequest.of(0, 5, Sort.by("timestamp").descending());
        Page<Transaction> transactions = transactionRepository
                .findTop5ByAccount_IdOrderByTimestampDesc(account.getId(), pageable);

        return transactions.stream().map(this::toDTO).collect(Collectors.toList());
    }

    // Update transaction
    public TransactionDTO updateTransaction(Long transactionId, String type, BigDecimal amount) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        transaction.setType(type);
        transaction.setAmount(amount);
        transaction.setTimestamp(LocalDateTime.now());

        return toDTO(transactionRepository.save(transaction));
    }

    // Save transaction helper
    private TransactionDTO saveTransaction(String type, BigDecimal amount, Account account, User user) {
        Transaction transaction = new Transaction();
        transaction.setType(type);
        transaction.setAmount(amount);
        transaction.setTimestamp(LocalDateTime.now());
        transaction.setAccount(account);
        transaction.setUser(user);
        return toDTO(transactionRepository.save(transaction));
    }

    // Convert Transaction to DTO
    private TransactionDTO toDTO(Transaction transaction) {
        return new TransactionDTO(
                transaction.getId(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getTimestamp(),
                transaction.getAccount().getId(),
                transaction.getUser().getId()
        );
    }

    // Search transactions with pagination
    public Page<TransactionDTO> searchTransactions(
            Long accountId,
            String type,
            LocalDateTime startDate,
            LocalDateTime endDate,
            int page,
            int size,
            String sortBy,
            String direction
    ) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending()
        );

        Page<Transaction> transactions = transactionRepository
                .findByAccount_IdAndTypeContainingIgnoreCaseAndTimestampBetween(
                        accountId,
                        type == null ? "" : type,
                        startDate == null ? LocalDateTime.MIN : startDate,
                        endDate == null ? LocalDateTime.now() : endDate,
                        pageable
                );

        return transactions.map(this::toDTO);
    }
}
