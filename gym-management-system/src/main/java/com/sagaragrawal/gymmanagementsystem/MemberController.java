package com.sagaragrawal.gymmanagementsystem;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.sagaragrawal.gymmanagementsystem.model.Member;
import com.sagaragrawal.gymmanagementsystem.model.Payment;
import com.sagaragrawal.gymmanagementsystem.model.User;
import com.sagaragrawal.gymmanagementsystem.repository.MemberRepository;
import com.sagaragrawal.gymmanagementsystem.repository.PaymentRepository;
import com.sagaragrawal.gymmanagementsystem.repository.UserRepository;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.io.File;
import java.nio.file.*;

@RestController
@RequestMapping("/members")
@CrossOrigin(origins = "*")
public class MemberController {

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder encoder;

    private final String UPLOAD_DIR = "uploads/";

    // ================= CREATE UPLOAD DIR =================
    private void createUploadDir() {
        File dir = new File(UPLOAD_DIR);
        if (!dir.exists()) dir.mkdirs();
    }

    // ================= GET MEMBERS =================
    @GetMapping
    public ResponseEntity<?> getMembers(
            @RequestParam String role,
            @RequestParam(required = false) Long memberId) {

        if ("MEMBER".equalsIgnoreCase(role)) {
            if (memberId == null)
                return ResponseEntity.badRequest().body("memberId required");

            return memberRepository.findById(memberId)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        }

        return ResponseEntity.ok(memberRepository.findAll());
    }

    // ================= ADD MEMBER =================
    @PostMapping
    public ResponseEntity<?> addMember(@RequestBody Member member,
                                       @RequestParam String role) {

        if ("MEMBER".equalsIgnoreCase(role))
            return ResponseEntity.status(403).body("Not allowed");

        LocalDate today = LocalDate.now();

        member.setJoinDate(today);
        member.setStatus("Active");

        setExpiry(member, today);

        Member saved = memberRepository.save(member);

        // Create login
        User user = new User();
        user.setUsername(saved.getPhone());
        user.setPassword(encoder.encode("temp123"));
        user.setRole("MEMBER");
        user.setMemberId(saved.getMemberId());

        userRepository.save(user);

        return ResponseEntity.ok(saved);
    }

    // ================= DELETE =================
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMember(@PathVariable Long id,
                                          @RequestParam String role) {

        if ("MEMBER".equalsIgnoreCase(role))
            return ResponseEntity.status(403).body("Not allowed");

        if (!memberRepository.existsById(id))
            return ResponseEntity.notFound().build();

        memberRepository.deleteById(id);
        return ResponseEntity.ok("Deleted");
    }

    // ================= UPLOAD PHOTO =================
    @PostMapping("/upload/{id}")
    public ResponseEntity<?> uploadPhoto(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) throws Exception {

        createUploadDir();

        Member m = memberRepository.findById(id).orElse(null);
        if (m == null)
            return ResponseEntity.notFound().build();

        if (file.isEmpty())
            return ResponseEntity.badRequest().body("File empty");

        String fileName = "profile_" + id + "_" +
                file.getOriginalFilename().replaceAll("\\s+", "");

        Path path = Paths.get(UPLOAD_DIR + fileName);
        Files.write(path, file.getBytes());

        m.setPhoto(fileName);
        memberRepository.save(m);

        return ResponseEntity.ok(fileName);
    }

    // ================= STATS =================
    @GetMapping("/stats")
    public ResponseEntity<?> getStats(@RequestParam String role) {

        if ("MEMBER".equalsIgnoreCase(role)) {
            return ResponseEntity.ok("Total:1,Active:1,Expired:0,Revenue:0");
        }

        long total = memberRepository.count();
        long active = memberRepository.countByStatus("Active");
        long expired = memberRepository.countByStatus("Expired");

        Double revenue = paymentRepository.sumAllPayments();
        if (revenue == null) revenue = 0.0;

        return ResponseEntity.ok(
                "Total:" + total +
                ",Active:" + active +
                ",Expired:" + expired +
                ",Revenue:" + revenue
        );
    }

    // ================= PAYMENT HISTORY =================
    @GetMapping("/payments/{memberId}")
    public ResponseEntity<?> getPaymentHistory(@PathVariable Long memberId) {
        return ResponseEntity.ok(
                paymentRepository.findByMember_MemberId(memberId)
        );
    }

    // ================= UPLOAD PAYMENT =================
    @PostMapping("/payment/upload")
    public ResponseEntity<?> uploadPayment(
            @RequestParam("file") MultipartFile file) throws Exception {

        createUploadDir();

        if (file.isEmpty())
            return ResponseEntity.badRequest().body("File empty");

        String fileName = "payment_" + System.currentTimeMillis() + "_" +
                file.getOriginalFilename();

        Path path = Paths.get(UPLOAD_DIR + fileName);
        Files.copy(file.getInputStream(), path);

        return ResponseEntity.ok(fileName);
    }

    // ================= CREATE PAYMENT =================
    @PostMapping("/payment/request")
    public ResponseEntity<?> createPayment(
            @RequestParam Long memberId,
            @RequestParam Double amount,
            @RequestParam String plan,
            @RequestParam String screenshot
    ) {

        Member m = memberRepository.findById(memberId).orElse(null);
        if (m == null)
            return ResponseEntity.status(404).body("Member not found");

        Payment p = new Payment();
        p.setMember(m);
        p.setAmount(amount);
        p.setPlan(plan);
        p.setScreenshot(screenshot);
        p.setStatus("PENDING");
        p.setPaymentDate(LocalDate.now());

        return ResponseEntity.ok(paymentRepository.save(p));
    }

    // ================= PENDING PAYMENTS =================
    @GetMapping("/payment/pending")
    public ResponseEntity<?> getPendingPayments() {
        return ResponseEntity.ok(
                paymentRepository.findByStatus("PENDING")
        );
    }

    // ================= APPROVE PAYMENT =================
    @PostMapping("/payment/approve/{id}")
    public ResponseEntity<?> approvePayment(@PathVariable Long id) {

        Payment p = paymentRepository.findById(id).orElse(null);
        if (p == null)
            return ResponseEntity.notFound().build();

        p.setStatus("APPROVED");

        Member m = p.getMember();
        LocalDate today = LocalDate.now();

        setExpiry(m, today);
        m.setStatus("Active");

        memberRepository.save(m);
        return ResponseEntity.ok(paymentRepository.save(p));
    }

    // ================= PLAN LOGIC =================
    private void setExpiry(Member m, LocalDate date) {

        if (m.getPlan() == null) return;

        switch (m.getPlan().toLowerCase()) {
            case "monthly" -> m.setExpiryDate(date.plusMonths(1));
            case "quarterly" -> m.setExpiryDate(date.plusMonths(3));
            case "yearly" -> m.setExpiryDate(date.plusYears(1));
        }
    }
}