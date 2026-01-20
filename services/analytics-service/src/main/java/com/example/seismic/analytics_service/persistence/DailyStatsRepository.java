package com.example.seismic.analytics_service.persistence;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface DailyStatsRepository extends MongoRepository<DailyStatsDoc, String> {}
