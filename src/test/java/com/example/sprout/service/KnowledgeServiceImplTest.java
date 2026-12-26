package com.example.sprout.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.sprout.dao.SproutKnowledgeDao;
import com.example.sprout.dao.SproutKnowledgeTagDao;
import com.example.sprout.dao.SproutMainTreeDao;
import com.example.sprout.model.KnowledgeUpdateResult;
import com.example.sprout.model.SproutKnowledge;
import com.example.sprout.model.SproutKnowledgeTag;
import com.example.sprout.model.SproutTagList;
import com.example.sprout.model.TagExpResult;
import com.example.sprout.security.AccessControlService;

/**
 * {@link KnowledgeServiceImpl} の単体テスト（G-10a: EXP廃止・めぶきのみず付与ロジック対応版）
 */
@ExtendWith(MockitoExtension.class)
class KnowledgeServiceImplTest {

  @Mock
  private SproutKnowledgeDao knowledgeDao;

  @Mock
  private SproutKnowledgeTagDao knowledgeTagDao;

  @Mock
  private AccessControlService accessControlService;

  @Mock
  private SproutTagListService tagListService;

  @Mock
  private ExpCalculatorService expCalculatorService;

  @Mock
  private SproutMainTreeDao mainTreeDao;

  @InjectMocks
  private KnowledgeServiceImpl sut;

  private static final Long USER_ID     = 1L;
  private static final Long ITEM_ID     = 10L;
  private static final Long WORK_LOG_ID = 20L;
  private static final Long TAG_ID_1    = 100L;
  private static final Long TAG_ID_2    = 200L;

  // ===== saveFromWorkLog =====

  @Test
  @DisplayName("saveFromWorkLog — タグありの場合、knowledgeとタグが登録され空リストが返る")
  void saveFromWorkLog_withTags_insertsKnowledgeAndTags() {
    SproutTagList tag = buildTagList(TAG_ID_1);

    when(accessControlService.getLoginUserId()).thenReturn(USER_ID);
    when(tagListService.selectTagsByItemId(ITEM_ID)).thenReturn(List.of(tag));
    when(knowledgeDao.countTodayMebukiWaterGiven(USER_ID)).thenReturn(0);

    List<TagExpResult> results = sut.saveFromWorkLog(WORK_LOG_ID, ITEM_ID, "タイトル", "要約");

    assertThat(results).isEmpty();
    verify(knowledgeDao).insert(any(SproutKnowledge.class));
    verify(knowledgeTagDao).insertBatch(anyList());
  }

  @Test
  @DisplayName("saveFromWorkLog — タグなしの場合、knowledgeTagDao.insertBatch は呼ばれない")
  void saveFromWorkLog_noTags_doesNotCallInsertBatch() {
    when(accessControlService.getLoginUserId()).thenReturn(USER_ID);
    when(tagListService.selectTagsByItemId(ITEM_ID)).thenReturn(List.of());
    when(knowledgeDao.countTodayMebukiWaterGiven(USER_ID)).thenReturn(0);

    List<TagExpResult> results = sut.saveFromWorkLog(WORK_LOG_ID, ITEM_ID, null, "要約のみ");

    assertThat(results).isEmpty();
    verify(knowledgeTagDao, never()).insertBatch(anyList());
  }

  @Test
  @DisplayName("saveFromWorkLog — デイリー上限未満の場合、めぶきのみずが付与される")
  void saveFromWorkLog_dailyLimitNotReached_incrementsMebukiWater() {
    when(accessControlService.getLoginUserId()).thenReturn(USER_ID);
    when(tagListService.selectTagsByItemId(ITEM_ID)).thenReturn(List.of());
    when(knowledgeDao.countTodayMebukiWaterGiven(USER_ID)).thenReturn(2);

    sut.saveFromWorkLog(WORK_LOG_ID, ITEM_ID, "タイトル", "要約");

    verify(mainTreeDao).incrementMebukiWater(USER_ID, 1);
    verify(knowledgeDao).markMebukiWaterGiven(any(), eq(USER_ID));
  }

