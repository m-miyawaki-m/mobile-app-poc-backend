package com.example.app.mapper;

import com.example.app.domain.ItemEntity;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ItemMapper {
  List<ItemEntity> findAll();
  ItemEntity findById(String id);
  int insert(ItemEntity entity);
  int update(ItemEntity entity);
  int deleteById(String id);
}
