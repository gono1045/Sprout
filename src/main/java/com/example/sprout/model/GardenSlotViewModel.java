package com.example.sprout.model;

/**
 * ホーム画面の庭園スロット表示用ViewModel（5枠固定）。
 * tagId == null の場合は未設定スロット。
 * G-8のEXPロジック実装後、SproutTagGarden + SproutTagListから組み立てる。
 */
public class GardenSlotViewModel {

    /** スロット番号（1〜5） */
    private int slotNo;

    /** 表示タグID（null = 未設定スロット） */
    private Long tagId;

    /** タグ名 */
    private String tagName;

    /** タグ植物Lv（1〜100） */
    private int lv = 1;

    /** ステージ名（種/芽/苗...） */
    private String stageName = "種";

    /** ステージ内EXP進捗（0〜100） */
    private int expPct = 0;

    /** 植物画像パス */
    private String plantImgPath = "/img/plant_default.png";

    public int getSlotNo() { return slotNo; }
    public void setSlotNo(int slotNo) { this.slotNo = slotNo; }

    public Long getTagId() { return tagId; }
    public void setTagId(Long tagId) { this.tagId = tagId; }

    public String getTagName() { return tagName; }
    public void setTagName(String tagName) { this.tagName = tagName; }

    public int getLv() { return lv; }
    public void setLv(int lv) { this.lv = lv; }

    public String getStageName() { return stageName; }
    public void setStageName(String stageName) { this.stageName = stageName; }

    public int getExpPct() { return expPct; }
    public void setExpPct(int expPct) { this.expPct = expPct; }

    public String getPlantImgPath() { return plantImgPath; }
    public void setPlantImgPath(String plantImgPath) { this.plantImgPath = plantImgPath; }
}
