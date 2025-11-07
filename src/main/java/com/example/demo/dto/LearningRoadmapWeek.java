package com.example.demo.dto;

import java.util.Date;

import lombok.Data;

@Data
public class LearningRoadmapWeek { 
  private Long weekId;
  private Long planId;
  private int weekNumber;
  private String topic;
  private String goal;
  private String status;
  private Date createdAt;
  private Date updatedAt;

}
