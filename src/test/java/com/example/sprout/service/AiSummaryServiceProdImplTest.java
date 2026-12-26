package com.example.sprout.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClient;

import com.example.sprout.model.AiSummaryResult;

class AiSummaryServiceProdImplTest {

  @Test
  @DisplayName("summarize — API呼び出しに失敗した場合、fallback=true とメモ先頭50文字を返す")
  void summarize_apiFailure_returnsFallback() {
    AiSummaryServiceProdImpl service = new AiSummaryServiceProdImpl("dummy", "dummy-model");
    // 外部へ接続しないよう、接続できないローカルのポートに差し替える
    ReflectionTestUtils.setField(service, "restClient",
        RestClient.builder().baseUrl("http://localhost:1").build());
    String memo = "あ".repeat(60);

    AiSummaryResult result = service.summarize(memo);

    assertTrue(result.isFallback());
    assertEquals("あ".repeat(50), result.getSummary());
  }
}
