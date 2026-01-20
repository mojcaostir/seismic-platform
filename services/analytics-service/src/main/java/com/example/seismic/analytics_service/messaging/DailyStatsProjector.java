package com.example.seismic.analytics_service.messaging;

import com.example.seismic.analytics_service.service.DayKeyService;
import com.example.seismic.shared.SeismicEventMessage;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

@Service
public class DailyStatsProjector {

  private final MongoTemplate mongoTemplate;
  private final DayKeyService dayKeyService;

  public DailyStatsProjector(MongoTemplate mongoTemplate, DayKeyService dayKeyService) {
    this.mongoTemplate = mongoTemplate;
    this.dayKeyService = dayKeyService;
  }

  @RabbitListener(queues = RabbitTopologyConfig.QUEUE)
  public void onMessage(SeismicEventMessage msg) {
    String dayKey = dayKeyService.toUtcDayKey(msg.timeEpochMs());

    Query q = new Query(Criteria.where("_id").is(dayKey));

    Update u = new Update()
        .inc("count", 1)
        .inc("sumMagnitude", msg.magnitude())
        .max("maxMagnitude", msg.magnitude())
        .setOnInsert("_id", dayKey);

    mongoTemplate.upsert(q, u, "daily_stats");
  }
}
