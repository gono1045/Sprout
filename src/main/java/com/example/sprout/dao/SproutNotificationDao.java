package com.example.sprout.dao;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.sprout.model.SproutNotification;

@Mapper
public interface SproutNotificationDao {

  void insert(SproutNotification notification);

  List<SproutNotification> selectUnreadByUserId(@Param("userId") Long userId);

  void markAsRead(@Param("id") Long id, @Param("userId") Long userId);

  SproutNotification selectById(@Param("id") Long id, @Param("userId") Long userId);
}
