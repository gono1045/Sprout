package com.example.sprout.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.sprout.dao.SproutMainTreeDao;
import com.example.sprout.model.SproutItem;
import com.example.sprout.model.SproutMainTree;
import com.example.sprout.model.SproutUserItem;
import com.example.sprout.security.SproutUserDetails;
import com.example.sprout.service.SproutItemService;

@Controller
public class ShopController {

  private final SproutItemService itemService;
  private final SproutMainTreeDao mainTreeDao;

  public ShopController(SproutItemService itemService, SproutMainTreeDao mainTreeDao) {
    this.itemService = itemService;
    this.mainTreeDao = mainTreeDao;
  }

  @GetMapping("/items")
  public String items(@AuthenticationPrincipal SproutUserDetails userDetails, Model model) {
    Long userId = userDetails.getUserId();

    List<SproutItem> allItems = itemService.getAllItems();
    List<SproutUserItem> userItems = itemService.getUserItems(userId);
    SproutMainTree tree = mainTreeDao.selectByUserId(userId);
    int mebukiWater = (tree != null) ? tree.getMebukiWater() : 0;

    // 所持数マップ: itemId -> quantity
    Map<Long, Integer> quantityMap = new HashMap<>();
    for (SproutUserItem ui : userItems) {
      quantityMap.put(ui.getItemId(), ui.getQuantity());
    }

    model.addAttribute("allItems", allItems);
    model.addAttribute("quantityMap", quantityMap);
    model.addAttribute("mebukiWater", mebukiWater);
    return "items/index";
  }

  @PostMapping("/shop/buy")
  @ResponseBody
  public Map<String, Object> buy(
      @AuthenticationPrincipal SproutUserDetails userDetails,
      @RequestParam("itemId") Long itemId) {

    Long userId = userDetails.getUserId();
    int newBalance = itemService.buyItem(userId, itemId);

    Map<String, Object> result = new HashMap<>();
    if (newBalance < 0) {
      result.put("success", false);
      result.put("message", "めぶきのみずが足りません");
    } else {
      result.put("success", true);
      result.put("mebukiWater", newBalance);
    }
    return result;
  }

  @PostMapping("/shop/use")
  @ResponseBody
  public Map<String, Object> use(
      @AuthenticationPrincipal SproutUserDetails userDetails,
      @RequestParam("itemId") Long itemId) {

    Long userId = userDetails.getUserId();
    int newBalance = itemService.useItem(userId, itemId);

    Map<String, Object> result = new HashMap<>();
    if (newBalance < 0) {
      result.put("success", false);
      result.put("message", "アイテムがありません");
    } else {
      result.put("success", true);
      result.put("mebukiWater", newBalance);
    }
    return result;
  }
}