  @Test
  @DisplayName("saveFromWorkLog — デイリー上限に達した場合、めぶきのみずは付与されない")
  void saveFromWorkLog_dailyLimitReached_doesNotIncrementMebukiWater() {
    when(accessControlService.getLoginUserId()).thenReturn(USER_ID);
    when(tagListService.selectTagsByItemId(ITEM_ID)).thenReturn(List.of());
    when(knowledgeDao.countTodayMebukiWaterGiven(USER_ID)).thenReturn(3);

    sut.saveFromWorkLog(WORK_LOG_ID, ITEM_ID, "タイトル", "要約");

    verify(mainTreeDao, never()).incrementMebukiWater(any(), anyInt());
    verify(knowledgeDao, never()).markMebukiWaterGiven(any(), any());
  }

  // ===== update =====

  @Test
  @DisplayName("update — knowledgeDao.update が呼ばれ、空の KnowledgeUpdateResult が返る")
  void update_callsKnowledgeDaoUpdateAndReturnsEmptyResult() {
    Long knowledgeId = 5L;

    when(accessControlService.getLoginUserId()).thenReturn(USER_ID);

    KnowledgeUpdateResult result = sut.update(knowledgeId, "新タイトル", "新要約");

    assertThat(result.getExpResults()).isEmpty();
    assertThat(result.isExpLimited()).isFalse();
    verify(knowledgeDao).update(knowledgeId, "新タイトル", "新要約", USER_ID);
  }

  // ===== saveMemo =====

  @Test
  @DisplayName("saveMemo — タスクと作業記録に紐づけず、メモ全文を本文にして登録する")
  void saveMemo_insertsKnowledgeWithoutTask() {
    when(accessControlService.getLoginUserId()).thenReturn(USER_ID);
    when(tagListService.selectTagsByItemId(null)).thenReturn(List.of());

    sut.saveMemo("タイトル", "メモ全文");

    ArgumentCaptor<SproutKnowledge> captor = ArgumentCaptor.forClass(SproutKnowledge.class);
    verify(knowledgeDao).insert(captor.capture());
    assertThat(captor.getValue().getItemId()).isNull();
    assertThat(captor.getValue().getWorkLogId()).isNull();
    assertThat(captor.getValue().getTitle()).isEqualTo("タイトル");
    assertThat(captor.getValue().getAiSummary()).isEqualTo("メモ全文");
    verify(knowledgeTagDao, never()).insertBatch(anyList());
  }

  // ===== merge =====

  @Test
  @DisplayName("merge — 2件のIDを渡すと新しい実が登録され元の実が削除される")
  void merge_twoIds_insertsNewAndDeletesOld() {
    List<Long> ids = List.of(1L, 2L);
    SproutKnowledgeTag tag1 = buildKnowledgeTag(1L, TAG_ID_1);
    SproutKnowledgeTag tag2 = buildKnowledgeTag(2L, TAG_ID_2);

    when(accessControlService.getLoginUserId()).thenReturn(USER_ID);
    when(knowledgeTagDao.selectByKnowledgeId(1L, USER_ID)).thenReturn(List.of(tag1));
    when(knowledgeTagDao.selectByKnowledgeId(2L, USER_ID)).thenReturn(List.of(tag2));

    List<TagExpResult> results = sut.merge(ids, "マージ後タイトル", "マージ後要約");

    assertThat(results).isEmpty();
    verify(knowledgeDao).insert(any(SproutKnowledge.class));
    verify(knowledgeTagDao).insertBatch(anyList());
    verify(knowledgeTagDao).deleteByKnowledgeIds(ids, USER_ID);
    verify(knowledgeDao).deleteByIds(ids, USER_ID);
  }

