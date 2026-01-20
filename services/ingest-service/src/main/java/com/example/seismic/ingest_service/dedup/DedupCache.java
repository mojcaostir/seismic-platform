package com.example.seismic.ingest_service.dedup;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DedupCache {

  private final Map<String, Long> seen = new ConcurrentHashMap<>();
  private final long ttlMs = Duration.ofHours(6).toMillis();

  public boolean firstTime(String eventId) {
    cleanupIfNeeded();
    long now = System.currentTimeMillis();
    Long prev = seen.putIfAbsent(eventId, now);
    return prev == null;
  }

  private void cleanupIfNeeded() {

    long now = System.currentTimeMillis();
    if (seen.size() < 10_000) return;

    Iterator<Map.Entry<String, Long>> it = seen.entrySet().iterator();
    while (it.hasNext()) {
      var e = it.next();
      if (now - e.getValue() > ttlMs) it.remove();
    }
  }
}
