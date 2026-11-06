package com.example.sprout.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.sprout.model.GardenSlotViewModel;
import com.example.sprout.model.SproutTagList;
import com.example.sprout.security.SproutUserDetails;
import com.example.sprout.service.SproutTagListService;

@Controller
public class TagManagementController {

    @Autowired
    private SproutTagListService sproutTagListService;

    /**
     * タグ管理画面 初期表示
     */
    @GetMapping("/garden")
    public String initGarden(Model model,
            @AuthenticationPrincipal SproutUserDetails sproutUserDetails) {

        List<SproutTagList> tagList = sproutTagListService.selectAll();

        model.addAttribute("loginId", sproutUserDetails.getLoginId());
        model.addAttribute("tagList", tagList);
        model.addAttribute("gardenSlots", buildStubGardenSlots());

        return "garden";
    }

    /** 庭園5枠スタブ（G-8でDB連携に置き換え） */
    private List<GardenSlotViewModel> buildStubGardenSlots() {
        List<GardenSlotViewModel> slots = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            GardenSlotViewModel slot = new GardenSlotViewModel();
            slot.setSlotNo(i);
            slots.add(slot);
        }
        return slots;
    }
}
