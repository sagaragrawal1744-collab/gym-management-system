package com.sagaragrawal.gymmanagementsystem.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.sagaragrawal.gymmanagementsystem.model.User;
import com.sagaragrawal.gymmanagementsystem.repository.UserRepository;
import com.sagaragrawal.gymmanagementsystem.service.OtpService;

@RestController
public class PasswordController {

    @Autowired
    private OtpService otpService;

    @Autowired
    private UserRepository repo;

    @Autowired
    private BCryptPasswordEncoder encoder;

    @PostMapping("/sendOtp")
    public String sendOtp(@RequestParam String phone) {

        String otp = otpService.generateOtp(phone);

        System.out.println("OTP for " + phone + " = " + otp);

        return "OTP Sent";
    }

    @PostMapping("/verifyOtp")
    public String verifyOtp(@RequestParam String phone,
                            @RequestParam String otp) {

        if (otpService.verifyOtp(phone, otp)) {
            return "VERIFIED";
        }

        return "FAIL";
    }

    @PostMapping("/createPassword")
    public String createPassword(@RequestParam String phone,
                                 @RequestParam String password) {

        Optional<User> optionalUser = repo.findByUsername(phone);

        User user;

        if (optionalUser.isEmpty()) {

            user = new User();
            user.setUsername(phone);
            user.setPassword(encoder.encode(password));

            // For Spring Security role handling
            user.setRole("ROLE_MEMBER");

            repo.save(user);

            return "User Created and Password Set";
        }

        user = optionalUser.get();
        user.setPassword(encoder.encode(password));

        repo.save(user);

        return "Password Updated Successfully";
    }
}