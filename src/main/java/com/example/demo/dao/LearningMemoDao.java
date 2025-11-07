package com.example.demo.dao;

import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.demo.dto.LearningMemo;
import com.example.demo.dto.LearningMemoRequest;

@Mapper
public interface LearningMemoDao {
  public int insert(LearningMemoRequest memo);
  // public LearningMemo selectMemoByMemoId(Long memoId);

  // memoId로 대주제(week), 소주제(day), 메모 내용 조회
  public Map<String, Object> selectMemoTopicByMemoId(@Param("memoId") Long memoId);

  // feedback update
  public void updateFeedback(@Param("memoId") Long memoId, @Param("verified") boolean verified, @Param("feedback") String feedback);
}
