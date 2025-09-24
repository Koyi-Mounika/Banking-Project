package Repository;

import Entity.Account;
import Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;  // <-- Correct import statement

@Repository  // <-- @Repository annotation should be directly above the interface
public interface AccountRepository extends JpaRepository<Account, Long> {
    // Custom query methods can be added here
    Account findByAccountNumber(Long accountNumber);
    Account findByUser(User user);  // Method to find account by associated user
}
