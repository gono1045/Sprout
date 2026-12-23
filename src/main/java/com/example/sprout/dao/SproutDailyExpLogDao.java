package com.example.sprout.dao;

import java.time.LocalDate;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.sprout.model.SproutDailyExpLog;

@Mapper
public interface SproutDailyExpLogDao {

  /** 指定日のデイリーEXPログを取得。存在しない場合は null。 */
  SproutDailyExpLog selectByUserIdAndDate(@Param("userId") Long userId,
                                          @Param("logDate") LocalDate logDate);

  /** 当日分レコードを新規作成する。 */
  void insert(SproutDailyExpLog model);

  /** 当日の獲得EXPを加算する。 */
  void addEarnedExp(@Param("userId") Long userId,
                    @Param("logDate") LocalDate logDate,
                    @Param("delta") int delta);
}
