package com.example.demo.SkillRecommend;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.SkillRecommend.dto.SkillRecommend;



@RestController
@RequestMapping("/skill")
public class SkillRecommendController {

  @Autowired
  private SkillRecommendService skillRecommendService;

  @PostMapping("/recommend")
  public SkillRecommend recommendSkills(@RequestBody SkillRecommend request) {
    SkillRecommend response = skillRecommendService.recommendSkill(request);
    return response;
  }
}
