package tanager.event;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import tanager.event.dto.EventDetailResponse;
import tanager.event.dto.EventFilter;
import tanager.event.dto.EventSummaryResponse;
import tanager.event.dto.MapMarkerResponse;
import tanager.shared.security.UserPrincipal;
import tanager.shared.time.TimeProperties;
import tanager.shared.web.PageRequests;
import tanager.shared.web.PageResponse;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventController {

    private static final Set<String> SORTABLE = Set.of("startsAt", "createdAt", "title", "confirmedCount");
    private static final String DEFAULT_SORT = "startsAt";
    private static final int MAX_PAGE_SIZE = 48;

    private final EventService eventService;
    private final TimeProperties timeProperties;

    @GetMapping
    public PageResponse<EventSummaryResponse> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) List<String> category,
            @RequestParam(required = false) List<String> tag,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String neighborhood,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = DEFAULT_SORT) String sort,
            @RequestParam(defaultValue = "asc") String direction) {

        EventFilter filter = filter(q, category, tag, from, to, neighborhood);
        Pageable pageable = PageRequests.of(
                page, size, sort, direction(direction), SORTABLE, DEFAULT_SORT, MAX_PAGE_SIZE);

        return eventService.search(filter, pageable);
    }

    @GetMapping("/map")
    public List<MapMarkerResponse> map(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) List<String> category,
            @RequestParam(required = false) List<String> tag,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String neighborhood) {

        return eventService.markers(filter(q, category, tag, from, to, neighborhood));
    }

    @GetMapping("/neighborhoods")
    public List<String> neighborhoods() {
        return eventService.neighborhoods();
    }

    @GetMapping("/{key}")
    public EventDetailResponse detail(@PathVariable String key, @AuthenticationPrincipal UserPrincipal viewer) {
        return eventService.detail(key, viewer);
    }

    @GetMapping("/{key}/related")
    public List<EventSummaryResponse> related(@PathVariable String key) {
        return eventService.related(key);
    }

    private EventFilter filter(
            String q,
            List<String> categories,
            List<String> tag,
            LocalDate from,
            LocalDate to,
            String neighborhood) {

        return new EventFilter(
                q,
                categories,
                tag,
                from == null ? null : from.atStartOfDay(timeProperties.getZone()).toInstant(),
                to == null ? null : to.plusDays(1).atStartOfDay(timeProperties.getZone()).toInstant(),
                neighborhood,
                null);
    }

    private Sort.Direction direction(String value) {
        return "desc".equalsIgnoreCase(value) ? Sort.Direction.DESC : Sort.Direction.ASC;
    }
}
