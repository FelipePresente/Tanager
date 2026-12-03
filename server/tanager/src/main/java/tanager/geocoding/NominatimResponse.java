package tanager.geocoding;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
record NominatimResponse(
        @JsonProperty("display_name") String displayName,
        NominatimAddress address) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    record NominatimAddress(
            String road,
            String pedestrian,
            String footway,
            String path,
            String place,
            @JsonProperty("house_number") String houseNumber,
            String suburb,
            String neighbourhood,
            String quarter,
            @JsonProperty("city_district") String cityDistrict,
            String district,
            String borough,
            String city,
            String town,
            String village,
            String municipality,
            String state,
            String postcode) {
    }
}
