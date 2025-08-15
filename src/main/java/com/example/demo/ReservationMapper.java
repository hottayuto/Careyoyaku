package com.example.demo;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ReservationMapper {

    // 予約詳細を日付で取得
    List<Reservation> findDetailsByDate(@Param("date") LocalDate date);

    // 予約を挿入（戻り値は件数）
    int insert(Reservation reservation);

    // 指定日付の予約件数を取得
    int countByReservationDate(LocalDate date);

    // 重複予約の件数を取得
    int countOverlappingReservations(Map<String, Object> params);
}
