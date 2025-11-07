package com.example.demo.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class LearningPlanResponse {
    private Long planId;
    private String job; // 나중에 회원 정보에서 가져올 것
    private String title;
    private int weeklyHours;

    // DB 저장용. MyBatis 매퍼에서 이 필드를 사용
    private String purposes;
    private String skills;

    private float progress;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
