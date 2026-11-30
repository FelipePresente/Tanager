package tanager.user;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import tanager.shared.security.UserAccountFinder;
import tanager.shared.security.UserPrincipal;

@Component
@RequiredArgsConstructor
public class UserAccountFinderImpl implements UserAccountFinder {

    private final UserRepository userRepository;

    @Override
    public Optional<UserPrincipal> findActiveAccount(UUID userId) {
        return userRepository.findById(userId)
                .filter(User::isActive)
                .map(user -> new UserPrincipal(user.getId(), user.getEmail(), user.getName(), user.getRole()));
    }
}
