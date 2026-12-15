package com.example.sprout.model;

import java.util.List;

/**
 * 工数記録の登録結果（フロントエンドへのレスポンス）
 */
public class WorkLogResult {

  /** 今回獲得した合計 EXP */
  private int expTotal;
  /** 計測時間（分） */
  private int durationMin;
  /** タグ別 EXP 付与結果 */
  private List<TagExpResult> tagResults;
  /** 保存したワークログID（木の実保存時に利用） */
  private Long workLogId;
  /** タスクID（木の実保存時のタグ継承に利用） */
  private Long itemId;
  /** AI生成タイトル（メモなし or 要約失敗の場合は null） */
  private String aiTitle;
  /** AI要約テキスト（メモなし or 要約失敗の場合は null） */
  private String aiSummary;
  /** AI要約生成に失敗した場合 true（LM Studio 未起動等） */
  private boolean aiSummaryFailed;
  /** デイリー上限（200EXP）に達した場合 true */
  private boolean dailyCapped;
  /** メインツリーがLvアップした場合 true */
  private boolean mainTreeLeveledUp;
  /** メインツリーがステージアップした場合 true */
  private boolean mainTreeStagedUp;
  /** ステージアップ後のステージ名 */
  private String mainTreeStageName;
  /** メインツリーの新Lv */
  private int mainTreeLv;
  /** 更新後のメインツリー累計EXP */
  private int mainTreeCurrentExp;
  /** 次のLvアップに必要なEXP閾値 */
  private int mainTreeNextLvExp;

  public int getExpTotal()   { return expTotal; }
  public void setExpTotal(int v) { this.expTotal = v; }

  public int getDurationMin()  { return durationMin; }
  public void setDurationMin(int v) { this.durationMin = v; }

  public List<TagExpResult> getTagResults() { return tagResults; }
  public void setTagResults(List<TagExpResult> v) { this.tagResults = v; }

  public Long getWorkLogId() { return workLogId; }
  public void setWorkLogId(Long v) { this.workLogId = v; }

  public Long getItemId() { return itemId; }
  public void setItemId(Long v) { this.itemId = v; }

  public String getAiTitle() { return aiTitle; }
  public void setAiTitle(String v) { this.aiTitle = v; }

  public String getAiSummary() { return aiSummary; }
  public void setAiSummary(String v) { this.aiSummary = v; }

  public boolean isAiSummaryFailed() { return aiSummaryFailed; }
  public void setAiSummaryFailed(boolean v) { this.aiSummaryFailed = v; }

  public boolean isDailyCapped() { return dailyCapped; }
  public void setDailyCapped(boolean v) { this.dailyCapped = v; }

  public boolean isMainTreeLeveledUp() { return mainTreeLeveledUp; }
  public void setMainTreeLeveledUp(boolean v) { this.mainTreeLeveledUp = v; }

  public boolean isMainTreeStagedUp() { return mainTreeStagedUp; }
  public void setMainTreeStagedUp(boolean v) { this.mainTreeStagedUp = v; }

  public String getMainTreeStageName() { return mainTreeStageName; }
  public void setMainTreeStageName(String v) { this.mainTreeStageName = v; }

  public int getMainTreeLv() { return mainTreeLv; }
  public void setMainTreeLv(int v) { this.mainTreeLv = v; }

  public int getMainTreeCurrentExp() { return mainTreeCurrentExp; }
  public void setMainTreeCurrentExp(int v) { this.mainTreeCurrentExp = v; }

  public int getMainTreeNextLvExp() { return mainTreeNextLvExp; }
  public void setMainTreeNextLvExp(int v) { this.mainTreeNextLvExp = v; }

  /** 更新後の連続記録日数 */
  private int streakDays;
  /** ストリークがリセットされた場合 true */
  private boolean streakBroken;

  public int getStreakDays() { return streakDays; }
  public void setStreakDays(int v) { this.streakDays = v; }

  public boolean isStreakBroken() { return streakBroken; }
  public void setStreakBroken(boolean v) { this.streakBroken = v; }
}
