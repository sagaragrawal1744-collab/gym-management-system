package com.sagaragrawal.gymmanagementsystem.repository;

import com.sagaragrawal.gymmanagementsystem.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {

    long countByStatus(String status);
}