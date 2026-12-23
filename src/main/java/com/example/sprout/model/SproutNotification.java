package com.example.sprout.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * スプリグ通知エンティティ（sprout_notification テーブル）
 */
@Entity
@Table(name = "sprout_notification")
public class SproutNotification {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "user_id", nullable = false)
  private Long userId;

  /** 通知種別: AI_SUMMARY_FAILED など */
  @Column(name = "type", nullable = false, length = 50)
  private String type;

  /** 追加データ（JSON形式: workLogId 等） */
  @Column(name = "payload", columnDefinition = "TEXT")
  private String payload;

  @Column(name = "is_read", nullable = false)
  private Boolean isRead = false;

  @Column(name = "created_at", nullable = false)
  private LocalDateTime createdAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }

  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }

  public String getType() { return type; }
  public void setType(String type) { this.type = type; }

  public String getPayload() { return payload; }
  public void setPayload(String payload) { this.payload = payload; }

  public Boolean getIsRead() { return isRead; }
  public void setIsRead(Boolean isRead) { this.isRead = isRead; }

  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
