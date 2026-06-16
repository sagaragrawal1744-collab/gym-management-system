package com.sagaragrawal.gymmanagementsystem.controller;

import com.sagaragrawal.gymmanagementsystem.model.Payment;
import com.sagaragrawal.gymmanagementsystem.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payments")
@CrossOrigin("*")
public class PaymentController {

    @Autowired
    private PaymentRepository paymentRepository;

    // 🔥 GET PAYMENT HISTORY BY MEMBER ID
    @GetMapping("/member/{id}")
    public List<Payment> getPaymentsByMember(@PathVariable Long id){
        return paymentRepository.findByMember_MemberId(id);
    }
}