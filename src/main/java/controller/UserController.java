package controller;

import Entity.User;
import Repository.UserRepository;
import Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;


    @PostMapping("/register")
    public User register(@RequestBody User user) {
        return userService.createUser(user);
    }


    @PostMapping("/login")
        public String login(@RequestBody User user) {
            // Fetch list of users based on username
            List<User> existingUsers = userRepository.findByUsername(user.getUsername());

        if (existingUsers != null && !existingUsers.isEmpty()) {
            // Get the first user (or handle case of multiple users if necessary)
            User existingUser = existingUsers.get(0);  // assuming there's only one user with this username

            // Compare plain text password with hashed password using BCrypt
            if (passwordEncoder.matches(user.getPassword(), existingUser.getPassword())) {
                return "Login successful!";
            }
        }

        // If user is not found or password does not match
        return "Invalid username or password.";
    }


    @GetMapping("/{id}")
    public User getUser(@PathVariable Long id) {
        return userService.getUserById(id);
    }


    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }


    @PutMapping("/{id}")
    public User updateUser(@PathVariable Long id, @RequestBody User user) {
        return userService.updateUser(id, user);
    }


    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }
}
