package com.example.sprout.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.sprout.dao.SproutItemDao;
import com.example.sprout.dao.SproutMainTreeDao;
import com.example.sprout.dao.SproutUserItemDao;
import com.example.sprout.model.SproutItem;
import com.example.sprout.model.SproutMainTree;
import com.example.sprout.model.SproutUserItem;

@Service
public class SproutItemServiceImpl implements SproutItemService {

  private final SproutItemDao itemDao;
  private final SproutUserItemDao userItemDao;
  private final SproutMainTreeDao mainTreeDao;

  public SproutItemServiceImpl(SproutItemDao itemDao,
                                SproutUserItemDao userItemDao,
                                SproutMainTreeDao mainTreeDao) {
    this.itemDao = itemDao;
    this.userItemDao = userItemDao;
    this.mainTreeDao = mainTreeDao;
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
}
