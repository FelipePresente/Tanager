package tanager.user;

import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import tanager.shared.security.Role;
import tanager.shared.security.UserPrincipal;
import tanager.shared.web.PageResponse;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class UserController {

 private final UserService userService;

 @GetMapping("/me")
 public UserResponse me(@AuthenticationPrincipal UserPrincipal principal) {
 return userService.profile(principal);
 }

 @PutMapping("/me")
 public UserResponse updateProfile(
 @AuthenticationPrincipal UserPrincipal principal,
 @Valid @RequestBody UpdateProfileRequest request) {

 return userService.updateProfile(principal, request);
 }

 @PutMapping("/me/password")
 public ResponseEntity<Void> changePassword(
 @AuthenticationPrincipal UserPrincipal principal,
 @Valid @RequestBody ChangePasswordRequest request) {

 userService.changePassword(principal, request);

 return ResponseEntity.noContent().build();
 }

 @GetMapping("/admin/users")
 @PreAuthorize("hasRole('ADMIN')")
 public PageResponse<UserResponse> list(
 @RequestParam(required = false) Role role,
 @RequestParam(required = false) UserStatus status,
 @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

 return userService.list(role, status, pageable);
 }

 @PatchMapping("/admin/users/{id}/status")
 @PreAuthorize("hasRole('ADMIN')")
 public ResponseEntity<UserResponse> changeStatus(
 @AuthenticationPrincipal UserPrincipal principal,
 @PathVariable UUID id,
 @Valid @RequestBody ChangeUserStatusRequest request) {

 return ResponseEntity.ok(userService.changeStatus(principal, id, request.status()));
 }
}
