package tanager.event;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import tanager.event.dto.SaveEventRequest;
import tanager.event.dto.VenueRequest;
import tanager.shared.error.ApiException;
import tanager.shared.security.Role;
import tanager.shared.security.UserPrincipal;

class EventServiceTest {

    private EventService service;
    private UserPrincipal author;

    @BeforeEach
    void setUp() {
        service = new EventService(
                mock(EventRepository.class),
                mock(CategoryRepository.class),
                mock(AccessibilityTagRepository.class),
                mock(VenueRepository.class));

        author = new UserPrincipal(
                UUID.fromString("40000000-0000-0000-0000-000000000001"),
                "promotor@tanager.local",
                "Maré Produções",
                Role.PROMOTER);
    }

    @Test
    void recusaLatitudeForaDoIntervaloValido() {
        SaveEventRequest request = request(
                Instant.now().plusSeconds(3600),
                Instant.now().plusSeconds(7200),
                91,
                -45.4);

        assertThatThrownBy(() -> service.create(author, request))
                .isInstanceOf(ApiException.class)
                .hasMessage("Informe uma latitude válida.");
    }

    @Test
    void recusaEventoQueComecaNoPassado() {
        SaveEventRequest request = request(
                Instant.now().minusSeconds(3600),
                Instant.now().plusSeconds(3600),
                -23.6,
                -45.4);

        assertThatThrownBy(() -> service.create(author, request))
                .isInstanceOf(ApiException.class)
                .hasMessage("O início do evento deve ser no futuro.");
    }

    @Test
    void devolveEventoRecusadoParaAnaliseQuandoOWPromotorCorrigeOSDados() {
        EventRepository eventRepository = mock(EventRepository.class);
        CategoryRepository categoryRepository = mock(CategoryRepository.class);
        AccessibilityTagRepository tagRepository = mock(AccessibilityTagRepository.class);
        VenueRepository venueRepository = mock(VenueRepository.class);
        EventService localService = new EventService(
                eventRepository,
                categoryRepository,
                tagRepository,
                venueRepository);

        UUID eventId = UUID.fromString("30000000-0000-0000-0000-000000000001");
        Event event = mock(Event.class);
        Category category = mock(Category.class);
        Venue venue = mock(Venue.class);

        when(event.getId()).thenReturn(eventId);
        when(event.getCreatedById()).thenReturn(author.id());
        when(event.getStatus()).thenReturn(EventStatus.REJECTED);
        when(event.getCategory()).thenReturn(category);
        when(event.getVenue()).thenReturn(venue);
        when(event.getAccessibilityTags()).thenReturn(new java.util.LinkedHashSet<>());
        when(event.getPartners()).thenReturn(new java.util.ArrayList<>());
        when(eventRepository.findById(eventId)).thenReturn(java.util.Optional.of(event));
        when(categoryRepository.findBySlug("musica")).thenReturn(java.util.Optional.of(category));
        when(venueRepository.findFirstByNameIgnoreCaseAndNeighborhoodIgnoreCase("Praça da Cultura", "Centro"))
                .thenReturn(java.util.Optional.of(venue));
        when(venueRepository.save(venue)).thenReturn(venue);
        when(eventRepository.save(event)).thenReturn(event);

        SaveEventRequest request = request(
                Instant.now().plusSeconds(3600),
                Instant.now().plusSeconds(7200),
                -23.6,
                -45.4);

        localService.update(eventId, author, request);

        verify(event).setStatus(EventStatus.PENDING);
        verify(event).setRejectionReason(null);
        verify(event).setPublishedAt(null);
    }

    private SaveEventRequest request(
            Instant startsAt,
            Instant endsAt,
            double latitude,
            double longitude) {

        VenueRequest venue = new VenueRequest(
                "Praça da Cultura",
                "Av. da Praia, 100",
                "Centro",
                latitude,
                longitude);

        return new SaveEventRequest(
                "Festival de Música à Beira-Mar",
                "Uma programação musical para toda a cidade.",
                "musica",
                venue,
                startsAt,
                endsAt,
                PriceType.FREE,
                null,
                "Gratuito",
                "https://example.com/event.jpg",
                "Maré Produções",
                List.of(),
                List.of());
    }
}
