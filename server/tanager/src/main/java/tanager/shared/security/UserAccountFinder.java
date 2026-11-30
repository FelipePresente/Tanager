package tanager.shared.security;

import java.util.Optional;
import java.util.UUID;

public interface UserAccountFinder {

    Optional<UserPrincipal> findActiveAccount(UUID userId);
}
