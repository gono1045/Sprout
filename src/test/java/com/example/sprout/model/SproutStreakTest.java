package com.example.sprout.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** {@link SproutStreak#getDisplayStreak(LocalDate)} の単体テスト。 */
class SproutStreakTest {

  private final LocalDate today = LocalDate.of(2026, 12, 24);

  private SproutStreak streak(LocalDate lastRecorded, LocalDate shieldExpires) {
    SproutStreak streak = new SproutStreak();
    streak.setCurrentStreak(5);
    streak.setLastRecordedDate(lastRecorded);
    streak.setShieldExpiresDate(shieldExpires);
    return streak;
  }

  @Test
  @DisplayName("今日記録していれば現在の日数を表示する")
  void recordedToday() {
    assertThat(streak(today, null).getDisplayStreak(today)).isEqualTo(5);
  }

  @Test
  @DisplayName("昨日記録していれば現在の日数を表示する")
  void recordedYesterday() {
    assertThat(streak(today.minusDays(1), null).getDisplayStreak(today)).isEqualTo(5);
  }

  @Test
  @DisplayName("最終記録が2日前でシールドがなければ0")
  void brokenWithoutShield() {
    assertThat(streak(today.minusDays(2), null).getDisplayStreak(today)).isZero();
  }

  @Test
  @DisplayName("シールドが今日まで有効なら現在の日数を表示する")
  void shieldValidToday() {
    assertThat(streak(today.minusDays(2), today).getDisplayStreak(today)).isEqualTo(5);
  }

  @Test
  @DisplayName("シールドが期限切れなら0")
  void shieldExpired() {
    assertThat(streak(today.minusDays(3), today.minusDays(1)).getDisplayStreak(today)).isZero();
  }

  @Test
  @DisplayName("最終記録日がなければ0")
  void neverRecorded() {
    assertThat(streak(null, null).getDisplayStreak(today)).isZero();
  }
}
