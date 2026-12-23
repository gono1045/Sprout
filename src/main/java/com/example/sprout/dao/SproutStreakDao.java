package com.example.sprout.dao;

import java.time.LocalDate;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.sprout.model.SproutStreak;

@Mapper
public interface SproutStreakDao {

    SproutStreak selectByUserId(@Param("userId") Long userId);

    void insert(SproutStreak streak);

    void updateStreak(
        @Param("userId") Long userId,
        @Param("currentStreak") int currentStreak,
        @Param("longestStreak") int longestStreak,
        @Param("lastRecordedDate") LocalDate lastRecordedDate
    );

    void updateShieldExpires(
        @Param("userId") Long userId,
        @Param("shieldExpiresDate") LocalDate shieldExpiresDate
    );
}
