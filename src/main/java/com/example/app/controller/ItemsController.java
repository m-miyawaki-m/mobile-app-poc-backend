package com.example.app.controller;

import com.example.app.domain.ItemEntity;
import com.example.app.generated.api.ItemsApi;
import com.example.app.generated.model.Item;
import com.example.app.generated.model.NewItem;
import com.example.app.generated.model.UpdateItem;
import com.example.app.service.ItemService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
public class ItemsController implements ItemsApi {

  private final ItemService itemService;

  public ItemsController(ItemService itemService) {
    this.itemService = itemService;
  }

  @Override
  public ResponseEntity<List<Item>> listItems() {
    var items = itemService.findAll().stream().map(this::toDto).toList();
    return ResponseEntity.ok(items);
  }

  @Override
  public ResponseEntity<Item> createItem(NewItem newItem) {
    var created = itemService.create(newItem.getName(), newItem.getQuantity());
    return ResponseEntity.status(HttpStatus.CREATED).body(toDto(created));
  }

  @Override
  public ResponseEntity<Item> getItem(UUID id) {
    var entity = itemService.findById(id.toString());
    return ResponseEntity.ok(toDto(entity));
  }

  @Override
  public ResponseEntity<Item> updateItem(UUID id, UpdateItem update) {
    var updated = itemService.update(id.toString(), update.getName(), update.getQuantity());
    return ResponseEntity.ok(toDto(updated));
  }

  @Override
  public ResponseEntity<Void> deleteItem(UUID id) {
    itemService.delete(id.toString());
    return ResponseEntity.noContent().build();
  }

  private Item toDto(ItemEntity e) {
    var dto = new Item();
    dto.setId(UUID.fromString(e.id()));
    dto.setName(e.name());
    dto.setQuantity(e.quantity());
    dto.setCreatedAt(e.createdAt());
    dto.setUpdatedAt(e.updatedAt());
    return dto;
  }
}
