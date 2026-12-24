package com.example.sprout.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.sprout.dao.SproutMainTreeDao;
import com.example.sprout.dao.SproutStreakDao;
import com.example.sprout.dao.SproutUserDao;
import com.example.sprout.form.SproutItemListForm;
import com.example.sprout.model.SproutItemListDetail;
import com.example.sprout.model.SproutMainTree;
import com.example.sprout.model.SproutNotification;
import com.example.sprout.model.SproutStreak;
import com.example.sprout.security.AccessControlService;
import com.example.sprout.security.SproutUserDetails;
import com.example.sprout.service.SproutItemListService;
import com.example.sprout.service.SproutNotificationService;
import com.example.sprout.enums.SproutStage;
import com.example.sprout.service.SproutTagGardenService;
import com.example.sprout.service.SproutTagListService;

@Controller
public class SproutItemListController {

  @Autowired
  private SproutItemListService sproutItemListService;

  @Autowired
  private SproutTagListService sproutTagListService;

  @Autowired
  private SproutNotificationService notificationService;

  @Autowired
  private AccessControlService accessControlService;

  @Autowired
  private SproutMainTreeDao mainTreeDao;

  @Autowired
  private SproutStreakDao streakDao;

  @Autowired
  private SproutUserDao userDao;

  @Autowired
  private SproutTagGardenService gardenService;

  /**
   * Top画面 初期表示
   * @return Top画面
   */
  @GetMapping("/")
  public String initTop(@ModelAttribute SproutItemListForm form, Model model,
      @AuthenticationPrincipal SproutUserDetails sproutUserDetails,
      @RequestParam(value = "tutorial", required = false) String tutorialParam,
      @RequestParam(value = "mainTreeLv", required = false) Integer mainTreeLvParam) {

    // タスク一覧取得
    model.addAttribute("items", sproutItemListService.init());
    model.addAttribute("loginId", sproutUserDetails.getLoginId());

    // 未読通知
    Long userId = accessControlService.getLoginUserId();
    List<SproutNotification> notifications = notificationService.getUnread(userId);
    model.addAttribute("notifications", notifications);

    // メインツリー情報をDBから取得（?mainTreeLv=N で任意のLvを確認可能）
    SproutMainTree mainTree = mainTreeDao.selectByUserId(userId);
    int dbLv       = mainTree != null ? mainTree.getLv()       : 1;
    int dbTotalExp = mainTree != null ? mainTree.getTotalExp() : 0;
    int mainTreeLv = (mainTreeLvParam != null && mainTreeLvParam >= 1 && mainTreeLvParam <= 100)
        ? mainTreeLvParam : dbLv;
    SproutStage stage         = SproutStage.fromLv(mainTreeLv);
    int stageIdx              = stage.getStageIndex() + 1;
    int stageMinExp           = stage.getMinExp();
    int stageNextMinExp       = stage.nextMinExp();
    int expInStage            = Math.max(0, dbTotalExp - stageMinExp);
    int expToNext             = stageNextMinExp >= 0 ? stageNextMinExp - stageMinExp : 1;
    int expPct                = stageNextMinExp >= 0
        ? Math.min(100, (int)(expInStage * 100L / expToNext)) : 100;

    model.addAttribute("mainTreeLv",          mainTreeLv);
    model.addAttribute("mainTreeStageName",   stage.getStageName());
    model.addAttribute("mainTreeStageImgSrc", "/img/main_tree_stage" + stageIdx + ".png");
    model.addAttribute("mainTreeExpPct",      expPct);
    model.addAttribute("mainTreeExp",         expInStage);
    model.addAttribute("mainTreeNextLvExp",   expToNext);
    SproutStreak streak  = streakDao.selectByUserId(userId);
    int currentStreak    = streak != null ? streak.getDisplayStreak(LocalDate.now()) : 0;
    model.addAttribute("currentStreak",       currentStreak);
    model.addAttribute("gardenSlots",         gardenService.findGardenSlots(userId));
    model.addAttribute("tagList",             sproutTagListService.selectAll());
    model.addAttribute("dailyEarned",         0);
    model.addAttribute("dailyCapped",         false);
    model.addAttribute("mebukiWater",         mainTree != null ? mainTree.getMebukiWater() : 0);

    boolean tutorialCompleted = "1".equals(tutorialParam) ? false
        : userDao.findByUserId(userId).map(u -> u.isTutorialCompleted()).orElse(false);
    model.addAttribute("tutorialCompleted", tutorialCompleted);

    return "sproutTop";
  }

