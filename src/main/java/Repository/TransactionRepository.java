package Repository;

import Entity.Transaction;
import Entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Transactions by User
    List<Transaction> findByUser_IdAndType(Long userId, String type);
    List<Transaction> findByUser_IdAndTimestampBetween(Long userId, LocalDateTime startDate, LocalDateTime endDate);

    // Transactions by Account
    List<Transaction> findByAccount_IdAndTimestampBetween(Long accountId, LocalDateTime startDate, LocalDateTime endDate);
    List<Transaction> findByAccount_IdAndTypeAndTimestampBetween(Long accountId, String type, LocalDateTime startDate, LocalDateTime endDate);
    int countByAccount_IdAndType(Long accountId, String type);
    Transaction findTop1ByAccount_IdOrderByTimestampDesc(Long accountId);

    List<Transaction> findByAmountGreaterThan(BigDecimal amount);
    List<Transaction> findByTypeOrderByTimestampDesc(String type);
    List<Transaction> findByAccount_User(User user);
    List<Transaction> findByUser(User user);

    // Paged queries
    Page<Transaction> findByAccount_IdAndTypeAndTimestampBetween(Long accountId, String type, LocalDateTime start, LocalDateTime end, Pageable pageable);
    Page<Transaction> findTop5ByAccount_IdOrderByTimestampDesc(Long accountId, Pageable pageable);
    Page<Transaction> findByAccount_IdAndTypeContainingIgnoreCaseAndTimestampBetween(Long accountId, String type, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
}
