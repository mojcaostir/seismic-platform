package com.example.seismic.api_service.analytics;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface DailyStatsRepository extends MongoRepository<DailyStatsDoc, String> {}
