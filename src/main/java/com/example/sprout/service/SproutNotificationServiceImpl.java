package com.example.sprout.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.sprout.dao.SproutNotificationDao;
import com.example.sprout.model.SproutNotification;

@Service
public class SproutNotificationServiceImpl implements SproutNotificationService {

  @Autowired
  private SproutNotificationDao notificationDao;

  @Override
  @Transactional
  public void create(Long userId, String type, String payload) {
    SproutNotification n = new SproutNotification();
    n.setUserId(userId);
    n.setType(type);
    n.setPayload(payload);
    n.setIsRead(false);
    n.setCreatedAt(LocalDateTime.now());
    notificationDao.insert(n);
  }

  @Override
  public List<SproutNotification> getUnread(Long userId) {
    return notificationDao.selectUnreadByUserId(userId);
  }

  @Override
  @Transactional
  public void markAsRead(Long notificationId, Long userId) {
    notificationDao.markAsRead(notificationId, userId);
  }

  @Override
  public SproutNotification getById(Long notificationId, Long userId) {
    return notificationDao.selectById(notificationId, userId);
  }
}
