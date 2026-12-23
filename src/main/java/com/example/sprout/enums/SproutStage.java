package com.example.sprout.enums;

/**
 * タグの成長ステージ定義。
 * Lv1〜100の10段階設計。各ステージは10Lv分（例: 種=Lv1〜10、芽=Lv11〜20）。
 * stageIndex は 0〜9 で、(lv-1)/10 で導出する。
 * minExp はそのステージ（Lv N×10+1）に入るために必要な累計EXP。
 *
 * EXP閾値の算出根拠（タグ用、後半ほど重くなる設計）:
 *   種(Lv1-10)  :     0 〜   900  → ステージ入場:    0
 *   芽(11-20)   :  1,000 〜 2,900  → ステージ入場:  1,000
 *   苗(21-30)   :  3,200 〜 6,100  → ステージ入場:  3,200
 *   若木(31-40) :  7,000〜13,000   → ステージ入場:  7,000
 *   成木(41-50) : 14,500〜26,000   → ステージ入場: 14,500
 *   蕾(51-60)   : 28,500〜48,500   → ステージ入場: 28,500
 *   開花(61-70) : 52,000〜84,500   → ステージ入場: 52,000
 *   結実(71-80) : 90,000〜138,000  → ステージ入場: 90,000
 *   豊穣(81-90) :148,000〜218,000  → ステージ入場:148,000
 *   大樹(91-100):232,000〜         → ステージ入場:232,000
 * メインツリーはこの2倍のEXPが必要。
 */
public enum SproutStage {

  SEED       (0,  "種",         0),
  SPROUT     (1,  "芽",     1_000),
  SEEDLING   (2,  "苗",     3_200),
  SAPLING    (3,  "若木",   7_000),
  YOUNG_TREE (4,  "成木",  14_500),
  BUD        (5,  "蕾",    28_500),
  BLOOM      (6,  "開花",  52_000),
  FRUIT      (7,  "結実",  90_000),
  HARVEST    (8,  "豊穣", 148_000),
  GREAT_TREE (9,  "大樹", 232_000);

  /** ステージインデックス（0〜9）。(lv-1)/10 と対応する。 */
  private final int stageIndex;
  private final String stageName;
  /** このステージに入るために必要な累計EXP */
  private final int minExp;

  SproutStage(int stageIndex, String stageName, int minExp) {
    this.stageIndex = stageIndex;
    this.stageName  = stageName;
    this.minExp     = minExp;
  }

  public int    getStageIndex() { return stageIndex; }
  public String getStageName()  { return stageName; }
  public int    getMinExp()     { return minExp; }

  /** 後方互換: Lv番号からステージを返す。旧コードが lv=1〜10 で呼んでいた箇所に使用。 */
  public int getLv() { return stageIndex + 1; }

  /** Lv（1〜100）からステージを返す。 */
  public static SproutStage fromLv(int lv) {
    int idx = Math.min((lv - 1) / 10, 9);
    for (SproutStage s : values()) {
      if (s.stageIndex == idx) return s;
    }
    return SEED;
  }

  /** 累計EXPからステージを返す。Lv100到達後は GREAT_TREE のまま。 */
  public static SproutStage fromExp(int totalExp) {
    SproutStage result = SEED;
    for (SproutStage s : values()) {
      if (totalExp >= s.minExp) result = s;
    }
    return result;
  }

  /** 次ステージの最小EXPを返す（GREAT_TREE の場合は -1）。 */
  public int nextMinExp() {
    SproutStage[] all = values();
    for (int i = 0; i < all.length - 1; i++) {
      if (all[i] == this) return all[i + 1].minExp;
    }
    return -1;
  }
}
