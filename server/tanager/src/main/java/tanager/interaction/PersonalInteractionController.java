package tanager.interaction;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import tanager.interaction.dto.MyRatingResponse;
import tanager.shared.security.UserPrincipal;

@RestController
@RequestMapping("/api/v1/me/ratings")
@RequiredArgsConstructor
public class PersonalInteractionController {

    private final RatingService ratingService;

    @GetMapping
    public List<MyRatingResponse> mine(@AuthenticationPrincipal UserPrincipal principal) {
        return ratingService.mine(principal);
    }
}
