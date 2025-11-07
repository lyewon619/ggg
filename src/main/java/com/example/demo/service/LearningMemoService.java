package com.example.demo.service;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.dao.LearningMemoDao;
import com.example.demo.dao.LearningRoadmapDao;
import com.example.demo.dto.LearningMemoRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class LearningMemoService {
  
  @Autowired
  private LearningMemoDao learningMemoDao;

  @Autowired
  private LearningRoadmapDao learningRoadmapDao;

  private ChatClient chatClient;

  // 생성자
  public LearningMemoService(ChatClient.Builder chatClientBuilder) {
    this.chatClient = chatClientBuilder.build();
  }

  public int addMemo(Long dayId, String content) {
    LearningMemoRequest memo = new LearningMemoRequest();
    memo.setDayId(dayId);
    memo.setMemoContent(content);
    return learningMemoDao.insert(memo);
  }

  public void verifyMemo(Long memoId) {
    Map<String, Object> data = learningMemoDao.selectMemoTopicByMemoId(memoId);
    log.info("data = {}", data);

    String weekTopic = (String) data.get("topic");
    String dayTopic = (String) data.get("content");
    String memoContent = (String) data.get("memo_content");

    String prompt = """
        당신은 학습 코치입니다.
        아래의 정보를 바탕으로, 사용자의 학습 메모가 제시된 학습 주제(대주제, 세부 주제)와 얼마나 밀접하게 연관되어 있는지 평가하고 피드백을 작성하세요.

        [분석 단계]
        주제와 메모를 비교하여 **메모가 주제의 핵심 개념이나 방향성과 얼마나 일치하는지** 평가합니다.
        사용자가 메모에서 **주제의 핵심 개념을 명확히 설명했는지, 예시나 근거를 포함했는지** 확인합니다.
        메모가 주제와 다르거나 피상적인 경우, 어떤 부분이 부족한지 구체적으로 지적합니다.
        점수는 **0~1 사이 실수형 숫자**로 표현하며, 1에 가까울수록 주제에 부합합니다.

        대주제(week_topic): %s
        세부 주제(day_topic): %s
        사용자 메모(memo_content): %s

        출력 형식 (JSON):
        {
          "score": <0~1 사이 숫자>,
          "feedback": "<피드백 문장>"
        }
        """.formatted(weekTopic, dayTopic, memoContent);

    String response = chatClient.prompt()
      .user(prompt)
      .call()
      .content();

    double score = 0.0;
    String feedback = "";
    
    try {
      ObjectMapper mapper = new ObjectMapper();
      JsonNode node = mapper.readTree(response);

      score = node.get("score").asDouble();
      feedback = node.get("feedback").asText();
    } catch (Exception e) {
      e.printStackTrace();
    } 

    boolean verified = score >= 0.5;

    learningMemoDao.updateFeedback(memoId, verified, feedback);
    log.info("memoId: {}", memoId);
    log.info("verified: {}", verified);
    log.info("feedback: {}", feedback);
  }

}
