package com.example.seismic.analytics_service.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("daily_stats")
public class DailyStatsDoc {

  @Id
  private String id; // "YYYY-MM-DD" (UTC)
  private long count;
  private double sumMagnitude;
  private double maxMagnitude;

  public DailyStatsDoc() {}

  public DailyStatsDoc(String id, long count, double sumMagnitude, double maxMagnitude) {
    this.id = id;
    this.count = count;
    this.sumMagnitude = sumMagnitude;
    this.maxMagnitude = maxMagnitude;
  }

  public String getId() { return id; }
  public void setId(String id) { this.id = id; }

  public long getCount() { return count; }
  public void setCount(long count) { this.count = count; }

  public double getSumMagnitude() { return sumMagnitude; }
  public void setSumMagnitude(double sumMagnitude) { this.sumMagnitude = sumMagnitude; }

  public double getMaxMagnitude() { return maxMagnitude; }
  public void setMaxMagnitude(double maxMagnitude) { this.maxMagnitude = maxMagnitude; }
}
