package com.example.sprout.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * ユーザー所持アイテム（sprout_user_item テーブル）
 * ユーザー × アイテムで1レコード。quantity で所持数を管理。
 */
@Entity
@Table(name = "sprout_user_item",
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "item_id"}))
public class SproutUserItem {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "user_id", nullable = false)
  private Long userId;

  @Column(name = "item_id", nullable = false)
  private Long itemId;

  @Column(name = "quantity", nullable = false)
  private int quantity = 0;

  @Column(name = "acquired_at", nullable = false)
  private LocalDateTime acquiredAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }

  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }

  public Long getItemId() { return itemId; }
  public void setItemId(Long itemId) { this.itemId = itemId; }

  public int getQuantity() { return quantity; }
  public void setQuantity(int quantity) { this.quantity = quantity; }

  public LocalDateTime getAcquiredAt() { return acquiredAt; }
  public void setAcquiredAt(LocalDateTime acquiredAt) { this.acquiredAt = acquiredAt; }
}
