package com.sagaragrawal.gymmanagementsystem.Scheduler;

import com.sagaragrawal.gymmanagementsystem.model.Member;
import com.sagaragrawal.gymmanagementsystem.repository.MemberRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class MembershipScheduler {

    @Autowired
    private MemberRepository memberRepository;

    @Scheduled(cron = "0 0 0 * * ?") // Runs every day at midnight
    public void updateExpiredMembers(){

        List<Member> members = memberRepository.findAll();

        for(Member member : members){

            if(member.getExpiryDate() != null &&
               member.getExpiryDate().isBefore(LocalDate.now())){

                member.setStatus("Expired");
                memberRepository.save(member);
            }
        }

        System.out.println("Checked expired memberships...");
    }
}