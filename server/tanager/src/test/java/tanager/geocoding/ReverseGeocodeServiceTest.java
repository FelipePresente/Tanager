package tanager.geocoding;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import tanager.shared.error.ApiException;

class ReverseGeocodeServiceTest {

    private ReverseGeocodeService service;

    @BeforeEach
    void setUp() {
        service = new ReverseGeocodeService(new GeocodingProperties());
    }

    @Test
    void mapsStreetNumberAndNeighborhood() {
        NominatimResponse.NominatimAddress address = new NominatimResponse.NominatimAddress(
                "Rua São Benedito", null, null, null, null, "123", "Centro", null, null, null, null,
                null, "Caraguatatuba", null, null, null, "São Paulo", "11660-497");
        NominatimResponse response = new NominatimResponse(
                "Rua São Benedito, Centro, Caraguatatuba, São Paulo, Brasil", address);

        ReverseGeocodeResponse result = service.toResponse(response);

        assertThat(result.address()).isEqualTo("Rua São Benedito, 123");
        assertThat(result.neighborhood()).isEqualTo("Centro");
        assertThat(result.city()).isEqualTo("Caraguatatuba");
        assertThat(result.state()).isEqualTo("São Paulo");
        assertThat(result.postcode()).isEqualTo("11660-497");
    }

    @Test
    void fallsBackToDisplayNameAndQuarter() {
        NominatimResponse.NominatimAddress address = new NominatimResponse.NominatimAddress(
                null, null, null, null, "Praça da Matriz", null, null, null, "Jardim Califórnia", null,
                null, null, "Caraguatatuba", null, null, null, "São Paulo", null);
        NominatimResponse response = new NominatimResponse("Praça da Matriz, Caraguatatuba", address);

        ReverseGeocodeResponse result = service.toResponse(response);

        assertThat(result.address()).isEqualTo("Praça da Matriz");
        assertThat(result.neighborhood()).isEqualTo("Jardim Califórnia");
    }

    @Test
    void rejectsCoordinatesOutsideTheValidRange() {
        assertThatThrownBy(() -> service.reverse(91, -45))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("Coordenadas inválidas");
    }

    @Test
    void rejectsPointsWithoutAddressData() {
        assertThatThrownBy(() -> service.toResponse(null))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("Não foi possível identificar");
    }
}
