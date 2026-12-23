package com.example.sprout.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.sprout.dao.SproutDailyExpLogDao;
import com.example.sprout.dao.SproutMainTreeDao;
import com.example.sprout.dao.SproutStreakDao;
import com.example.sprout.dao.WorkLogDao;
import com.example.sprout.enums.SproutStage;
import com.example.sprout.form.WorkLogForm;
import com.example.sprout.model.AiSummaryResult;
import com.example.sprout.model.SproutDailyExpLog;
import com.example.sprout.model.SproutMainTree;
import com.example.sprout.model.SproutStreak;
import com.example.sprout.model.SproutTagList;
import com.example.sprout.model.SproutWorkLog;
import com.example.sprout.model.TagExpResult;
import com.example.sprout.model.WorkLogResult;
import com.example.sprout.security.AccessControlService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 工数記録サービス実装
 */
@Service
public class WorkLogServiceImpl implements WorkLogService {

  private static final Logger logger = LoggerFactory.getLogger(WorkLogServiceImpl.class);

  private static final DateTimeFormatter ISO_FORMATTER =
      DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
          .withZone(java.time.ZoneOffset.UTC);

  private static final int DAILY_EXP_LIMIT = 200;

  @Autowired
  private WorkLogDao workLogDao;

  @Autowired
  private SproutMainTreeDao mainTreeDao;

  @Autowired
  private SproutDailyExpLogDao dailyExpLogDao;

  @Autowired
  private SproutStreakDao streakDao;

  @Autowired
  private ExpCalculatorService expCalculatorService;

  @Autowired
  private SproutTagListService tagListService;

  @Autowired
  private AccessControlService accessControlService;

  @Autowired
  private AiSummaryService aiSummaryService;

  @Value("${ai.summary.enabled:true}")
  private boolean aiSummaryEnabled;

  @Autowired
  private SproutNotificationService notificationService;

