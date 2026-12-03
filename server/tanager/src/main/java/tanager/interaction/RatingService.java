package tanager.interaction;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tanager.attendance.AttendanceService;
import tanager.event.EventService;
import tanager.interaction.dto.MyRatingResponse;
import tanager.interaction.dto.RatingResponse;
import tanager.interaction.dto.RatingSummaryResponse;
import tanager.shared.error.ApiException;
import tanager.shared.security.UserPrincipal;
import tanager.user.UserDirectory;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RatingService {

    private final EventRatingRepository ratingRepository;
    private final AttendanceService attendanceService;
    private final EventService eventService;
    private final UserDirectory userDirectory;

    @Transactional
    public RatingSummaryResponse save(UUID eventId, UserPrincipal principal, int rating, String comment) {
        eventService.requirePublished(eventId);

        if (!attendanceService.hasAttended(eventId, principal.id())) {
            throw ApiException.forbidden("Confirme presença no evento para avaliá-lo.");
        }

        EventRating entity = ratingRepository.findByEventIdAndUserId(eventId, principal.id())
                .orElseGet(() -> new EventRating(eventId, principal.id(), rating, null));

        entity.setRating(rating);
        entity.setComment(comment == null || comment.isBlank() ? null : comment.trim());
        ratingRepository.save(entity);

        return summary(eventId, principal);
    }

    @Transactional
    public void remove(UUID eventId, UserPrincipal principal) {
        EventRating entity = ratingRepository.findByEventIdAndUserId(eventId, principal.id())
                .orElseThrow(() -> ApiException.notFound("Você não avaliou este evento."));

        ratingRepository.delete(entity);
    }

    public List<MyRatingResponse> mine(UserPrincipal principal) {
        return ratingRepository.findByUserIdOrderByCreatedAtDesc(principal.id()).stream()
                .map(rating -> new MyRatingResponse(
                        rating.getEventId().toString(),
                        rating.getRating(),
                        rating.getComment(),
                        rating.getCreatedAt()))
                .toList();
    }

    public double averageRating(UUID eventId) {
        return round(ratingRepository.averageRating(eventId));
    }

    public long ratingCount(UUID eventId) {
        return ratingRepository.countByEventId(eventId);
    }

    public RatingSummaryResponse summary(UUID eventId, UserPrincipal principal) {
        eventService.requirePublished(eventId);

        List<EventRating> ratings = ratingRepository.findByEventIdOrderByCreatedAtDesc(eventId);

        Map<UUID, String> names = userDirectory.namesOf(
                ratings.stream().map(EventRating::getUserId).distinct().toList());

        List<RatingResponse> reviews = ratings.stream()
                .map(rating -> new RatingResponse(
                        names.getOrDefault(rating.getUserId(), "Participante"),
                        rating.getRating(),
                        rating.getComment(),
                        rating.getCreatedAt()))
                .toList();

        Integer myRating = principal == null
                ? null
                : ratingRepository.findByEventIdAndUserId(eventId, principal.id())
                        .map(EventRating::getRating)
                        .orElse(null);

        double average = ratings.isEmpty()
                ? 0
                : ratings.stream().mapToInt(EventRating::getRating).average().orElse(0);

        return new RatingSummaryResponse(round(average), ratings.size(), myRating, reviews);
    }

    private double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
