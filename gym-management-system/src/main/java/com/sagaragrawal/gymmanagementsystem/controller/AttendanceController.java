package com.sagaragrawal.gymmanagementsystem.controller;

import com.sagaragrawal.gymmanagementsystem.model.Attendance;
import com.sagaragrawal.gymmanagementsystem.service.AttendanceService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/attendance")
@CrossOrigin // allow requests from frontend
public class AttendanceController {

    private final AttendanceService service;

    public AttendanceController(AttendanceService service) {
        this.service = service;
    }

    // ==============================
    // 🔥 QR SCAN (POST for scanner)
    // ==============================
    @PostMapping("/scan")
    public String scanQRPost(@RequestParam String qr) {
        return service.scanQR(qr);
    }

    // ==============================
    // ✅ Optional GET for browser testing
    // ==============================
    @GetMapping("/scan")
    public String scanQRGet(@RequestParam String qr) {
        return service.scanQR(qr);
    }

    // ==============================
    // 📜 MEMBER HISTORY
    // ==============================
    @GetMapping("/history/{memberId}")
    public List<Attendance> getHistory(@PathVariable Integer memberId) {
        return service.getHistory(memberId);
    }

    // ==============================
    // 📊 ADMIN - ALL ATTENDANCE
    // ==============================
    @GetMapping("/all")
    public List<Attendance> getAll() {
        return service.getAll();
    }
}