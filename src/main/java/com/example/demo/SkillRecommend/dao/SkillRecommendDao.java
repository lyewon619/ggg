package com.example.demo.SkillRecommend.dao;

import org.apache.ibatis.annotations.Mapper;

import com.example.demo.SkillRecommend.dto.SkillRecommend;

@Mapper
public interface SkillRecommendDao {
  public void insert(SkillRecommend skillRecommend);
  
}
