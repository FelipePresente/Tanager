package tanager.user;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tanager.shared.error.ApiException;
import tanager.shared.security.Role;
import tanager.shared.security.UserPrincipal;
import tanager.shared.web.PageResponse;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    private User require(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Usuário não encontrado."));
    }

    public UserResponse profile(UserPrincipal principal) {
        return UserResponse.from(require(principal.id()));
    }

    @Transactional
    public UserResponse updateProfile(UserPrincipal principal, UpdateProfileRequest request) {
        User user = require(principal.id());

        if (request.name() != null) {
            user.setName(request.name().trim());
        }
        if (request.birthDate() != null) {
            user.setBirthDate(request.birthDate());
        }
        if (request.avatarUrl() != null) {
            user.setAvatarUrl(request.avatarUrl().isBlank() ? null : request.avatarUrl().trim());
        }

        return UserResponse.from(userRepository.save(user));
    }

    public PageResponse<UserResponse> list(Role role, UserStatus status, Pageable pageable) {
        Page<User> page;

        if (role != null && status != null) {
            page = userRepository.findByRoleAndStatus(role, status, pageable);
        } else if (role != null) {
            page = userRepository.findByRole(role, pageable);
        } else if (status != null) {
            page = userRepository.findByStatus(status, pageable);
        } else {
            page = userRepository.findAll(pageable);
        }

        return PageResponse.from(page, UserResponse::from);
    }

 @Transactional
 public UserResponse changeStatus(UserPrincipal actor, UUID id, UserStatus status) {
 User user = require(id);

 if (user.getId().equals(actor.id()) && status == UserStatus.SUSPENDED) {
 throw ApiException.conflict("Você não pode suspender a própria conta.");
 }

        user.setStatus(status);

        return UserResponse.from(userRepository.save(user));
    }
}
