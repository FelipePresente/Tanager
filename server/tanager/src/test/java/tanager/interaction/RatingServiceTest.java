package tanager.interaction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tanager.attendance.AttendanceService;
import tanager.event.EventService;
import tanager.shared.security.Role;
import tanager.shared.security.UserPrincipal;
import tanager.user.UserDirectory;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private EventRatingRepository ratingRepository;

    @Mock
    private EventService eventService;

    @Mock
    private AttendanceService attendanceService;

    @Mock
    private UserDirectory userDirectory;

    private RatingService service;
    private UserPrincipal principal;

    @BeforeEach
    void setUp() {
        service = new RatingService(ratingRepository, attendanceService, eventService, userDirectory);
        principal = new UserPrincipal(
                UUID.fromString("40000000-0000-0000-0000-000000000001"),
                "visitante@tanager.local",
                "Ana Costa",
                Role.CONSUMER);
    }

    @Test
    void retornaAsAvaliacoesDoUsuarioComOIdDoEvento() {
        UUID eventId = UUID.fromString("30000000-0000-0000-0000-000000000001");
        EventRating rating = mock(EventRating.class);

        when(rating.getEventId()).thenReturn(eventId);
        when(rating.getRating()).thenReturn(5);
        when(rating.getComment()).thenReturn("Ótimo evento");
        when(ratingRepository.findByUserIdOrderByCreatedAtDesc(principal.id())).thenReturn(List.of(rating));

        assertThat(service.mine(principal)).singleElement().satisfies(myRating -> {
            assertThat(myRating.eventId()).isEqualTo(eventId.toString());
            assertThat(myRating.rating()).isEqualTo(5);
            assertThat(myRating.comment()).isEqualTo("Ótimo evento");
        });
    }
}
