package com.example.seismic.ingest_service.ingest;

import com.example.seismic.ingest_service.dedup.DedupCache;
import com.example.seismic.ingest_service.messaging.EventPublisher;
import com.example.seismic.ingest_service.usgs.UsgsClient;
import com.example.seismic.ingest_service.usgs.UsgsGeoJsonMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;


@Component
public class UsgsPoller {

  private static final Logger log = LoggerFactory.getLogger(UsgsPoller.class);
  private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_INSTANT;

  private final UsgsClient client;
  private final UsgsGeoJsonMapper mapper;
  private final DedupCache dedup;
  private final EventPublisher publisher;

  private final int lookbackMinutes;
  private final double minMagnitude;
  private final int limit;

  private volatile Instant lastPoll = null;

  public UsgsPoller(
      UsgsClient client,
      UsgsGeoJsonMapper mapper,
      DedupCache dedup,
      EventPublisher publisher,
      @Value("${app.lookbackMinutes:15}") int lookbackMinutes,
      @Value("${app.minMagnitude:0}") double minMagnitude,
      @Value("${app.limit:50}") int limit
  ) {
    this.client = client;
    this.mapper = mapper;
    this.dedup = dedup;
    this.publisher = publisher;
    this.lookbackMinutes = lookbackMinutes;
    this.minMagnitude = minMagnitude;
    this.limit = limit;
  }

  @Scheduled(fixedDelayString = "${app.pollMs:30000}")
  public void poll() {
    Instant now = Instant.now().truncatedTo(ChronoUnit.MILLIS);
    Instant start = ((lastPoll != null) ? lastPoll : now.minusSeconds(lookbackMinutes * 60L)).truncatedTo(ChronoUnit.MILLIS);

    String startIso = ISO.format(start);
    String endIso = ISO.format(now);

    var fc = client.fetchFeatureCollection(startIso, endIso, minMagnitude, limit);
    var msgs = mapper.toMessages(fc);

    int published = 0;
    int skipped = 0;

    for (var msg : msgs) {
      if (!dedup.firstTime(msg.eventId())) {
        skipped++;
        continue;
      }
      publisher.publish(msg);
      log.info("USGS message published: {}", msg);
      published++;
    }

    lastPoll = now;

    log.info("USGS poll done: start={}, end={}, fetched={}, published={}, skippedDedup={}",
        startIso, endIso, msgs.size(), published, skipped);
  }
}