  /**
   * モーダル画面 新規登録・更新 初期表示
   *
   * form SproutItemListForm
   * modalFlg modalFlg
   * model Model
   */
  @GetMapping("/modal/update")
  public String initItemUpdateModal(@ModelAttribute SproutItemListForm form,
      @RequestParam(required = false) Integer modalFlg, Model model) {

    // 新規登録
    if (Integer.valueOf(0).equals(modalFlg)) {
      form.setStatusName("未着手");
      form.setPriorityName("低");
      form.setUpdateAt(LocalDateTime.now());
      model.addAttribute("sproutItemListForm", form);
      return "itemUpdateModal";
    }

    // 更新
    if (form.getId() != null) {
      SproutItemListDetail item = sproutItemListService.selectByItemId(form.getId());
      form.setDetailListFrom(item);
    }

    model.addAttribute("sproutItemListForm", form);

    return "itemUpdateModal";
  }

  /**
   * 新規タスク登録
   *
   */
  @PostMapping("/task/new")
  @ResponseBody
  public ResponseEntity<SproutItemListForm> createNewTask(
      @Valid @ModelAttribute SproutItemListForm form, BindingResult bindingResult) {

    if (bindingResult.hasErrors()) {
      return ResponseEntity.badRequest().build();
    }

    form.setUpdateAt(LocalDateTime.now());
    SproutItemListDetail model = form.createModel();
    sproutItemListService.insert(model);

    form.setId(model.getId());
    return ResponseEntity.ok(form);
  }

  /**
   * タスク更新
   *
   */
  @PostMapping("/task/update")
  @ResponseBody
  public ResponseEntity<SproutItemListForm> updateTask(
      @Valid @ModelAttribute SproutItemListForm form, BindingResult bindingResult) {

    if (bindingResult.hasErrors()) {
      return ResponseEntity.badRequest().build();
    }

    form.setUpdateAt(LocalDateTime.now());
    sproutItemListService.update(form.createModel());

    return ResponseEntity.ok(form);
  }

  /**
   * タスク一覧 再取得（非同期用）
   */
  @GetMapping("/task/list")
  @ResponseBody
  public List<SproutItemListForm> getTaskList() {

    return sproutItemListService.init().stream()
        .map(item -> {
          SproutItemListForm form = new SproutItemListForm();
          form.setDetailListFrom(item);
          return form;
        })
        .toList();
  }

  /**
   * タスク削除
   */
  @PostMapping("/task/delete")
  @ResponseBody
  public void delete(@RequestParam("id") Long id) {
    sproutItemListService.delete(id);
  }

  /**
   * タスク複製
   */
  @PostMapping("/task/duplicate")
  @ResponseBody
  public SproutItemListForm duplicateTask(@RequestParam("id") Long id) {

    // 複製元のタスク取得
    SproutItemListDetail original = sproutItemListService.selectByItemId(id);
    if (original == null) {
      throw new IllegalArgumentException("指定されたタスクが存在しません: " + id);
    }

    // 複製モデル
    SproutItemListForm duplicatedForm = new SproutItemListForm();
    duplicatedForm.setDetailListFrom(original);
    duplicatedForm.setUpdateAt(LocalDateTime.now());
    sproutItemListService.insert(duplicatedForm.createModel());

    return duplicatedForm;
  }
}