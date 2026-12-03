package tanager.event;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import tanager.event.dto.EventFilter;
import tanager.shared.time.TimeProperties;
import tanager.shared.web.PageResponse;

@ExtendWith(MockitoExtension.class)
class EventControllerTest {

    @Mock
    private EventService eventService;

    private EventController controller;

    @BeforeEach
    void setUp() {
        TimeProperties timeProperties = new TimeProperties();
        timeProperties.setZone(ZoneId.of("America/Sao_Paulo"));

        controller = new EventController(eventService, timeProperties);
    }

    @Test
    void usaOMeioNoiteDeSaoPauloNosLimitesDeData() {
        when(eventService.search(any(EventFilter.class), any(Pageable.class)))
                .thenReturn(new PageResponse<>(List.of(), 0, 12, 0, 0));

        controller.list(
                null,
                List.of("musica", "cultura"),
                null,
                LocalDate.of(2026, 11, 12),
                LocalDate.of(2026, 11, 13),
                null,
                0,
                12,
                "startsAt",
                "asc");

        ArgumentCaptor<EventFilter> filter = ArgumentCaptor.forClass(EventFilter.class);
        verify(eventService).search(filter.capture(), any(Pageable.class));

        assertThat(filter.getValue().categorySlugs()).containsExactly("musica", "cultura");
        assertThat(filter.getValue().from()).isEqualTo(Instant.parse("2026-11-12T03:00:00Z"));
        assertThat(filter.getValue().to()).isEqualTo(Instant.parse("2026-11-14T03:00:00Z"));
    }
}
