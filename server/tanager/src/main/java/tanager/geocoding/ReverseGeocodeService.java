package tanager.geocoding;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Locale;
import java.util.stream.Stream;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import tanager.shared.error.ApiException;

@Service
public class ReverseGeocodeService {

    private final RestClient restClient;
    private final String language;
    private final Cache<String, ReverseGeocodeResponse> cache;
    private final Bucket bucket;

    public ReverseGeocodeService(GeocodingProperties properties) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(4))
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(8));

        this.restClient = RestClient.builder()
                .baseUrl(properties.getBaseUrl())
                .requestFactory(requestFactory)
                .defaultHeader(HttpHeaders.USER_AGENT, properties.getUserAgent())
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
        this.language = properties.getLanguage();
        this.cache = Caffeine.newBuilder()
                .expireAfterWrite(Duration.ofMinutes(properties.getCacheMinutes()))
                .maximumSize(2_000)
                .build();
        this.bucket = Bucket.builder()
                .addLimit(Bandwidth.builder()
                        .capacity(1)
                        .refillGreedy(1, Duration.ofSeconds(1))
                        .build())
                .build();
    }

    public ReverseGeocodeResponse reverse(double latitude, double longitude) {
        if (!Double.isFinite(latitude) || latitude < -90 || latitude > 90
                || !Double.isFinite(longitude) || longitude < -180 || longitude > 180) {
            throw ApiException.badRequest("Coordenadas inválidas.");
        }

        String key = String.format(Locale.ROOT, "%.4f|%.4f", latitude, longitude);
        ReverseGeocodeResponse cached = cache.getIfPresent(key);

        if (cached != null) {
            return cached;
        }

        if (!bucket.tryConsume(1)) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Limite de consultas excedido",
                    "Aguarde alguns segundos antes de selecionar outra localização.");
        }

        NominatimResponse response;

        try {
            response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/reverse")
                            .queryParam("format", "jsonv2")
                            .queryParam("lat", latitude)
                            .queryParam("lon", longitude)
                            .queryParam("zoom", 18)
                            .queryParam("addressdetails", 1)
                            .queryParam("accept-language", language)
                            .build())
                    .retrieve()
                    .body(NominatimResponse.class);
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == HttpStatus.TOO_MANY_REQUESTS.value()) {
                throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Limite de consultas excedido",
                        "O serviço de endereços está ocupado. Tente novamente em instantes.");
            }

            throw new ApiException(HttpStatus.BAD_GATEWAY, "Serviço de endereços indisponível",
                    "Não foi possível consultar o endereço agora.");
        } catch (RestClientException exception) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "Serviço de endereços indisponível",
                    "Não foi possível consultar o endereço agora.");
        }

        ReverseGeocodeResponse result = toResponse(response);
        cache.put(key, result);

        return result;
    }

    ReverseGeocodeResponse toResponse(NominatimResponse response) {
        if (response == null) {
            throw addressNotFound();
        }

        NominatimResponse.NominatimAddress address = response.address();
        String street = address == null ? null : firstNonBlank(
                address.road(), address.pedestrian(), address.footway(), address.path(), address.place());
        String number = address == null ? null : address.houseNumber();
        String neighborhood = address == null ? null : firstNonBlank(
                address.suburb(), address.neighbourhood(), address.quarter(), address.cityDistrict(),
                address.district(), address.borough());
        String city = address == null ? null : firstNonBlank(
                address.city(), address.town(), address.village(), address.municipality());
        String state = address == null ? null : address.state();
        String postcode = address == null ? null : address.postcode();
        String displayName = firstNonBlank(response.displayName());
        String line = joinNonBlank(street, number, ", ");

        if (line == null && displayName != null) {
            line = displayName.split(",", 2)[0].trim();
        }

        if (line == null && neighborhood == null) {
            throw addressNotFound();
        }

        return new ReverseGeocodeResponse(line, neighborhood, city, state, postcode, displayName);
    }

    private ApiException addressNotFound() {
        return ApiException.notFound("Não foi possível identificar um endereço neste ponto.");
    }

    private String firstNonBlank(String... values) {
        return Stream.of(values)
                .filter(value -> value != null && !value.isBlank())
                .findFirst()
                .orElse(null);
    }

    private String joinNonBlank(String first, String second, String separator) {
        if (first == null) {
            return second;
        }

        return second == null ? first : first + separator + second;
    }
}
