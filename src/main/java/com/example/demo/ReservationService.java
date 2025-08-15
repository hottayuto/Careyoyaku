package com.example.demo;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class ReservationService {

    // 30分単位に切り上げるメソッド
    public int ceilTo30Minutes(int minutes) {
        return ((minutes + 29) / 30) * 30;
    }

    // 予約時間から予約枠を複数取得するメソッド
    public List<LocalTime> getReservedTimeSlots(LocalTime startTime, int treatmentDurationMinutes) {
        List<LocalTime> slots = new ArrayList<>();
        int totalMinutes = ceilTo30Minutes(treatmentDurationMinutes);
        int numberOfSlots = totalMinutes / 30;

        for (int i = 0; i < numberOfSlots; i++) {
            slots.add(startTime.plusMinutes(i * 30));
        }
        return slots;
    }

    // ここに予約処理（DB登録や空き確認）のロジックもまとめることが多い
}
