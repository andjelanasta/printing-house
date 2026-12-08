package com.example.backend.util;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.backend.models.dto.NominatimRezultatDto;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class GeocodingService {

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    // Vraca [latitude, longitude], ili null ako adresa nije pronadjena
    public double[] geokodirajAdresu(String adresa) {
        if (adresa == null || adresa.isBlank()) {
            return null;
        }

        try {
            String enkodovanaAdresa = URLEncoder.encode(adresa, StandardCharsets.UTF_8);
            String url = "https://nominatim.openstreetmap.org/search?format=json&q=" + enkodovanaAdresa;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("User-Agent", "PrintingHouseApp/1.0") // Nominatim zahteva User-Agent header
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            List<NominatimRezultatDto> rezultati = mapper.readValue(
                response.body(),
                mapper.getTypeFactory().constructCollectionType(List.class, NominatimRezultatDto.class)
            );

            if (rezultati.isEmpty()) {
                System.out.println("Geokodiranje nije uspelo za adresu: " + adresa + " (nema rezultata)");
                return null;
            }

            NominatimRezultatDto prvi = rezultati.get(0);
            double lat = Double.parseDouble(prvi.getLat());
            double lon = Double.parseDouble(prvi.getLon());

            return new double[] { lat, lon };

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}