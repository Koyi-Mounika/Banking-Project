package Security;

import Entity.Account;
import Entity.Transaction;
import Entity.User;
import Repository.AccountRepository;
import Repository.TransactionRepository;
import Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.userdetails.User.UserBuilder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomUserDetailsService implements org.springframework.security.core.userdetails.UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        List<User> users = userRepository.findByUsername(username);

        // Check if no users found
        if (users.isEmpty()) {
            throw new UsernameNotFoundException("User not found with username: " + username);
        }

        // Get the first user (assuming usernames are unique)
        User user = users.get(0);

        // Fetch the associated account and transactions if needed (not currently used)
        Account account = accountRepository.findByUser(user);
        List<Transaction> transactions = transactionRepository.findByUser(user);

        // Create the UserDetails object
        UserBuilder userBuilder = org.springframework.security.core.userdetails.User.withUsername(user.getUsername());
        userBuilder.password(user.getPassword());
        userBuilder.roles(user.getRole().toString());

        // Return the UserDetails object (you can modify this if you want to include custom user details)
        return userBuilder.build();
    }
}
