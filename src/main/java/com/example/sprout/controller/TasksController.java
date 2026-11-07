package com.example.sprout.controller;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.sprout.dao.StreakStatsDao;
import com.example.sprout.model.StreakStats;
import com.example.sprout.security.SproutUserDetails;

@Controller
public class TasksController {

    @Autowired
    private StreakStatsDao streakStatsDao;

    @GetMapping("/tasks")
    public String initTasks(Model model,
            @AuthenticationPrincipal SproutUserDetails sproutUserDetails) {

        Long userId = sproutUserDetails.getUserId();
        LocalDate today = LocalDate.now();

        StreakStats stats = new StreakStats();
        stats.setWeekTaskCount(      streakStatsDao.countWorkLogSince(userId,  today.minusDays(6)));
        stats.setWeekKnowledgeCount( streakStatsDao.countKnowledgeSince(userId, today.minusDays(6)));
        stats.setMonthTaskCount(     streakStatsDao.countWorkLogSince(userId,  today.withDayOfMonth(1)));
        stats.setMonthKnowledgeCount(streakStatsDao.countKnowledgeSince(userId, today.withDayOfMonth(1)));
        stats.setYearTaskCount(      streakStatsDao.countWorkLogSince(userId,  today.withDayOfYear(1)));
        stats.setYearKnowledgeCount( streakStatsDao.countKnowledgeSince(userId, today.withDayOfYear(1)));
        stats.setStreakDays(0); // G-9で実装

        model.addAttribute("loginId", sproutUserDetails.getLoginId());
        model.addAttribute("streakStats", stats);

        return "tasks";
    }
}
