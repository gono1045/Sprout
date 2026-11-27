package com.example.sprout.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.sprout.dao.SproutMainTreeDao;
import com.example.sprout.dao.SproutUserDao;
import com.example.sprout.form.SproutItemListForm;
import com.example.sprout.model.GardenSlotViewModel;
import com.example.sprout.model.SproutItemListDetail;
import com.example.sprout.model.SproutMainTree;
import com.example.sprout.model.SproutNotification;
import com.example.sprout.security.AccessControlService;
import com.example.sprout.security.SproutUserDetails;
import com.example.sprout.service.SproutItemListService;
import com.example.sprout.service.SproutNotificationService;

@Controller
public class SproutItemListController {

  @Autowired
  private SproutItemListService sproutItemListService;

  @Autowired
  private SproutNotificationService notificationService;

  @Autowired
  private AccessControlService accessControlService;

  @Autowired
  private SproutMainTreeDao mainTreeDao;

  @Autowired
  private SproutUserDao userDao;

  /**
   * Top画面 初期表示
   * @return Top画面
   */
  @GetMapping("/")
  public String initTop(@ModelAttribute SproutItemListForm form, Model model,
      @AuthenticationPrincipal SproutUserDetails sproutUserDetails,
      @RequestParam(value = "tutorial", required = false) String tutorialParam) {

    // タスク一覧取得
    model.addAttribute("items", sproutItemListService.init());
    model.addAttribute("loginId", sproutUserDetails.getLoginId());

    // 未読通知
    Long userId = accessControlService.getLoginUserId();
    List<SproutNotification> notifications = notificationService.getUnread(userId);
    model.addAttribute("notifications", notifications);

    // ゲーミフィケーション表示データ（G-8でDB連携に置き換え）
    int mainTreeLv = 1;
    int stageNo = (mainTreeLv - 1) / 10 + 1;
    String prefix = (stageNo < 10) ? "0" : "";
    String ext    = (stageNo == 8)  ? ".JPG" : ".PNG";
    model.addAttribute("mainTreeLv",          mainTreeLv);
    model.addAttribute("mainTreeStageName",   "種");
    model.addAttribute("mainTreeStageImgSrc", "/img/stage" + prefix + stageNo + ext);
    model.addAttribute("mainTreeExpPct",      0);
    model.addAttribute("mainTreeExp",         0);
    model.addAttribute("mainTreeNextLvExp",   1_000);
    model.addAttribute("currentStreak",       0);
    model.addAttribute("gardenSlots",         buildEmptyGardenSlots());
    model.addAttribute("dailyEarned",         0);
    model.addAttribute("dailyCapped",         false);

    SproutMainTree mainTree = mainTreeDao.selectByUserId(userId);
    model.addAttribute("mebukiWater", mainTree != null ? mainTree.getMebukiWater() : 0);

    boolean tutorialCompleted = "1".equals(tutorialParam) ? false
        : userDao.findByUserId(userId).map(u -> u.isTutorialCompleted()).orElse(false);
    model.addAttribute("tutorialCompleted", tutorialCompleted);

    return "sproutTop";
  }

  /** 庭園5枠スタブ（G-8でDB連携に置き換え） */
  private List<GardenSlotViewModel> buildEmptyGardenSlots() {
    List<GardenSlotViewModel> slots = new ArrayList<>();
    for (int i = 1; i <= 5; i++) {
      GardenSlotViewModel slot = new GardenSlotViewModel();
      slot.setSlotNo(i);
      slots.add(slot);
    }
    return slots;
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
  public SproutItemListForm createNewTask(@ModelAttribute SproutItemListForm form) {

    form.setUpdateAt(LocalDateTime.now());
    SproutItemListDetail model = form.createModel();
    sproutItemListService.insert(model);

    form.setId(model.getId());
    return form;
  }

  /**
   * タスク更新
   *
   */
  @PostMapping("/task/update")
  @ResponseBody
  public SproutItemListForm updateTask(@ModelAttribute SproutItemListForm form) {

    form.setUpdateAt(LocalDateTime.now());
    sproutItemListService.update(form.createModel());

    return form;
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