package tanager.geocoding;

public record ReverseGeocodeResponse(
        String address,
        String neighborhood,
        String city,
        String state,
        String postcode,
        String displayName) {
}
