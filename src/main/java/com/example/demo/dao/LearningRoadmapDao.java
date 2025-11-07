package com.example.demo.dao;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.example.demo.dto.LearningRoadmapDay;
import com.example.demo.dto.LearningRoadmapWeek;


@Mapper
public interface LearningRoadmapDao {

  // planid 기준으로 주차 리스트 조회
  public List<LearningRoadmapWeek> selectWeekByPlanId(Long planId); 

  // 주차별 일차 리스트 조회
  public List<LearningRoadmapDay> selectDayByWeekId(Long weekId);

  // 하나의 일차 조회
  public LearningRoadmapDay selectDayByDayId(Long dayId); // 이거 구현해야됨

  // week 계획 생성
  public void insertWeek(LearningRoadmapWeek week);

  // day 계획 생성
  public void insertDay(LearningRoadmapDay day);
}
