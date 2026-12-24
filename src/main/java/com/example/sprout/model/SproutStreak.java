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
 * ストリーク管理エンティティ（sprout_streak テーブル）
 * ユーザー1人につき1レコード。連続記録日数を管理する。
 * ストリークの判定は日付ベース（0:00〜23:59を1日として扱う）。
 * JPA により DDL が自動生成される。
 */
@Entity
@Table(name = "sprout_streak",
    uniqueConstraints = @UniqueConstraint(columnNames = "user_id"))
public class SproutStreak {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** ユーザーID（1対1） */
  @Column(name = "user_id", nullable = false)
  private Long userId;

  /** 現在の連続記録日数 */
  @Column(name = "current_streak", nullable = false)
  private int currentStreak = 0;

  /** 最長連続記録日数 */
  @Column(name = "longest_streak", nullable = false)
  private int longestStreak = 0;

  /** 最後に記録した日付（翌日に記録がなければストリークをリセット） */
  @Column(name = "last_recorded_date")
  private LocalDate lastRecordedDate;

  /** あまごいてるてる有効期限（null=未使用） */
  @Column(name = "shield_expires_date")
  private LocalDate shieldExpiresDate;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }

  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }

  public int getCurrentStreak() { return currentStreak; }
  public void setCurrentStreak(int currentStreak) { this.currentStreak = currentStreak; }

  public int getLongestStreak() { return longestStreak; }
  public void setLongestStreak(int longestStreak) { this.longestStreak = longestStreak; }

  public LocalDate getLastRecordedDate() { return lastRecordedDate; }
  public void setLastRecordedDate(LocalDate lastRecordedDate) { this.lastRecordedDate = lastRecordedDate; }

  public LocalDate getShieldExpiresDate() { return shieldExpiresDate; }
  public void setShieldExpiresDate(LocalDate shieldExpiresDate) { this.shieldExpiresDate = shieldExpiresDate; }

  /**
   * 画面に表示する連続記録日数。
   * 最終記録日が昨日より前で、有効なシールドもない場合は途切れているため0を返す。
   * DBの値は変更しない（リセットは次の作業記録時に行う）。
   */
  public int getDisplayStreak(LocalDate today) {
    if (lastRecordedDate == null) {
      return 0;
    }
    boolean recent = !lastRecordedDate.isBefore(today.minusDays(1));
    boolean shielded = shieldExpiresDate != null && !today.isAfter(shieldExpiresDate);
    return recent || shielded ? currentStreak : 0;
  }
}
