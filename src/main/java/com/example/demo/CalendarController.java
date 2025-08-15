package com.example.demo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CalendarController {

    @Autowired
    private ReservationMapper reservationMapper; // MyBatisのMapper

    // --- カレンダーの空き状況を返すGETメソッド ---
    @GetMapping("/calendar-status")
    public Map<Integer, String> getCalendarStatus(
            @RequestParam int year,
            @RequestParam int month) {

        Map<Integer, String> statusMap = new HashMap<>();

        int totalDays = YearMonth.of(year, month).lengthOfMonth();
        int maxCount = 19; // ※後に変更必要(保守性が低い)

        for (int day = 1; day <= totalDays; day++) {
            LocalDate date = LocalDate.of(year, month, day);
            // その日付に登録済の予約件数をDBからカウントするMapper呼び出し
            int reservedCount = reservationMapper.countByReservationDate(date);

            String mark;
            if (reservedCount >= maxCount) {
                mark = "✕"; // 満席
            } else if (reservedCount >= maxCount * 0.6) {
                mark = "△"; // 残りわずか
            } else {
                mark = "〇"; // 空きあり
            }

            statusMap.put(day, mark);
        }

        return statusMap;
    }

    // --- 予約登録用DTO ---
    public static class ReservationRequest {
        public Integer userId;
        public Integer carePlanId;
        public String reservationDate;  // yyyy-MM-dd
        public String reservationTime;  // HH:mm
        public String status;
        public String memo;
    }

    // --- 新規予約登録POSTメソッド ---
    @PostMapping("/reservations")
    public ResponseEntity<?> createReservation(@RequestBody ReservationRequest request) {
        try {
            LocalDate date = LocalDate.parse(request.reservationDate);
            LocalTime time = LocalTime.parse(request.reservationTime);

            Reservation reservation = new Reservation();
            reservation.setUserId(request.userId);
            reservation.setCarePlanId(request.carePlanId);
            reservation.setReservationDate(date);
            reservation.setReservationTime(time);
            reservation.setStatus(request.status);
            reservation.setMemo(request.memo);
            reservation.setCreatedAt(LocalDateTime.now());
            reservation.setUpdatedAt(LocalDateTime.now());

            reservationMapper.insert(reservation);

            return ResponseEntity.ok(reservation);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("予約登録に失敗しました: " + e.getMessage());
        }
    }
}
