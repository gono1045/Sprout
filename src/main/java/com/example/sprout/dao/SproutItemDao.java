package com.example.sprout.dao;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.example.sprout.model.SproutItem;

@Mapper
public interface SproutItemDao {

  List<SproutItem> selectAll();
}
