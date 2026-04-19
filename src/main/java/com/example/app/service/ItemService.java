package com.example.app.service;

import com.example.app.domain.ItemEntity;
import com.example.app.exception.ItemNotFoundException;
import com.example.app.mapper.ItemMapper;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ItemService {
  private final ItemMapper itemMapper;

  public ItemService(ItemMapper itemMapper) {
    this.itemMapper = itemMapper;
  }

  public List<ItemEntity> findAll() {
    return itemMapper.findAll();
  }

  public ItemEntity findById(String id) {
    var entity = itemMapper.findById(id);
    if (entity == null) {
      throw new ItemNotFoundException(id);
    }
    return entity;
  }

  public ItemEntity create(String name, Integer quantity) {
    var now = OffsetDateTime.now();
    var entity = new ItemEntity(UUID.randomUUID().toString(), name, quantity, now, now);
    itemMapper.insert(entity);
    return entity;
  }

  public ItemEntity update(String id, String name, Integer quantity) {
    var existing = findById(id);
    var updated = new ItemEntity(
        existing.id(), name, quantity,
        existing.createdAt(), OffsetDateTime.now());
    itemMapper.update(updated);
    return updated;
  }

  public void delete(String id) {
    findById(id);
    itemMapper.deleteById(id);
  }
}
