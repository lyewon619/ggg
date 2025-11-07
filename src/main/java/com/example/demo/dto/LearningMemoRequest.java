package com.example.demo.dto;

import lombok.Data;

@Data
public class LearningMemoRequest {
  private Long dayId;
  private String memoContent;
}
