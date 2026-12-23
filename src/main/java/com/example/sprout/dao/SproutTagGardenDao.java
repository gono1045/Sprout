package com.example.sprout.dao;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.sprout.model.SproutTagGarden;

@Mapper
public interface SproutTagGardenDao {

  List<SproutTagGarden> selectByUserId(@Param("userId") Long userId);

  SproutTagGarden selectByUserIdAndSlotNo(@Param("userId") Long userId, @Param("slotNo") int slotNo);

  void upsert(SproutTagGarden model);

  void deleteBySlotNo(@Param("userId") Long userId, @Param("slotNo") int slotNo);

  void deleteByTagId(@Param("userId") Long userId, @Param("tagId") Long tagId);
}
