package com.example.sprout.dao;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.sprout.model.SproutUserItem;

@Mapper
public interface SproutUserItemDao {

  List<SproutUserItem> selectByUserId(@Param("userId") Long userId);

  SproutUserItem selectByUserIdAndItemId(@Param("userId") Long userId, @Param("itemId") Long itemId);

  void insert(SproutUserItem userItem);

  void incrementQuantity(@Param("userId") Long userId, @Param("itemId") Long itemId);

  void decrementQuantity(@Param("userId") Long userId, @Param("itemId") Long itemId);
}
