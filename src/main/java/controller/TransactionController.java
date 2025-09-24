package controller;

import DTO.TransactionDTO;
import Service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @PostMapping("/deposit")
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public TransactionDTO deposit(@RequestBody Map<String, Object> payload) {
        Long accountNumber = Long.valueOf(payload.get("accountNumber").toString());
        BigDecimal amount = new BigDecimal(payload.get("amount").toString());

        return transactionService.deposit(accountNumber, amount);
    }

    @PostMapping("/withdraw")
    @PreAuthorize("hasAnyRole('ADMIN','CUSTOMER')")
    public TransactionDTO withdraw(@RequestBody Map<String, Object> payload) {
        Long accountNumber = Long.valueOf(payload.get("accountNumber").toString());
        BigDecimal amount = new BigDecimal(payload.get("amount").toString());

        return transactionService.withdraw(accountNumber, amount);
    }

    @PostMapping("/transfer")
    @PreAuthorize("hasAnyRole('ADMIN','CUSTOMER')")
    public TransactionDTO transfer(@RequestBody Map<String, Object> payload) {
        Long fromAccountNumber = Long.valueOf(payload.get("fromAccountNumber").toString());
        Long toAccountNumber = Long.valueOf(payload.get("toAccountNumber").toString());
        BigDecimal amount = new BigDecimal(payload.get("amount").toString());

        return transactionService.transfer(fromAccountNumber, toAccountNumber, amount);
    }

    @GetMapping("/mini-statement/{accountNumber}")
    @PreAuthorize("hasAnyRole('ADMIN','CUSTOMER')")
    public List<TransactionDTO> miniStatement(@PathVariable Long accountNumber) {
        return transactionService.miniStatement(accountNumber);
    }

    @PutMapping("/update/{transactionId}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public TransactionDTO updateTransaction(
            @PathVariable Long transactionId,
            @RequestParam String type,
            @RequestParam BigDecimal amount
    ) {
        return transactionService.updateTransaction(transactionId, type, amount);
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN','CUSTOMER')")
    public Page<TransactionDTO> searchTransactions(
            @RequestParam Long accountId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "timestamp") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        return transactionService.searchTransactions(accountId, type, startDate, endDate, page, size, sortBy, direction);
    }
}
