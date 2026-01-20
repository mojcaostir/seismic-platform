package com.example.seismic.ingest_service.usgs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Component
public class UsgsQueryBuilder {

  private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_INSTANT;

  private final int lookbackMinutes;
  private final double minMagnitude;
  private final int limit;

  public UsgsQueryBuilder(
      @Value("${app.lookbackMinutes:15}") int lookbackMinutes,
      @Value("${app.minMagnitude:0}") double minMagnitude,
      @Value("${app.limit:50}") int limit
  ) {
    this.lookbackMinutes = lookbackMinutes;
    this.minMagnitude = minMagnitude;
    this.limit = limit;
  }

  public String buildQuery(Instant now, Instant lastPoll) {
    Instant start = (lastPoll != null) ? lastPoll : now.minusSeconds(lookbackMinutes * 60L);
    Instant end = now;

    // USGS expects ISO timestamps (e.g. 2026-01-07T18:00:00Z)
    String startIso = ISO.format(start.atOffset(ZoneOffset.UTC));
    String endIso = ISO.format(end.atOffset(ZoneOffset.UTC));

    return "/query?format=geojson"
        + "&orderby=time"
        + "&starttime=" + startIso
        + "&endtime=" + endIso
        + "&minmagnitude=" + minMagnitude
        + "&limit=" + limit;
  }
}
