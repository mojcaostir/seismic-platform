package com.example.seismic.analytics_service.service;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

@Service
public class DayKeyService {

  public String toUtcDayKey(long epochMs) {
    LocalDate day = Instant.ofEpochMilli(epochMs).atZone(ZoneOffset.UTC).toLocalDate();
    return day.toString(); // YYYY-MM-DD
  }
}
