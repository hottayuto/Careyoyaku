package com.example.demo;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    @Autowired
    private ReservationMapper reservationMapper;

    // 指定日付の予約一覧（日付、時間、care_plan_id、treatment_id）を返すAPI
    @GetMapping("/details")
    public List<Reservation> getReservationDetails(@RequestParam LocalDate date) {
        return reservationMapper.findDetailsByDate(date);
    }
}