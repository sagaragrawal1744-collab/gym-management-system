package com.sagaragrawal.gymmanagementsystem;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.sagaragrawal.gymmanagementsystem.model.User;
import com.sagaragrawal.gymmanagementsystem.repository.UserRepository;

@RestController
@CrossOrigin
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserRepository repo;

    @Autowired
    private BCryptPasswordEncoder encoder;

    // Member sets password
    @PostMapping("/setPassword")
    public String setPassword(@RequestParam String username,
                              @RequestParam String password) {

        Optional<User> optionalUser = repo.findByUsername(username);

        if (optionalUser.isEmpty()) {
            return "User not found";
        }

        User user = optionalUser.get();

        String hashed = encoder.encode(password);

        user.setPassword(hashed);

        repo.save(user);

        return "Password Set Successfully";
    }
}