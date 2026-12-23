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
 * メインツリーエンティティ（sprout_main_tree テーブル）
 * ユーザー1人につき1レコード。累積EXP・Lvを管理する。
 * JPA により DDL が自動生成される。
 */
@Entity
@Table(name = "sprout_main_tree",
    uniqueConstraints = @UniqueConstraint(columnNames = "user_id"))
public class SproutMainTree {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** ユーザーID（1対1） */
  @Column(name = "user_id", nullable = false)
  private Long userId;

  /** 累積EXP */
  @Column(name = "total_exp", nullable = false)
  private int totalExp = 0;

  /** 現在Lv（1〜100） */
  @Column(name = "lv", nullable = false)
  private int lv = 1;

  /** めぶきのみず残高 */
  @Column(name = "mebuki_water", nullable = false)
  private int mebukiWater = 0;

  /** とくせいひりょう残り回数（0=未使用） */
  @Column(name = "exp_boost_remaining", nullable = false)
  private int expBoostRemaining = 0;

  /** 作成日時 */
  @Column(name = "created_at", nullable = false)
  private LocalDateTime createdAt;

  /** 更新日時 */
  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }

  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }

  public int getTotalExp() { return totalExp; }
  public void setTotalExp(int totalExp) { this.totalExp = totalExp; }

  public int getLv() { return lv; }
  public void setLv(int lv) { this.lv = lv; }

  public int getMebukiWater() { return mebukiWater; }
  public void setMebukiWater(int mebukiWater) { this.mebukiWater = mebukiWater; }

  public int getExpBoostRemaining() { return expBoostRemaining; }
  public void setExpBoostRemaining(int expBoostRemaining) { this.expBoostRemaining = expBoostRemaining; }

  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

  public LocalDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
