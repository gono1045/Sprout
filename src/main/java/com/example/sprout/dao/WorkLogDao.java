package com.example.sprout.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.sprout.model.SproutWorkLog;

@Mapper
public interface WorkLogDao {

  /**
   * 工数ログを登録する
   * @param model 登録するログ情報
   */
  void insert(SproutWorkLog model);

  /**
   * AI要約失敗フラグを更新する
   */
  void updateAiSummaryFailed(@Param("id") Long id, @Param("userId") Long userId);

  /**
   * IDでワークログを取得する
   */
  SproutWorkLog selectById(@Param("id") Long id, @Param("userId") Long userId);

  /**
   * AI要約失敗フラグをクリアする（リトライ成功時）
   */
  void clearAiSummaryFailed(@Param("id") Long id, @Param("userId") Long userId);
}
