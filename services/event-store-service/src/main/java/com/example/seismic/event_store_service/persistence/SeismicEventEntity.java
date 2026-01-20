package com.example.seismic.event_store_service.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "seismic_events")
public class SeismicEventEntity {
  @Id
  private String eventId;

  private double magnitude;
  private String place;
  private long timeEpochMs;
  private double latitude;
  private double longitude;
  private double depthKm;
  private String source;

  public String getEventId() { return eventId; }
  public void setEventId(String eventId) { this.eventId = eventId; }

  public double getMagnitude() { return magnitude; }
  public void setMagnitude(double magnitude) { this.magnitude = magnitude; }

  public String getPlace() { return place; }
  public void setPlace(String place) { this.place = place; }

  public long getTimeEpochMs() { return timeEpochMs; }
  public void setTimeEpochMs(long timeEpochMs) { this.timeEpochMs = timeEpochMs; }

  public double getLatitude() { return latitude; }
  public void setLatitude(double latitude) { this.latitude = latitude; }

  public double getLongitude() { return longitude; }
  public void setLongitude(double longitude) { this.longitude = longitude; }

  public double getDepthKm() { return depthKm; }
  public void setDepthKm(double depthKm) { this.depthKm = depthKm; }

  public String getSource() { return source; }
  public void setSource(String source) { this.source = source; }
}
