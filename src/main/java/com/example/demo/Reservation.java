package com.example.demo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import lombok.Data;

@Data
public class Reservation {
    private int id;
    private Integer userId;
    private Integer carePlanId;
    private LocalDate reservationDate;
    private LocalTime reservationTime;
    private Integer durationMinutes;
    private String status;
    private String memo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
