package com.example.demo.SkillRecommend;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.SkillRecommend.dao.SkillRecommendDao;
import com.example.demo.SkillRecommend.dto.SkillRecommend;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class SkillRecommendService {

  private ChatClient chatClient;

  @Autowired
  private SkillRecommendDao skillRecommendDao;

  @Autowired
  private ObjectMapper objectMapper;

  // 생성자
  public SkillRecommendService(ChatClient.Builder chatClientBuilder) {
    this.chatClient = chatClientBuilder.build();
  }

  public SkillRecommend recommendSkill(SkillRecommend request) {

    String prompt = """
        당신은 취업 및 학습 코칭 전문가입니다.
        사용자의 직무, 학습 목적, 주당 학습 시간을 기반으로 학습에 필요한 핵심 기술을 추천하세요.

        입력 정보:
        - 직무: %s
        - 학습 목적: %s
        - 주당 학습 가능 시간: %d시간

        출력 형식(JSON):
        {
          "skills": ["기술1", "기술2", "기술3"],
          "explanation": "추천 이유 요약"
        }
        """.formatted(request.getJob(), request.getPurposes(), request.getWeeklyHours());

    SkillRecommend response = chatClient.prompt()
        .user(prompt)
        .call()
        .entity(SkillRecommend.class);

    try {
        // List<String> → JSON 문자열로 변환
        request.setPurposesJson(objectMapper.writeValueAsString(request.getPurposes()));
        request.setSkillsJson(objectMapper.writeValueAsString(request.getSkills()));
    } catch (Exception e) {
        e.printStackTrace();
    }

    skillRecommendDao.insert(response);

    return response;
  }
}
