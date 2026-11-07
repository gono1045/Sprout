package com.example.sprout.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.example.sprout.dao.SproutItemListDao;
import com.example.sprout.dao.SproutKnowledgeDao;
import com.example.sprout.enums.SproutStage;
import com.example.sprout.model.KnowledgeListItem;

import com.example.sprout.model.SproutItemListDetail;
import com.example.sprout.model.SproutTagList;
import com.example.sprout.security.SproutUserDetails;
import com.example.sprout.service.SproutTagListService;

@Controller
public class TagDetailController {

    @Autowired
    private SproutTagListService tagListService;

    @Autowired
    private SproutItemListDao itemListDao;

    @Autowired
    private SproutKnowledgeDao knowledgeDao;

    @GetMapping("/tags/{tagId}/detail")
    public String tagDetail(@PathVariable Long tagId,
                            Model model,
                            @AuthenticationPrincipal SproutUserDetails userDetails) {

        Long userId = userDetails.getUserId();

        SproutTagList tag = tagListService.selectByTagId(tagId);
        if (tag == null) {
            return "redirect:/garden";
        }

        SproutStage stage      = SproutStage.fromLv(tag.getLv());
        int expForCurrentStage = stage.getMinExp();
        int nextMinExp         = stage.nextMinExp();
        int expInStage         = tag.getExp() - expForCurrentStage;
        int expNeeded          = (nextMinExp >= 0) ? nextMinExp - expForCurrentStage : 0;
        int progressPct        = (expNeeded > 0) ? Math.min(100, expInStage * 100 / expNeeded) : 100;

        List<SproutItemListDetail> items    = itemListDao.selectByTagId(tagId, userId);
        List<KnowledgeListItem>    knowledgeList = knowledgeDao.selectListByTagId(tagId, userId);

        model.addAttribute("loginId",      userDetails.getLoginId());
        model.addAttribute("tag",          tag);
        model.addAttribute("stage",        stage);
        model.addAttribute("progressPct",  progressPct);
        model.addAttribute("expInStage",   expInStage);
        model.addAttribute("expNeeded",    expNeeded);
        model.addAttribute("items",        items);
        model.addAttribute("knowledgeList", knowledgeList);

        return "tag-detail";
    }
}
