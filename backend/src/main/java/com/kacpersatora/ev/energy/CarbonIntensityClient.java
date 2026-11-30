package com.kacpersatora.ev.energy;

import com.kacpersatora.ev.energy.dto.CarbonApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CarbonIntensityClient {

    private static final DateTimeFormatter API_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm'Z'").withZone(ZoneOffset.UTC);
    private final RestClient carbonIntensityRestClient;

    public List<CarbonApiResponse.Interval> fetchGenerationMix(Instant from, Instant to) {
        String fromParam = API_DATE_FORMAT.format(from);
        String toParam = API_DATE_FORMAT.format(to);

        try {
            CarbonApiResponse response = carbonIntensityRestClient.get()
                    .uri("/generation/{from}/{to}", fromParam, toParam)
                    .retrieve()
                    .body(CarbonApiResponse.class);

            if (response == null || response.data() == null) {
                return List.of();
            }
            return response.data();
        } catch (RestClientException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "UK Carbon Intensity API currently unavailable"
            );
        }
    }
}
