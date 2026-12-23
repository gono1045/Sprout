package com.example.sprout.dao;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.sprout.model.SproutItem;

@Mapper
public interface SproutItemDao {

  List<SproutItem> selectAll();

  SproutItem selectById(@Param("id") Long id);
}
