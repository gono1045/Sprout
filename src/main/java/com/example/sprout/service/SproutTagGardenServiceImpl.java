package com.example.sprout.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.sprout.dao.SproutTagGardenDao;
import com.example.sprout.dao.SproutTagListDao;
import com.example.sprout.enums.SproutStage;
import com.example.sprout.model.GardenSlotViewModel;
import com.example.sprout.model.SproutTagGarden;
import com.example.sprout.model.SproutTagList;

@Service
public class SproutTagGardenServiceImpl implements SproutTagGardenService {

  private static final int SLOT_COUNT = 5;

  @Autowired
  private SproutTagGardenDao gardenDao;

  @Autowired
  private SproutTagListDao tagListDao;

  @Override
  public List<GardenSlotViewModel> findGardenSlots(Long userId) {
    List<SproutTagGarden> gardenRows = gardenDao.selectByUserId(userId);
    Map<Integer, Long> slotTagMap = gardenRows.stream()
        .collect(Collectors.toMap(SproutTagGarden::getSlotNo, SproutTagGarden::getTagId));

    List<GardenSlotViewModel> slots = new ArrayList<>();
    for (int i = 1; i <= SLOT_COUNT; i++) {
      GardenSlotViewModel vm = new GardenSlotViewModel();
      vm.setSlotNo(i);

      Long tagId = slotTagMap.get(i);
      if (tagId != null) {
        SproutTagList tag = tagListDao.selectByTagId(tagId, userId);
        if (tag != null) {
          vm.setTagId(tagId);
          vm.setTagName(tag.getTagName());
          vm.setLv(tag.getLv());
          vm.setStageName(SproutStage.fromLv(tag.getLv()).getStageName());
          vm.setPlantImgPath("/img/plant_lv" + tag.getLv() + ".png");

          SproutStage stage = SproutStage.fromLv(tag.getLv());
          int prevMin = stage.getMinExp();
          int nextMin = stage.nextMinExp();
          int expPct = (nextMin > 0 && nextMin > prevMin)
              ? Math.min(100, (tag.getExp() - prevMin) * 100 / (nextMin - prevMin))
              : 100;
          vm.setExpPct(expPct);
        }
      }
      slots.add(vm);
    }
    return slots;
  }

  @Override
  @Transactional
  public void assignTag(Long userId, int slotNo, Long tagId) {
    gardenDao.deleteByTagId(userId, tagId);
    SproutTagGarden row = new SproutTagGarden();
    row.setUserId(userId);
    row.setSlotNo(slotNo);
    row.setTagId(tagId);
    gardenDao.upsert(row);
  }

  @Override
  @Transactional
  public void removeTag(Long userId, int slotNo) {
    gardenDao.deleteBySlotNo(userId, slotNo);
  }
}
