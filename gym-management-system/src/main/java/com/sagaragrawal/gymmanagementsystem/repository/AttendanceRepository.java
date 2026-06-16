package com.sagaragrawal.gymmanagementsystem.repository;

import com.sagaragrawal.gymmanagementsystem.model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByMember_MemberId(Long memberId);

    // 🔥 Used for smart check-in/out
    Attendance findTopByMember_MemberIdOrderByCheckInDesc(Long memberId);
}