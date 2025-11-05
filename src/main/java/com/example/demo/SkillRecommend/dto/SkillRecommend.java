package com.example.demo.SkillRecommend.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

@Data
public class SkillRecommend {
    private Long id;
    private String job; // 나중에 회원 정보에서 가져올 것
    private String title;
    private int weeklyHours;
    private List<String> purposes; // JSONB 프론트 입출력용
    private List<String> skills;   // JSONB

    // DB 저장용. MyBatis 매퍼에서 이 필드를 사용
    private String purposesJson;
    private String skillsJson;

    private float progress;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
