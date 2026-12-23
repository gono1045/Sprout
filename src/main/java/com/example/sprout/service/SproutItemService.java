package com.example.sprout.service;

import java.util.List;

import com.example.sprout.model.SproutItem;
import com.example.sprout.model.SproutUserItem;

public interface SproutItemService {

  /** ショップ用: 全アイテムマスタを取得する。 */
  List<SproutItem> getAllItems();

  /** アイテム一覧用: ユーザーの所持アイテムを取得する。 */
  List<SproutUserItem> getUserItems(Long userId);

  /**
   * アイテムを購入する。
   * @return 購入後のめぶきのみず残高。残高不足の場合は -1 を返す。
   */
  int buyItem(Long userId, Long itemId);

  /**
   * アイテムを使用する。
   * @return 使用後のめぶきのみず残高（MEBUKI型は増加）。失敗時は -1。
   */
  int useItem(Long userId, Long itemId);
}
