package com.example.sprout.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.sprout.form.CaptureMemoForm;
import com.example.sprout.model.AiSummaryResult;
import com.example.sprout.service.AiSummaryService;
import com.example.sprout.service.KnowledgeService;

/**
 * {@link KnowledgeController} の知識メモ保存の単体テスト
 */
@ExtendWith(MockitoExtension.class)
class KnowledgeControllerTest {

  @Mock
  private KnowledgeService knowledgeService;

  @Mock
  private AiSummaryService aiSummaryService;

  @InjectMocks
  private KnowledgeController sut;

  @Test
  @DisplayName("capture — AIのタイトルと、前後の空白を除いたメモ全文を保存する")
  void capture_savesAiTitleAndWholeMemo() {
    when(aiSummaryService.summarize("メモ全文")).thenReturn(new AiSummaryResult("題", "要約"));

    var response = sut.capture(form("  メモ全文  "));

    verify(knowledgeService).saveMemo("題", "メモ全文");
    assertThat(response.getBody()).containsEntry("titleGenerated", true);
  }

  @Test
  @DisplayName("capture — AIが失敗してもタイトルなしで保存する")
  void capture_aiFailure_savesWithoutTitle() {
    when(aiSummaryService.summarize("メモ")).thenReturn(new AiSummaryResult(null, "メモ", true));

    var response = sut.capture(form("メモ"));

    verify(knowledgeService).saveMemo(null, "メモ");
    assertThat(response.getBody()).containsEntry("titleGenerated", false);
  }

  @Test
  @DisplayName("capture — 空欄と200文字超は保存せず400を返す")
  void capture_invalidMemo_returnsBadRequest() {
    assertThat(sut.capture(form("   ")).getStatusCode().value()).isEqualTo(400);
    assertThat(sut.capture(form(null)).getStatusCode().value()).isEqualTo(400);
    assertThat(sut.capture(form("あ".repeat(201))).getStatusCode().value()).isEqualTo(400);
    verifyNoInteractions(aiSummaryService, knowledgeService);
  }

  private static CaptureMemoForm form(String memo) {
    CaptureMemoForm form = new CaptureMemoForm();
    form.setMemo(memo);
    return form;
  }
}
