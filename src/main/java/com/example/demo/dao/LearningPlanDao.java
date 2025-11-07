package com.example.demo.dao;

import org.apache.ibatis.annotations.Mapper;

import com.example.demo.dto.LearningPlan;
import com.example.demo.dto.LearningPlanResponse;


@Mapper
public interface LearningPlanDao {
  public void insert(LearningPlan learningPlan);

  // planid로 정보 조회
  public LearningPlanResponse selectPlanById(Long planId);
  
}
