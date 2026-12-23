package com.example.sprout.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.sprout.dao.SproutMainTreeDao;
import com.example.sprout.dao.SproutUserDao;
import com.example.sprout.security.SproutUserDetails;

@RestController
public class TutorialController {

  private static final int TUTORIAL_REWARD_MEBUKI = 300;

  private final SproutUserDao userDao;
  private final SproutMainTreeDao mainTreeDao;

  public TutorialController(SproutUserDao userDao, SproutMainTreeDao mainTreeDao) {
    this.userDao = userDao;
    this.mainTreeDao = mainTreeDao;
  }

  @PostMapping("/tutorial/complete")
  @ResponseBody
  public Map<String, Object> complete(@AuthenticationPrincipal SproutUserDetails userDetails) {
    Map<String, Object> result = new HashMap<>();
    Long userId = userDetails.getUserId();

    userDao.updateTutorialCompleted(userId);
    mainTreeDao.incrementMebukiWater(userId, TUTORIAL_REWARD_MEBUKI);

    result.put("success", true);
    result.put("rewardMebuki", TUTORIAL_REWARD_MEBUKI);
    return result;
  }
}
