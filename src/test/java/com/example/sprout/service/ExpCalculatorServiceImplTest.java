package com.example.sprout.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * {@link ExpCalculatorServiceImpl} の単体テスト。
 * <p>
 * Spring コンテキストを使わずに純粋な Java ロジックをテストする。
 * </p>
 */
class ExpCalculatorServiceImplTest {

  private final ExpCalculatorServiceImpl sut = new ExpCalculatorServiceImpl();

  // ===== calcExp =====

  @ParameterizedTest(name = "工数{0}分・達成感★{1} → {2}EXP")
  @CsvSource({
      "60, 1,  60",   // ★1: ボーナス 0
      "60, 2,  65",   // ★2: ボーナス 5
      "60, 3,  70",   // ★3: ボーナス 10
      "60, 4,  80",   // ★4: ボーナス 20
      "60, 5,  90",   // ★5: ボーナス 30
      "0,  5,  30",   // 工数ゼロでも達成感ボーナスは付く
      "90, 3, 100",   // 90分 + 10 = 100EXP
  })
  @DisplayName("calcExp — EXP合計が正しく計算される")
  void calcExp_correct(int durationMin, int satisfaction, int expectedExp) {
    assertThat(sut.calcExp(durationMin, satisfaction)).isEqualTo(expectedExp);
  }

  @Test
  @DisplayName("calcExp — 工数が負の場合は例外")
  void calcExp_negativeDuration_throwsException() {
    assertThatThrownBy(() -> sut.calcExp(-1, 3))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  @DisplayName("calcExp — satisfaction が範囲外の場合は例外")
  void calcExp_invalidSatisfaction_throwsException() {
    assertThatThrownBy(() -> sut.calcExp(30, 0))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> sut.calcExp(30, 6))
        .isInstanceOf(IllegalArgumentException.class);
  }

  // ===== calcLv =====

  @ParameterizedTest(name = "累計EXP {0} → ステージ番号 {1}")
  @CsvSource({
      "0,        1",    // ステージ1  種 (0以上)
      "999,      1",    // ステージ1  境界値
      "1000,     2",    // ステージ2  芽
      "3199,     2",    // ステージ2  境界値
      "3200,     3",    // ステージ3  苗
      "7000,     4",    // ステージ4  若木
      "14500,    5",    // ステージ5  成木
      "28500,    6",    // ステージ6  蕾
      "52000,    7",    // ステージ7  開花
      "90000,    8",    // ステージ8  結実
      "148000,   9",    // ステージ9  豊穣
      "232000,   10",   // ステージ10 大樹
      "999999,   10",   // 上限10に据え置き
  })
  @DisplayName("calcLv — 累計EXPに応じたステージ番号が返る")
  void calcLv_correct(int totalExp, int expectedLv) {
    assertThat(ExpCalculatorServiceImpl.calcLv(totalExp)).isEqualTo(expectedLv);
  }

  // ===== タグ均等分配ルール（ロジック検証のみ） =====

  @Test
  @DisplayName("タグ3件の場合、90EXP → 各30EXP（perTag計算）")
  void distributeExp_perTagCalc() {
    int totalExp = 90;
    int tagCount = 3;
    assertThat(totalExp / tagCount).isEqualTo(30);
  }

  @Test
  @DisplayName("タグ3件の場合、100EXP → 各33EXP（端数切り捨て）")
  void distributeExp_floorRemainder() {
    int totalExp = 100;
    int tagCount = 3;
    assertThat(totalExp / tagCount).isEqualTo(33);
  }
}
