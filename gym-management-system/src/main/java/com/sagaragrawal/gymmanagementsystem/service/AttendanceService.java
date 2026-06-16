package com.sagaragrawal.gymmanagementsystem.service;

import com.sagaragrawal.gymmanagementsystem.model.Attendance;
import com.sagaragrawal.gymmanagementsystem.model.Member;
import com.sagaragrawal.gymmanagementsystem.repository.AttendanceRepository;
import com.sagaragrawal.gymmanagementsystem.repository.MemberRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private MemberRepository memberRepository;

    // ==============================
    // ✅ QR SCAN FLOW
    // ==============================
    public String scanQR(String qr) {
        try {
            // Example QR: "1-GYM-SECURE"
            String[] parts = qr.split("-");
            Long memberId = Long.parseLong(parts[0]);

            Member member = memberRepository.findById(memberId)
                    .orElseThrow(() -> new RuntimeException("Member not found"));

            // Check membership expiry
            if (member.getExpiryDate().isBefore(LocalDate.now())) {
                return "DENIED_EXPIRED";
            }

            // Check in
            Attendance attendance = new Attendance();
            attendance.setMember(member);
            attendance.setCheckIn(LocalDateTime.now());
            attendance.setStatus("PRESENT");

            attendanceRepository.save(attendance);

            // Return success message
            return "WELCOME " + member.getName() +
                    " | Plan: " + member.getPlan() +
                    " | Expiry: " + member.getExpiryDate();

        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }

    // ==============================
    // ✅ CHECK IN (manual)
    // ==============================
    public Attendance checkIn(Long memberId) {

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("Member not found"));

        Attendance attendance = new Attendance();
        attendance.setMember(member);
        attendance.setCheckIn(LocalDateTime.now());
        attendance.setStatus("PRESENT");

        return attendanceRepository.save(attendance);
    }

    // ==============================
    // ✅ CHECK OUT
    // ==============================
    public Attendance checkOut(Long attendanceId) {

        Attendance attendance = attendanceRepository.findById(attendanceId)
                .orElseThrow(() -> new RuntimeException("Attendance not found"));

        attendance.setCheckOut(LocalDateTime.now());

        return attendanceRepository.save(attendance);
    }

    // ==============================
    // ✅ GET ALL
    // ==============================
    public List<Attendance> getAll() {
        return attendanceRepository.findAll();
    }

    // ==============================
    // ✅ GET BY MEMBER
    // ==============================
    public List<Attendance> getHistory(Integer memberId) {
        return attendanceRepository.findByMember_MemberId(memberId.longValue());
    }
}