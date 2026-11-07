package com.example.sprout.dao;

import java.time.LocalDate;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface StreakStatsDao {

    int countWorkLogSince(@Param("userId") Long userId, @Param("since") LocalDate since);

    int countKnowledgeSince(@Param("userId") Long userId, @Param("since") LocalDate since);
}
