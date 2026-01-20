package com.example.seismic.ingest_service.usgs;

import com.example.seismic.ingest_service.usgs.dto.UsgsFeature;
import com.example.seismic.ingest_service.usgs.dto.UsgsFeatureCollection;
import com.example.seismic.ingest_service.usgs.dto.UsgsGeometry;
import com.example.seismic.ingest_service.usgs.dto.UsgsProperties;
import com.example.seismic.shared.SeismicEventMessage;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class UsgsGeoJsonMapper {

  public List<SeismicEventMessage> toMessages(UsgsFeatureCollection fc) {
    if (fc == null || fc.features() == null || fc.features().isEmpty()) return List.of();

    List<SeismicEventMessage> out = new ArrayList<>();

    for (UsgsFeature f : fc.features()) {
      if (f == null) continue;

      String eventId = f.id();
      UsgsProperties props = f.properties();
      UsgsGeometry geo = f.geometry();

      Long time = props != null ? props.time() : null;
      if (eventId == null || eventId.isBlank()) continue;
      if (time == null || time <= 0) continue;

      Double magVal = props != null ? props.mag() : null;
      String place = props != null && props.place() != null ? props.place() : "";

      double lon = Double.NaN, lat = Double.NaN, depthKm = Double.NaN;
      List<Double> coords = geo != null ? geo.coordinates() : null;
      if (coords != null) {
        if (coords.size() > 0 && coords.get(0) != null) lon = coords.get(0);
        if (coords.size() > 1 && coords.get(1) != null) lat = coords.get(1);
        if (coords.size() > 2 && coords.get(2) != null) depthKm = coords.get(2);
      }

      out.add(new SeismicEventMessage(
          eventId,
          magVal != null ? magVal : 0.0,
          place,
          time,
          lat,
          lon,
          depthKm,
          "USGS"
      ));
    }

    return out;
  }
}
