package com.sagaragrawal.gymmanagementsystem.repository;

import com.sagaragrawal.gymmanagementsystem.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByMember_MemberId(Long memberId);

    List<Payment> findByStatus(String status);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.status = 'APPROVED'")
    Double sumAllPayments();
}