package com.example.sprout.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * アイテムマスタ（sprout_shop_item テーブル）
 */
@Entity
@Table(name = "sprout_shop_item")
public class SproutItem {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "name", nullable = false, length = 50)
  private String name;

  @Column(name = "description", length = 200)
  private String description;

  /** EXP / MEBUKI */
  @Column(name = "item_type", nullable = false, length = 20)
  private String itemType;

  @Column(name = "cost_mebuki", nullable = false)
  private int costMebuki;

  /** 効果量（EXP型: 150=×1.5倍, STREAK型: 1=1回吸収, MEBUKI型: 付与量） */
  @Column(name = "effect_value", nullable = false)
  private int effectValue = 0;

  @Column(name = "created_at", nullable = false)
  private LocalDateTime createdAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }

  public String getName() { return name; }
  public void setName(String name) { this.name = name; }

  public String getDescription() { return description; }
  public void setDescription(String description) { this.description = description; }

  public String getItemType() { return itemType; }
  public void setItemType(String itemType) { this.itemType = itemType; }

  public int getCostMebuki() { return costMebuki; }
  public void setCostMebuki(int costMebuki) { this.costMebuki = costMebuki; }

  public int getEffectValue() { return effectValue; }
  public void setEffectValue(int effectValue) { this.effectValue = effectValue; }

  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
