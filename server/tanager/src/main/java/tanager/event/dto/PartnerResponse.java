package tanager.event.dto;

import tanager.event.EventPartner;

public record PartnerResponse(String name, String category, String detail, String distance) {

    public static PartnerResponse from(EventPartner partner) {
        return new PartnerResponse(
                partner.getName(),
                partner.getCategory(),
                partner.getDetail(),
                partner.getDistanceLabel());
    }
}
