package com.example.demo.dto;

import java.util.Date;

import lombok.Data;

@Data
public class LearningRoadmapDay {
  private Long dayId;
  private Long weekId;
  private String dayLabel;
  private String content;
  private Integer expectedTime;
  private String status;
  private Date createdAt;
  private Date updatedAt;

}