  @Test
  @DisplayName("merge — タグが重複する場合、重複排除された一意のタグセットが insertBatch に渡される")
  void merge_duplicateTags_deduplicatesInInsert() {
    List<Long> ids = List.of(1L, 2L);
    SproutKnowledgeTag tag1 = buildKnowledgeTag(1L, TAG_ID_1);
    SproutKnowledgeTag tag2 = buildKnowledgeTag(2L, TAG_ID_1);

    when(accessControlService.getLoginUserId()).thenReturn(USER_ID);
    when(knowledgeTagDao.selectByKnowledgeId(1L, USER_ID)).thenReturn(List.of(tag1));
    when(knowledgeTagDao.selectByKnowledgeId(2L, USER_ID)).thenReturn(List.of(tag2));

    sut.merge(ids, "タイトル", "要約");

    ArgumentCaptor<List<SproutKnowledgeTag>> captor = ArgumentCaptor.forClass(List.class);
    verify(knowledgeTagDao).insertBatch(captor.capture());
    List<Long> insertedTagIds = captor.getValue().stream()
        .map(SproutKnowledgeTag::getTagId).toList();
    assertThat(insertedTagIds).containsExactly(TAG_ID_1);
  }

  @Test
  @DisplayName("merge — タグが0件の場合、insertBatch は呼ばれず空リストが返る")
  void merge_noTags_noInsertBatch() {
    List<Long> ids = List.of(1L, 2L);

    when(accessControlService.getLoginUserId()).thenReturn(USER_ID);
    when(knowledgeTagDao.selectByKnowledgeId(1L, USER_ID)).thenReturn(List.of());
    when(knowledgeTagDao.selectByKnowledgeId(2L, USER_ID)).thenReturn(List.of());

    List<TagExpResult> results = sut.merge(ids, "タイトル", "要約");

    assertThat(results).isEmpty();
    verify(knowledgeTagDao, never()).insertBatch(anyList());
    verify(knowledgeDao).deleteByIds(ids, USER_ID);
  }

  // ===== deleteAll =====

  @Test
  @DisplayName("deleteAll — 渡したIDリストで中間テーブルと本体が削除される")
  void deleteAll_givenIds_deletesBothTables() {
    List<Long> ids = List.of(1L, 2L, 3L);
    when(accessControlService.getLoginUserId()).thenReturn(USER_ID);

    sut.deleteAll(ids);

    verify(knowledgeTagDao).deleteByKnowledgeIds(ids, USER_ID);
    verify(knowledgeDao).deleteByIds(ids, USER_ID);
  }

  @Test
  @DisplayName("deleteAll — 中間テーブルが本体より先に削除される順序を確認する")
  void deleteAll_deleteOrderIsTagsThenKnowledge() {
    List<Long> ids = List.of(5L);
    when(accessControlService.getLoginUserId()).thenReturn(USER_ID);

    sut.deleteAll(ids);

    org.mockito.InOrder inOrder = org.mockito.Mockito.inOrder(knowledgeTagDao, knowledgeDao);
    inOrder.verify(knowledgeTagDao).deleteByKnowledgeIds(ids, USER_ID);
    inOrder.verify(knowledgeDao).deleteByIds(ids, USER_ID);
  }

  @Test
  @DisplayName("deleteAll — 空リストを渡しても例外が発生しない")
  void deleteAll_emptyList_doesNotThrow() {
    List<Long> ids = List.of();
    when(accessControlService.getLoginUserId()).thenReturn(USER_ID);

    sut.deleteAll(ids);

    verify(knowledgeTagDao).deleteByKnowledgeIds(ids, USER_ID);
    verify(knowledgeDao).deleteByIds(ids, USER_ID);
  }

  // ===== helpers =====

  private SproutTagList buildTagList(Long tagId) {
    SproutTagList tag = new SproutTagList();
    tag.setTagId(tagId);
    return tag;
  }

  private SproutKnowledgeTag buildKnowledgeTag(Long knowledgeId, Long tagId) {
    SproutKnowledgeTag tag = new SproutKnowledgeTag();
    tag.setKnowledgeId(knowledgeId);
    tag.setTagId(tagId);
    tag.setUserId(USER_ID);
    return tag;
  }
}
