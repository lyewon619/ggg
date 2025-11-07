package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.LearningPlan;
import com.example.demo.dto.LearningPlanResponse;
import com.example.demo.service.LearningPlanService;



@RestController
@RequestMapping("/learning")
public class LearningPlanController {

  @Autowired
  private LearningPlanService learningPlanService;

  // AI가 추천해주는 스킬
  @PostMapping("/recommend")
  public LearningPlan recommendSkills(@RequestBody LearningPlan request) {
    LearningPlan response = learningPlanService.recommendSkills(request);
    return response;
  }

  // 사용자가 선택한 스킬 DB 저장
  @PostMapping("/save")
  public LearningPlan saveSkills(@RequestBody LearningPlan request) {
    return learningPlanService.saveSelectedSkills(request);
  }

  @GetMapping("/{planId}")
  public LearningPlanResponse getPlanById(@PathVariable("planId") Long planId) {
    return learningPlanService.getPlanById(planId);
  }
  
}
