package tanager.shared.security;

import java.util.UUID;

public record UserPrincipal(UUID id, String email, String name, Role role) {

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    public boolean isPromoter() {
        return role == Role.PROMOTER;
    }

}
