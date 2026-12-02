package com.kacpersatora.ev.energy;

import com.kacpersatora.ev.energy.dto.CarbonApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class CarbonIntensityClient {

    private static final String BASE_URL = "https://api.carbonintensity.org.uk";
    private static final DateTimeFormatter API_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm'Z'").withZone(ZoneOffset.UTC);

    private final RestClient carbonIntensityRestClient;

    public List<CarbonApiResponse.Interval> fetchGenerationMix(Instant from, Instant to) {
        String fromParam = API_DATE_FORMAT.format(from);
        String toParam = API_DATE_FORMAT.format(to);
        URI uri = URI.create(BASE_URL + "/generation/" + fromParam + "/" + toParam);

        try {
            CarbonApiResponse response = carbonIntensityRestClient.get()
                    .uri(uri)
                    .retrieve()
                    .body(CarbonApiResponse.class);

            if (response == null || response.data() == null) {
                return List.of();
            }
            return response.data();
        } catch (RestClientException ex) {
            log.error("Failed to fetch generation mix ({}): {}", uri, ex.getMessage(), ex);
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "UK Carbon Intensity API is currently unavailable"
            );
        }
    }
}
