package com.example.sprout.service;

import java.util.List;

import com.example.sprout.model.GardenSlotViewModel;

public interface SproutTagGardenService {

  List<GardenSlotViewModel> findGardenSlots(Long userId);

  void assignTag(Long userId, int slotNo, Long tagId);

  void removeTag(Long userId, int slotNo);
}
