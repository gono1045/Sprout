package com.example.sprout.service;

import java.util.List;

import com.example.sprout.model.SproutNotification;

public interface SproutNotificationService {

  /** 通知を作成する */
  void create(Long userId, String type, String payload);

  /** 未読通知一覧を取得する */
  List<SproutNotification> getUnread(Long userId);

  /** 通知を既読にする */
  void markAsRead(Long notificationId, Long userId);

  /** IDで通知を取得する */
  SproutNotification getById(Long notificationId, Long userId);
}
