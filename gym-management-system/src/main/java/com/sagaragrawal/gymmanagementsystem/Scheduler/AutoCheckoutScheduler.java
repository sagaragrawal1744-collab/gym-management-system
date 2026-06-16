package com.sagaragrawal.gymmanagementsystem.Scheduler;

import com.sagaragrawal.gymmanagementsystem.model.Attendance;
import com.sagaragrawal.gymmanagementsystem.repository.AttendanceRepository;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class AutoCheckoutScheduler {

    private final AttendanceRepository repo;

    public AutoCheckoutScheduler(AttendanceRepository repo) {
        this.repo = repo;
    }

    @Scheduled(cron = "0 0 23 * * ?")
    public void autoCheckout() {

        List<Attendance> list = repo.findAll();

        for (Attendance a : list) {
            if (a.getCheckOut() == null) {
                a.setCheckOut(LocalDateTime.now());
                a.setStatus("OUT");
            }
        }

        repo.saveAll(list);
    }
}