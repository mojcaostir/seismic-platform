package com.example.seismic.api_service.controller;

import com.example.seismic.api_service.persistence.SeismicEventEntity;
import com.example.seismic.api_service.persistence.SeismicEventRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventsController {

  private final SeismicEventRepository pgRepo;

  public EventsController(SeismicEventRepository pgRepo, SeismicEventRepository mongoRepo) {
    this.pgRepo = pgRepo;
  }

  @GetMapping("/latest")
  public List<SeismicEventEntity> latestFromPostgres(@RequestParam(defaultValue = "20") int limit) {
    return pgRepo.findAll(PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "timeEpochMs"))).getContent();
  }
}
