package com.example.demo.service;

import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.dao.LearningPlanDao;
import com.example.demo.dto.LearningPlan;
import com.example.demo.dto.LearningPlanResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class LearningPlanService {

  private ChatClient chatClient;

  @Autowired
  private LearningPlanDao learningPlanDao;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private VectorStore vectorStore;

  // 생성자
  public LearningPlanService(ChatClient.Builder chatClientBuilder) {
    this.chatClient = chatClientBuilder.build();
  }

  // AI에게 스킬 추천 요청 (DB에는 저장 x)
  public LearningPlan recommendSkills(LearningPlan request) {

    String prompt = """
                당신은 취업 및 학습 코칭 전문가입니다.
        사용자의 직무, 학습 목적, 주당 학습 가능 시간을 기반으로,
        해당 직무 관련 자격증과 핵심 기술을 추천하세요.

        "역량"은 다음 두 가지 유형 중 하나입니다:
        1. **기술(Skill)** — 해당 직무 수행에 필요한 핵심 기술, 언어, 프레임워크, 툴 등
        2. **자격증(Certification)** — 기사, 기술사, 기능사, 공인/민간자격증 등
           단, 직무 이름이 포함된 자격증만이 아니라,
           **해당 직무와 관련된 산업군·기술군 전반의 자격증**을 포함해야 합니다.
           예를 들어 "물리치료사"라면 다음도 포함됩니다:
           - 스포츠재활사, 건강운동관리사, 요양보호사, 운동처방사, 심폐운동사 등
           예를 들어 "백엔드 개발자"라면 다음도 포함됩니다:
           - 정보처리기사, SQLD, 리눅스마스터, AWS 자격증, 오라클 자격증 등

        ---

        **추천 규칙**:
        - 사용자의 학습 목적이 `"자격증 준비"`일 경우
          → 자격증을 최우선으로 나열하고, 관련 핵심 기술은 보조적으로 포함합니다.
        - 사용자의 학습 목적이 `"취업 준비"` 또는 `"스킬 향상"`이라면
          → 실제 실무에서 요구되는 기술과 관련 자격증을 균형 있게 추천합니다.

        ---

        응답은 반드시 **JSON 표준 형식**으로 출력하며,
        작은따옴표(') 대신 **큰따옴표(")**만 사용합니다.
        불필요한 설명, 문장은 절대 포함하지 마세요.

        ---

        입력 정보:
        - 직무: %s
        - 학습 목적: %s
        - 주당 학습 가능 시간: %d시간

        ---

        출력 형식(JSON):
        {
          "skills": [
            "추천 기술명 또는 자격증명",
            ...
          ]
        } """.formatted(request.getJob(), request.getPurposes(), request.getWeeklyHours());

    LearningPlan response = chatClient.prompt()
        .user(prompt)
        .call()
        .entity(LearningPlan.class);

    return response;
  }

  // AI가 추천해준 스킬을 사용자가 선택하여 DB 저장
  public LearningPlan saveSelectedSkills(LearningPlan request) {

    try {
      // List<String> → JSON 문자열로 변환
      request.setPurposesJson(objectMapper.writeValueAsString(request.getPurposes()));
      request.setSkillsJson(objectMapper.writeValueAsString(request.getSkills()));

      learningPlanDao.insert(request);

      // VectorStore에 저장
      String content = "직무: " + request.getJob() +
          ", 목적: " + String.join(", ", request.getPurposes()) +
          ", 스킬: " + String.join(", ", request.getSkills()) +
          ", 주당 학습 시간: " + request.getWeeklyHours() + "시간";

      List<Document> document = List.of(
          new Document(content,
              Map.of("job", request.getJob(), "purposes", request.getPurposes(), "skills", request.getSkills())));
      vectorStore.add(document);

    } catch (Exception e) {
      e.printStackTrace();
    }

    return request;
  }

  // plan 조회
  public LearningPlanResponse getPlanById(Long planId) {
    LearningPlanResponse plan = learningPlanDao.selectPlanById(planId);
    return plan;
  }
}
