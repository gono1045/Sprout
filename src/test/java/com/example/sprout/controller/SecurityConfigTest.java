package com.example.sprout.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 未ログイン時の応答の結合テスト
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class SecurityConfigTest {

  @Autowired
  private MockMvc mockMvc;

  @Test
  @DisplayName("未ログインの画面の移動はログイン画面へ転送する")
  void pageNavigation_redirectsToLogin() throws Exception {
    mockMvc.perform(get("/").header("Accept", "text/html,application/xhtml+xml,*/*;q=0.8"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrlPattern("**/login"));
  }

  @Test
  @DisplayName("未ログインの保存通信は401を返す")
  void ajaxSave_returnsUnauthorized() throws Exception {
    mockMvc.perform(post("/work-log/save")
        .header("Accept", "*/*")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{}"))
        .andExpect(status().isUnauthorized());
    mockMvc.perform(post("/task/delete").header("Accept", "application/json, text/javascript, */*; q=0.01"))
        .andExpect(status().isUnauthorized());
    mockMvc.perform(delete("/garden/slot/1"))
        .andExpect(status().isUnauthorized());
  }
}
