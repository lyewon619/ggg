package com.example.demo.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class LearningMemo {
  private Long memoId;
  private Long dayId;
  private String memoContent;
  private String feedback;
  private Boolean verified;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

}
