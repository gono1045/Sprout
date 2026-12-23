package com.example.sprout.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * 日次EXP上限管理エンティティ（sprout_daily_exp_log テーブル）
 * ユーザー×日付で1レコード。デイリーEXP上限（200）管理に使用する。
 * JPA により DDL が自動生成される。
 */
@Entity
@Table(name = "sprout_daily_exp_log",
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "log_date"}))
public class SproutDailyExpLog {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** ユーザーID */
  @Column(name = "user_id", nullable = false)
  private Long userId;

  /** 対象日 */
  @Column(name = "log_date", nullable = false)
  private LocalDate logDate;

  /** 当日獲得済みEXP合計 */
  @Column(name = "earned_exp", nullable = false)
  private int earnedExp = 0;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }

  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }

  public LocalDate getLogDate() { return logDate; }
  public void setLogDate(LocalDate logDate) { this.logDate = logDate; }

  public int getEarnedExp() { return earnedExp; }
  public void setEarnedExp(int earnedExp) { this.earnedExp = earnedExp; }

  /** デイリー上限（200EXP）に達しているか */
  public boolean isCapped() { return earnedExp >= 200; }
}
