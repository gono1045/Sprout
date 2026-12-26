package com.example.sprout.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.sprout.dao.SproutKnowledgeDao;
import com.example.sprout.dao.SproutKnowledgeTagDao;
import com.example.sprout.dao.SproutMainTreeDao;
import com.example.sprout.model.KnowledgeListItem;
import com.example.sprout.model.KnowledgeUpdateResult;
import com.example.sprout.model.SproutKnowledge;
import com.example.sprout.model.SproutKnowledgeTag;
import com.example.sprout.model.TagExpResult;
import com.example.sprout.security.AccessControlService;

/**
 * {@link KnowledgeService} 実装
 */
@Service
public class KnowledgeServiceImpl implements KnowledgeService {

  @Autowired
  private SproutKnowledgeDao knowledgeDao;

  @Autowired
  private SproutKnowledgeTagDao knowledgeTagDao;

  @Autowired
  private AccessControlService accessControlService;

  @Autowired
  private SproutTagListService tagListService;

  @Autowired
  private ExpCalculatorService expCalculatorService;

  @Autowired
  private SproutMainTreeDao mainTreeDao;

  /** めぶきのみず付与デイリー上限 */
  private static final int MEBUKI_WATER_DAILY_LIMIT = 3;

  @Override
  public List<KnowledgeListItem> getList(String sortKey) {
    Long userId = accessControlService.getLoginUserId();
    String sort = (sortKey == null || sortKey.isBlank()) ? "new" : sortKey;
    return knowledgeDao.selectListByUserId(userId, sort);
  }

  @Override
  @Transactional
  public void delete(Long id) {
    Long userId = accessControlService.getLoginUserId();
    // 中間テーブルを先に削除してから本体を削除
    knowledgeTagDao.deleteByKnowledgeId(id, userId);
    knowledgeDao.deleteById(id, userId);
  }

  @Override
  @Transactional
  public List<TagExpResult> saveFromWorkLog(Long workLogId, Long itemId, String title, String aiSummary) {
    Long userId = accessControlService.getLoginUserId();

    // 木の実本体を登録
    SproutKnowledge knowledge = new SproutKnowledge();
    knowledge.setUserId(userId);
    knowledge.setWorkLogId(workLogId);
    knowledge.setItemId(itemId);
    knowledge.setTitle(title);
    knowledge.setAiSummary(aiSummary);
    knowledge.setCreatedAt(LocalDateTime.now());
    knowledgeDao.insert(knowledge);

    // タスクに紐づくタグを継承して中間テーブルに登録
    List<Long> tagIds = tagListService.selectTagsByItemId(itemId)
        .stream()
        .map(t -> t.getTagId())
        .collect(Collectors.toList());
    if (!tagIds.isEmpty()) {
      Long knowledgeId = knowledge.getId();
      List<SproutKnowledgeTag> tags = tagIds.stream().map(tagId -> {
        SproutKnowledgeTag tag = new SproutKnowledgeTag();
        tag.setKnowledgeId(knowledgeId);
        tag.setTagId(tagId);
        tag.setUserId(userId);
        return tag;
      }).collect(Collectors.toList());
      knowledgeTagDao.insertBatch(tags);
    }

    // めぶきのみず付与（デイリー上限3回）
    try {
      int todayCount = knowledgeDao.countTodayMebukiWaterGiven(userId);
      if (todayCount < MEBUKI_WATER_DAILY_LIMIT) {
        mainTreeDao.incrementMebukiWater(userId, 1);
        knowledgeDao.markMebukiWaterGiven(knowledge.getId(), userId);
      }
    } catch (Exception e) {
      org.slf4j.LoggerFactory.getLogger(getClass()).error("めぶきのみず付与に失敗しました itemId={}", itemId, e);
    }
    return Collections.emptyList();
  }

  @Override
  @Transactional
  public void saveMemo(String title, String memo) {
    saveFromWorkLog(null, null, title, memo);
  }

  @Override
  @Transactional
  public KnowledgeUpdateResult update(Long id, String title, String aiSummary) {
    Long userId = accessControlService.getLoginUserId();
    knowledgeDao.update(id, title, aiSummary, userId);

    return new KnowledgeUpdateResult(Collections.emptyList(), false);
  }

  @Override
  @Transactional
  public List<TagExpResult> merge(List<Long> ids, String title, String aiSummary) {
    Long userId = accessControlService.getLoginUserId();

    // 対象の実が持つタグIDを重複なく収集
    Set<Long> tagIdSet = new LinkedHashSet<>();
    for (Long id : ids) {
      List<SproutKnowledgeTag> tags = knowledgeTagDao.selectByKnowledgeId(id, userId);
      tags.stream().map(SproutKnowledgeTag::getTagId).forEach(tagIdSet::add);
    }

    // 新しい実を登録（itemId / workLogId は null）
    SproutKnowledge merged = new SproutKnowledge();
    merged.setUserId(userId);
    merged.setTitle(title);
    merged.setAiSummary(aiSummary);
    merged.setCreatedAt(LocalDateTime.now());
    knowledgeDao.insert(merged);

    // 合算タグを新しい実に紐付け
    if (!tagIdSet.isEmpty()) {
      Long newId = merged.getId();
      List<SproutKnowledgeTag> newTags = new ArrayList<>();
      for (Long tagId : tagIdSet) {
        SproutKnowledgeTag tag = new SproutKnowledgeTag();
        tag.setKnowledgeId(newId);
        tag.setTagId(tagId);
        tag.setUserId(userId);
        newTags.add(tag);
      }
      knowledgeTagDao.insertBatch(newTags);
    }

    // 元の実を削除（中間テーブル → 本体の順）
    knowledgeTagDao.deleteByKnowledgeIds(ids, userId);
    knowledgeDao.deleteByIds(ids, userId);

    return Collections.emptyList();
  }

  @Override
  @Transactional
  public void deleteAll(List<Long> ids) {
    Long userId = accessControlService.getLoginUserId();
    knowledgeTagDao.deleteByKnowledgeIds(ids, userId);
    knowledgeDao.deleteByIds(ids, userId);
  }
}
