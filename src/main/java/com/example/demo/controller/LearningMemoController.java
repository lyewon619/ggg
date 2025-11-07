package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.service.LearningMemoService;
import org.springframework.web.bind.annotation.PutMapping;



@RestController
@RequestMapping("/memo")
public class LearningMemoController {

  @Autowired
  private LearningMemoService learningMemoService;

  @PostMapping("/create/{dayId}")
  public String insertMemo(@PathVariable("dayId") Long dayId, @RequestBody String content) {
    learningMemoService.addMemo(dayId, content);
    return "메모 생성 완료";
  }

  @PutMapping("/verify/{memoId}")
  public String verifymemo(@PathVariable("memoId") Long memoId) {
    learningMemoService.verifyMemo(memoId);
    return "메모 검증 완료";
  }
  
}
