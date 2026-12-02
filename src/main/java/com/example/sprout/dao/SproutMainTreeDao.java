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

  /** めぶきのみず残高を減算する。残高不足の場合は呼び出し側で事前確認すること。 */
  void decrementMebukiWater(@Param("userId") Long userId, @Param("amount") int amount);

  /** EXPブースト残り回数を更新する。 */
  void updateExpBoostRemaining(@Param("userId") Long userId, @Param("remaining") int remaining);
}
