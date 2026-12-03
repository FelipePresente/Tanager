package tanager.event;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import tanager.event.dto.AccessibilityTagResponse;
import tanager.event.dto.EventSummaryResponse;
import tanager.event.dto.MapMarkerResponse;

class EventMapperTest {

    private Event event;
    private Category category;
    private Venue venue;
    private AccessibilityTag tag;

    @BeforeEach
    void setUp() {
        event = mock(Event.class);
        category = mock(Category.class);
        venue = mock(Venue.class);
        tag = mock(AccessibilityTag.class);

        when(event.getId()).thenReturn(UUID.fromString("30000000-0000-0000-0000-000000000001"));
        when(event.getSlug()).thenReturn("festival-mar");
        when(event.getTitle()).thenReturn("Festival de Música à Beira-Mar");
        when(event.getCategory()).thenReturn(category);
        when(event.getVenue()).thenReturn(venue);
        when(event.getStartsAt()).thenReturn(Instant.parse("2026-11-13T19:00:00Z"));
        when(event.getEndsAt()).thenReturn(Instant.parse("2026-11-14T01:00:00Z"));
        when(event.getPriceType()).thenReturn(PriceType.FREE);
        when(event.getPriceLabel()).thenReturn("Gratuito");
        when(event.getCoverImageUrl()).thenReturn("https://example.com/event.jpg");
        when(event.getStatus()).thenReturn(EventStatus.APPROVED);
        when(event.getConfirmedCount()).thenReturn(12);
        when(event.getViewsCount()).thenReturn(34);

        when(category.getSlug()).thenReturn("musica");
        when(category.getName()).thenReturn("Música");

        when(venue.getName()).thenReturn("Praça da Cultura");
        when(venue.getNeighborhood()).thenReturn("Centro");
        when(venue.getLatitude()).thenReturn(-23.635);
        when(venue.getLongitude()).thenReturn(-45.415);

        when(tag.getSlug()).thenReturn("libras");
        when(tag.getLabel()).thenReturn("Libras");
        when(tag.getIcon()).thenReturn("🤟");
        when(tag.getSortOrder()).thenReturn(1);

        when(event.getAccessibilityTags()).thenReturn(new LinkedHashSet<>(Set.of(tag)));
    }

    @Test
    void resumoIncluiVisualizacoesParaOPainelDoPromotor() {
        EventSummaryResponse response = EventMapper.toSummary(event);

        assertThat(response.viewsCount()).isEqualTo(34);
        assertThat(response.accessibilityTags())
                .extracting(AccessibilityTagResponse::slug)
                .containsExactly("libras");
    }

    @Test
    void marcadorContemDadosNecessariosParaOLateralDoMapa() {
        MapMarkerResponse response = EventMapper.toMarker(event);

        assertThat(response.venueName()).isEqualTo("Praça da Cultura");
        assertThat(response.neighborhood()).isEqualTo("Centro");
        assertThat(response.endsAt()).isEqualTo(Instant.parse("2026-11-14T01:00:00Z"));
        assertThat(response.accessibilityTags())
                .extracting(AccessibilityTagResponse::label)
                .containsExactly("Libras");
    }
}
