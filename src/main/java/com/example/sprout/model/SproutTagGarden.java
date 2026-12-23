package com.example.sprout.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * 庭園5枠管理エンティティ（sprout_tag_garden テーブル）
 * ユーザー×スロット番号で1レコード（最大5枠）。
 * どのタグをどのスロットに表示するかを管理する。
 * JPA により DDL が自動生成される。
 */
@Entity
@Table(name = "sprout_tag_garden",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "slot_no"}),
        @UniqueConstraint(columnNames = {"user_id", "tag_id"})
    })
public class SproutTagGarden {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** ユーザーID */
  @Column(name = "user_id", nullable = false)
  private Long userId;

  /** スロット番号（1〜5） */
  @Column(name = "slot_no", nullable = false)
  private int slotNo;

  /** 表示するタグID（sprout_tag.tag_id を参照） */
  @Column(name = "tag_id", nullable = false)
  private Long tagId;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }

  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }

  public int getSlotNo() { return slotNo; }
  public void setSlotNo(int slotNo) { this.slotNo = slotNo; }

  public Long getTagId() { return tagId; }
  public void setTagId(Long tagId) { this.tagId = tagId; }
}
