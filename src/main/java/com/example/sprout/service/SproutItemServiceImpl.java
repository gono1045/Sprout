package com.example.sprout.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.sprout.dao.SproutItemDao;
import com.example.sprout.dao.SproutMainTreeDao;
import com.example.sprout.dao.SproutStreakDao;
import com.example.sprout.dao.SproutUserItemDao;
import com.example.sprout.model.SproutItem;
import com.example.sprout.model.SproutMainTree;
import com.example.sprout.model.SproutStreak;
import com.example.sprout.model.SproutUserItem;

@Service
public class SproutItemServiceImpl implements SproutItemService {

  private final SproutItemDao itemDao;
  private final SproutUserItemDao userItemDao;
  private final SproutMainTreeDao mainTreeDao;
  private final SproutStreakDao streakDao;

  public SproutItemServiceImpl(SproutItemDao itemDao,
                                SproutUserItemDao userItemDao,
                                SproutMainTreeDao mainTreeDao,
                                SproutStreakDao streakDao) {
    this.itemDao = itemDao;
    this.userItemDao = userItemDao;
    this.mainTreeDao = mainTreeDao;
    this.streakDao = streakDao;
  }

  @Override
  public List<SproutItem> getAllItems() {
    return itemDao.selectAll();
  }

  @Override
  public List<SproutUserItem> getUserItems(Long userId) {
    return userItemDao.selectByUserId(userId);
  }

  @Override
  @Transactional
  public int buyItem(Long userId, Long itemId) {
    SproutItem item = itemDao.selectAll().stream()
        .filter(i -> i.getId().equals(itemId))
        .findFirst()
        .orElse(null);
    if (item == null) return -1;

    SproutMainTree tree = mainTreeDao.selectByUserId(userId);
    if (tree == null || tree.getMebukiWater() < item.getCostMebuki()) return -1;

    mainTreeDao.decrementMebukiWater(userId, item.getCostMebuki());

    SproutUserItem existing = userItemDao.selectByUserIdAndItemId(userId, itemId);
    if (existing == null) {
      SproutUserItem newItem = new SproutUserItem();
      newItem.setUserId(userId);
      newItem.setItemId(itemId);
      newItem.setQuantity(1);
      newItem.setAcquiredAt(LocalDateTime.now());
      userItemDao.insert(newItem);
    } else {
      userItemDao.incrementQuantity(userId, itemId);
    }

    return tree.getMebukiWater() - item.getCostMebuki();
  }

  @Override
  @Transactional
  public int useItem(Long userId, Long itemId) {
    SproutItem item = itemDao.selectById(itemId);
    if (item == null) return -1;

    SproutUserItem userItem = userItemDao.selectByUserIdAndItemId(userId, itemId);
    if (userItem == null || userItem.getQuantity() <= 0) return -1;

    SproutMainTree tree = mainTreeDao.selectByUserId(userId);
    if (tree == null) return -1;

    userItemDao.decrementQuantity(userId, itemId);

    switch (item.getItemType()) {
      case "EXP":
        // とくせいひりょう: EXPブースト残り回数をセット
        mainTreeDao.updateExpBoostRemaining(userId, 1);
        return tree.getMebukiWater();

      case "STREAK":
        // あまごいてるてる: シールド有効期限を翌日に設定
        SproutStreak streak = streakDao.selectByUserId(userId);
        if (streak != null) {
          streakDao.updateShieldExpires(userId, LocalDate.now().plusDays(1));
        }
        return tree.getMebukiWater();

      case "MEBUKI":
        // めぶきのひかり: めぶきのみず付与
        mainTreeDao.incrementMebukiWater(userId, item.getEffectValue());
        return tree.getMebukiWater() + item.getEffectValue();

      default:
        return -1;
    }
  }
}
