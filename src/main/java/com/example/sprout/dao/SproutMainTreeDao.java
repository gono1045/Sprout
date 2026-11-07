package com.example.sprout.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.sprout.model.SproutMainTree;

@Mapper
public interface SproutMainTreeDao {

  /** ユーザーのメインツリーを取得。存在しない場合は null。 */
  SproutMainTree selectByUserId(@Param("userId") Long userId);

  /** 初回記録時にレコードを作成する。 */
  void insert(SproutMainTree model);

  /** EXP・Lv を更新する。 */
  void updateExp(@Param("userId") Long userId,
                 @Param("totalExp") int totalExp,
                 @Param("lv") int lv);

  /** めぶきのみず残高を加算する。 */
  void incrementMebukiWater(@Param("userId") Long userId, @Param("amount") int amount);
}
