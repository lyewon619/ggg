package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.dao.LearningPlanDao;
import com.example.demo.dao.LearningRoadmapDao;
import com.example.demo.dto.LearningPlanResponse;
import com.example.demo.dto.LearningRoadmapDay;
import com.example.demo.dto.LearningRoadmapWeek;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class LearningRoadmapService {

  private ChatClient chatClient;

  @Autowired
  private LearningRoadmapDao roadmapDao;

  @Autowired
  private LearningPlanDao learningPlanDao;

  @Autowired
  private ObjectMapper objectMapper;

  // 생성자
  public LearningRoadmapService(ChatClient.Builder chatClientBuilder) {
    this.chatClient = chatClientBuilder.build();
  }

  public void generateRoadmap(Long planId) {

    // plan 정보 조회
    LearningPlanResponse plan = learningPlanDao.selectPlanById(planId);

    String prompt = """
        당신은 학습 설계 전문가입니다.
        아래 학습 계획 정보를 바탕으로, 주차별 / 일차별 학습 로드맵을 JSON 형식으로 만들어주세요.
        각 주차는 무조건 7일차여야 합니다. 각 일차별로 계획을 작성하세요.
        절대로 코드블록(```), 백틱(``) 등을 포함하지 마세요.

        형식(JSON만 출력):
        [
          {
            "weekNumber": 1,
            "topic": "Spring Boot 기본기",
            "goal": "DI, IoC 개념 익히기",
            "days": [
              {"dayLabel": "1일차", "content": "프로젝트 세팅 및 Hello World"},
              {"dayLabel": "2일차", "content": "IoC/DI 개념 학습"}
            ]
          }
        ]

        학습 정보:
        - 직무: %s
        - 목적: %s
        - 주당 학습 가능 시간: %d시간
        """.formatted(plan.getJob(), plan.getPurposes(), plan.getWeeklyHours());


    // AI 호출
    String response = chatClient.prompt()
      .user(prompt)
      .call()
      .content();

    // week 안에 day가 있어서 JsonNode로 찾아야함
    try {
      JsonNode weekArray = objectMapper.readTree(response);

      for (JsonNode weekNode : weekArray) {
        LearningRoadmapWeek week = new LearningRoadmapWeek();
        week.setPlanId(planId);
        week.setWeekNumber(weekNode.get("weekNumber").asInt());
        week.setTopic(weekNode.get("topic").asText());
        week.setGoal(weekNode.get("goal").asText());

        roadmapDao.insertWeek(week);

        Long weekId = week.getWeekId();

        List<LearningRoadmapDay> dayList = new ArrayList<>();
        for (JsonNode dayNode : weekNode.get("days")) {
          LearningRoadmapDay day = new LearningRoadmapDay();
          day.setWeekId(weekId);
          day.setDayLabel(dayNode.get("dayLabel").asText());
          day.setContent(dayNode.get("content").asText());
          dayList.add(day);
        }

        for (LearningRoadmapDay day : dayList) {
          roadmapDao.insertDay(day);
        }
      }
    } catch (Exception e){
      throw new RuntimeException(e);
    }



  }
}
