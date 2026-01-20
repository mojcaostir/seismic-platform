package com.example.seismic.api_service.controller;

import com.example.seismic.api_service.analytics.DailyStatsDoc;
import com.example.seismic.api_service.analytics.DailyStatsRepository;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

  private final DailyStatsRepository dailyStatsRepository;

  public AnalyticsController(DailyStatsRepository dailyStatsRepository) {
    this.dailyStatsRepository = dailyStatsRepository;
  }

  @GetMapping("/daily")
  public List<DailyStatsDoc> dailyStats() {
    return dailyStatsRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
  }
}
