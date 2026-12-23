package com.example.sprout.controller;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.sprout.model.GardenSlotViewModel;
import com.example.sprout.model.SproutTagList;
import com.example.sprout.security.AccessControlService;
import com.example.sprout.security.SproutUserDetails;
import com.example.sprout.service.SproutTagGardenService;
import com.example.sprout.service.SproutTagListService;

@Controller
@RequestMapping("/garden")
public class TagManagementController {

    @Autowired
    private SproutTagListService sproutTagListService;

    @Autowired
    private SproutTagGardenService gardenService;

    @Autowired
    private AccessControlService accessControlService;

    @GetMapping
    public String initGarden(Model model,
            @AuthenticationPrincipal SproutUserDetails sproutUserDetails) {

        Long userId = accessControlService.getLoginUserId();
        List<SproutTagList> tagList = sproutTagListService.selectAll();
        List<GardenSlotViewModel> gardenSlots = gardenService.findGardenSlots(userId);

        model.addAttribute("loginId", sproutUserDetails.getLoginId());
        model.addAttribute("tagList", tagList);
        model.addAttribute("gardenSlots", gardenSlots);

        return "garden";
    }

    @PostMapping("/slot/{slotNo}/assign")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> assignSlot(
            @PathVariable int slotNo,
            @RequestBody Map<String, Long> body) {

        if (slotNo < 1 || slotNo > 5) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", (Object) "invalid slotNo"));
        }
        Long tagId = body.get("tagId");
        if (tagId == null) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", (Object) "tagId required"));
        }

        Long userId = accessControlService.getLoginUserId();
        gardenService.assignTag(userId, slotNo, tagId);
        return ResponseEntity.ok(Collections.singletonMap("ok", (Object) true));
    }

    @DeleteMapping("/slot/{slotNo}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> removeSlot(@PathVariable int slotNo) {
        if (slotNo < 1 || slotNo > 5) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", (Object) "invalid slotNo"));
        }
        Long userId = accessControlService.getLoginUserId();
        gardenService.removeTag(userId, slotNo);
        return ResponseEntity.ok(Collections.singletonMap("ok", (Object) true));
    }
}
