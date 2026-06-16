package com.sagaragrawal.gymmanagementsystem.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "payment")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;   // ✅ FIXED

    @ManyToOne
    @JoinColumn(name = "member_id")
    private Member member;

    private Double amount;
    private String plan;
    private String status;
    private String screenshot;

    private LocalDate paymentDate;

    public Payment() {}

    public Long getId() { return id; }

    public Member getMember() { return member; }

    public void setMember(Member member) { this.member = member; }

    public Double getAmount() { return amount; }

    public void setAmount(Double amount) { this.amount = amount; }

    public String getPlan() { return plan; }

    public void setPlan(String plan) { this.plan = plan; }

    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }

    public String getScreenshot() { return screenshot; }

    public void setScreenshot(String screenshot) { this.screenshot = screenshot; }

    public LocalDate getPaymentDate() { return paymentDate; }

    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }
}