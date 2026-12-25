package com.example.sprout.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SproutTagListTest {

  @Test
  @DisplayName("getExpPct — 次のステージまでの進み具合を返す")
  void getExpPct_returnsProgressWithinStage() {
    assertThat(tag(1, 0).getExpPct()).isZero();
    assertThat(tag(1, 500).getExpPct()).isEqualTo(50);
    // 芽（1,000〜3,200）の中間
    assertThat(tag(11, 2_100).getExpPct()).isEqualTo(50);
  }

  @Test
  @DisplayName("getExpPct — 0〜100 の範囲に収め、最終ステージは 100")
  void getExpPct_isBounded() {
    assertThat(tag(1, 5_000).getExpPct()).isEqualTo(100);
    assertThat(tag(11, 0).getExpPct()).isZero();
    assertThat(tag(91, 232_000).getExpPct()).isEqualTo(100);
  }

  private SproutTagList tag(int lv, int exp) {
    SproutTagList tag = new SproutTagList();
    tag.setLv(lv);
    tag.setExp(exp);
    return tag;
  }
}
