package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.service.LearningRoadmapService;


@RestController
@RequestMapping("/roadmap")
public class LearningRoadmapController {

  @Autowired
  private LearningRoadmapService learningRoadmapService;
  
  @PostMapping("/generate")
  public String generateRoadmap(@RequestParam("planId") Long planId) {
    learningRoadmapService.generateRoadmap(planId);
    return "AI 학습 로드맵 생성 완료";
  }
  

}
