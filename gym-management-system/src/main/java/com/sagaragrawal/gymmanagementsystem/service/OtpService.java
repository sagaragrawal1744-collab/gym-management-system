package com.sagaragrawal.gymmanagementsystem.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import org.springframework.stereotype.Service;

@Service
public class OtpService {

    private Map<String,String> otpStorage = new HashMap<>();

    public String generateOtp(String phone){

        String otp = String.valueOf(new Random().nextInt(9000)+1000);

        otpStorage.put(phone, otp);

        return otp;
    }

    public boolean verifyOtp(String phone,String otp){

        return otp != null && otp.equals(otpStorage.get(phone));
    }
}