  @Override
  @Transactional
  public WorkLogResult save(WorkLogForm form) {
    Long userId = accessControlService.getLoginUserId();

    // EXP 計算
    int totalExp = expCalculatorService.calcExp(form.getDurationMin(), form.getSatisfaction());

    // EXPブーストチェック（とくせいひりょう）
    SproutMainTree treeForBoost = mainTreeDao.selectByUserId(userId);
    if (treeForBoost != null && treeForBoost.getExpBoostRemaining() > 0) {
      totalExp = (int) Math.ceil(totalExp * 1.5);
      mainTreeDao.updateExpBoostRemaining(userId, treeForBoost.getExpBoostRemaining() - 1);
    }

    // デイリー上限チェック（200EXP/日）
    LocalDate today = LocalDate.now();
    SproutDailyExpLog dailyLog = dailyExpLogDao.selectByUserIdAndDate(userId, today);
    int alreadyEarned = (dailyLog != null) ? dailyLog.getEarnedExp() : 0;
    int remaining = Math.max(0, DAILY_EXP_LIMIT - alreadyEarned);
    int effectiveExp = Math.min(totalExp, remaining);
    boolean dailyCapped = (effectiveExp < totalExp);

    // 対象タスクに紐づくタグを取得（旧Lv保持のため List<SproutTagList> で受け取る）
    List<SproutTagList> tagListItems = tagListService.selectTagsByItemId(form.getItemId());
    List<Long> tagIds = tagListItems.stream()
        .map(t -> t.getTagId())
        .collect(Collectors.toList());
    Map<Long, Integer> oldTagLvMap = tagListItems.stream()
        .collect(Collectors.toMap(SproutTagList::getTagId, SproutTagList::getLv));

    // タグへ EXP 分配（有効EXPのみ）
    List<TagExpResult> tagResults = expCalculatorService.distributeExp(userId, tagIds, effectiveExp);

    // タグのステージアップ検知
    tagResults.forEach(t -> {
      int oldLvTag = oldTagLvMap.getOrDefault(t.getTagId(), 1);
      int oldStageIdx = SproutStage.fromLv(oldLvTag).getStageIndex();
      int newStageIdx = SproutStage.fromLv(t.getNewLv()).getStageIndex();
      if (newStageIdx > oldStageIdx) {
        t.setStagedUp(true);
        t.setNewStageName(SproutStage.fromLv(t.getNewLv()).getStageName());
      }
    });

    // ワークログ保存
    SproutWorkLog log = new SproutWorkLog();
    log.setItemId(form.getItemId());
    log.setUserId(userId);
    log.setStartedAt(parseIso(form.getStartedAt()));
    log.setEndedAt(parseIso(form.getEndedAt()));
    log.setDurationMin(form.getDurationMin());
    log.setSatisfaction(form.getSatisfaction());
    log.setMemo(form.getMemo());
    log.setExpTotal(totalExp);
    log.setCreatedAt(LocalDateTime.now());

    workLogDao.insert(log);

    // メインツリーへ EXP 加算
    boolean mainTreeLeveledUp = false;
    boolean mainTreeStagedUp  = false;
    String  mainTreeStageName = null;
    int mainTreeLv = 1;
    int mainTreeCurrentExp = 0;
    int mainTreeNextLvExp = 1_000;
    if (effectiveExp > 0) {
      SproutMainTree tree = mainTreeDao.selectByUserId(userId);
      if (tree == null) {
        tree = new SproutMainTree();
        tree.setUserId(userId);
        tree.setTotalExp(effectiveExp);
        tree.setLv(SproutStage.fromExp(effectiveExp).getLv());
        tree.setMebukiWater(0);
        tree.setCreatedAt(LocalDateTime.now());
        tree.setUpdatedAt(LocalDateTime.now());
        mainTreeDao.insert(tree);
        mainTreeCurrentExp = effectiveExp;
      } else {
        int oldLv   = tree.getLv();
        int newExp  = tree.getTotalExp() + effectiveExp;
        int newLv   = SproutStage.fromExp(newExp).getLv();
        mainTreeDao.updateExp(userId, newExp, newLv);
        mainTreeLeveledUp = newLv > oldLv;
        mainTreeStagedUp  = SproutStage.fromLv(newLv).getStageIndex() > SproutStage.fromLv(oldLv).getStageIndex();
        mainTreeStageName = SproutStage.fromLv(newLv).getStageName();
        mainTreeLv = newLv;
        mainTreeCurrentExp = newExp;
      }
      SproutStage stage = SproutStage.fromExp(mainTreeCurrentExp);
      int nextMin = stage.nextMinExp();
      mainTreeNextLvExp = nextMin > 0 ? nextMin : mainTreeCurrentExp + 1_000;
    } else {
      SproutMainTree tree = mainTreeDao.selectByUserId(userId);
      if (tree != null) {
        mainTreeCurrentExp = tree.getTotalExp();
        SproutStage stage = SproutStage.fromExp(mainTreeCurrentExp);
        int nextMin = stage.nextMinExp();
        mainTreeNextLvExp = nextMin > 0 ? nextMin : mainTreeCurrentExp + 1_000;
      }
    }

    // デイリーEXPログ更新
    if (effectiveExp > 0) {
      if (dailyLog == null) {
        SproutDailyExpLog newLog = new SproutDailyExpLog();
        newLog.setUserId(userId);
        newLog.setLogDate(today);
        newLog.setEarnedExp(effectiveExp);
        dailyExpLogDao.insert(newLog);
      } else {
        dailyExpLogDao.addEarnedExp(userId, today, effectiveExp);
      }
    }

    // ストリーク更新
    int streakDays = 0;
    boolean streakBroken = false;
    SproutStreak streak = streakDao.selectByUserId(userId);
    if (streak == null) {
      SproutStreak newStreak = new SproutStreak();
      newStreak.setUserId(userId);
      newStreak.setCurrentStreak(1);
      newStreak.setLongestStreak(1);
      newStreak.setLastRecordedDate(today);
      streakDao.insert(newStreak);
      streakDays = 1;
    } else if (!today.equals(streak.getLastRecordedDate())) {
      boolean continued = today.minusDays(1).equals(streak.getLastRecordedDate());
      if (continued) {
        int newCurrent = streak.getCurrentStreak() + 1;
        int newLongest = Math.max(streak.getLongestStreak(), newCurrent);
        streakDao.updateStreak(userId, newCurrent, newLongest, today);
        streakDays = newCurrent;
      } else {
        // あまごいてるてるシールドチェック
        boolean shielded = streak.getShieldExpiresDate() != null
            && !today.isAfter(streak.getShieldExpiresDate());
        if (shielded) {
          // シールド発動: ストリーク継続扱い（前日記録済みとして更新）
          int newCurrent = streak.getCurrentStreak() + 1;
          int newLongest = Math.max(streak.getLongestStreak(), newCurrent);
          streakDao.updateStreak(userId, newCurrent, newLongest, today);
          streakDao.updateShieldExpires(userId, null);
          streakDays = newCurrent;
        } else {
          streakBroken = streak.getCurrentStreak() > 0;
          streakDao.updateStreak(userId, 1, streak.getLongestStreak(), today);
          streakDays = 1;
        }
      }
    } else {
      streakDays = streak.getCurrentStreak();
    }

    // AI要約生成（memoが空でない場合、かつai.summary.enabled=trueの場合のみ）
    String aiTitle        = null;
    String aiSummary      = null;
    boolean aiSummaryFailed = false;
    String memo = form.getMemo();
    if (aiSummaryEnabled && memo != null && !memo.isBlank()) {
      try {
        AiSummaryResult aiResult = aiSummaryService.summarize(memo);
        if (aiResult != null) {
          aiTitle   = aiResult.getTitle();
          aiSummary = aiResult.getSummary();
          // 空文字はnullに統一（スキップ扱い）
          if (aiSummary != null && aiSummary.isBlank()) aiSummary = null;
          if (aiTitle   != null && aiTitle.isBlank())   aiTitle   = null;
          // AiSummaryService 内部でフォールバックした場合（LM Studio 未起動等）
          if (aiResult.isFallback()) {
            aiSummaryFailed = true;
          }
        }
      } catch (Exception e) {
        logger.warn("AI要約生成に失敗しました（フォールバック: スキップ）", e);
        aiSummaryFailed = true;
      }
    }

    // AI失敗時: DB更新 + 通知作成
    if (aiSummaryFailed) {
      try {
        workLogDao.updateAiSummaryFailed(log.getId(), userId);
        notificationService.create(userId, "AI_SUMMARY_FAILED",
            "{\"workLogId\":" + log.getId() + "}");
      } catch (Exception e) {
        logger.error("AI失敗通知の作成に失敗しました workLogId={}", log.getId(), e);
      }
    }

    // レスポンス構築
    WorkLogResult result = new WorkLogResult();
    result.setExpTotal(effectiveExp);
    result.setDurationMin(form.getDurationMin());
    result.setTagResults(tagResults);
    result.setWorkLogId(log.getId());
    result.setItemId(form.getItemId());
    result.setAiTitle(aiTitle);
    result.setAiSummary(aiSummary);
    result.setAiSummaryFailed(aiSummaryFailed);
    result.setDailyCapped(dailyCapped);
    result.setMainTreeLeveledUp(mainTreeLeveledUp);
    result.setMainTreeStagedUp(mainTreeStagedUp);
    result.setMainTreeStageName(mainTreeStageName);
    result.setMainTreeLv(mainTreeLv);
    result.setMainTreeCurrentExp(mainTreeCurrentExp);
    result.setMainTreeNextLvExp(mainTreeNextLvExp);
    result.setStreakDays(streakDays);
    result.setStreakBroken(streakBroken);
    return result;
  }

  // ===== private =====

  private LocalDateTime parseIso(String iso) {
    if (iso == null || iso.isBlank()) return LocalDateTime.now();
    try {
      return LocalDateTime.parse(iso, ISO_FORMATTER);
    } catch (Exception e) {
      // フォールバック: 末尾 Z なし
      return LocalDateTime.parse(iso.replace("Z", ""),
          DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS"));
    }
  }
}
