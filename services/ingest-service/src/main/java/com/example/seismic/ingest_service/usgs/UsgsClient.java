package com.example.seismic.ingest_service.usgs;

import com.example.seismic.ingest_service.usgs.dto.UsgsFeatureCollection;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
public class UsgsClient {

  private final WebClient webClient;

  public UsgsClient(
      WebClient.Builder builder,
      @Value("${app.usgsBaseUrl}") String baseUrl
  ) {
    this.webClient = builder.baseUrl(baseUrl).build();
  }

  public UsgsFeatureCollection fetchFeatureCollection(
      String startIso,
      String endIso,
      double minMagnitude,
      int limit
  ) {
    try {
      return webClient.get()
          .uri(uriBuilder -> uriBuilder
              .path("/query")
              .queryParam("format", "geojson")
              .queryParam("orderby", "time")
              .queryParam("starttime", startIso)
              .queryParam("endtime", endIso)
              .queryParam("minmagnitude", minMagnitude)
              .queryParam("limit", limit)
              .build())
          .retrieve()
          .bodyToMono(UsgsFeatureCollection.class)
          .block();
    } catch (WebClientResponseException e) {
      // USGS pri 400 pogosto vrne body z razlago; to je zlato za debug
      String body = e.getResponseBodyAsString();
      throw new IllegalArgumentException("USGS request failed: " + e.getStatusCode() + " body=" + body, e);
    }
  }
}
