package tanager.attendance;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tanager.event.EventService;
import tanager.event.dto.EventSummaryResponse;
import tanager.shared.security.Role;
import tanager.shared.security.UserPrincipal;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private EventService eventService;

    private AttendanceService service;
    private UserPrincipal principal;

    @BeforeEach
    void setUp() {
        service = new AttendanceService(attendanceRepository, eventService);
        principal = new UserPrincipal(
                UUID.fromString("40000000-0000-0000-0000-000000000001"),
                "visitante@tanager.local",
                "Ana Costa",
                Role.CONSUMER);
    }

    @Test
    void retornaEventosConfirmadosHidratados() {
        UUID firstId = UUID.fromString("30000000-0000-0000-0000-000000000001");
        UUID secondId = UUID.fromString("30000000-0000-0000-0000-000000000002");
        Attendance first = mock(Attendance.class);
        Attendance second = mock(Attendance.class);

        when(first.getEventId()).thenReturn(firstId);
        when(second.getEventId()).thenReturn(secondId);
        when(attendanceRepository.findByUserIdOrderByCreatedAtDesc(principal.id()))
                .thenReturn(List.of(first, second));

        EventSummaryResponse summary = mock(EventSummaryResponse.class);
        when(eventService.summariesByIds(List.of(firstId, secondId))).thenReturn(List.of(summary));

        assertThat(service.confirmedEvents(principal)).containsExactly(summary);
        verify(eventService).summariesByIds(List.of(firstId, secondId));
    }
}
