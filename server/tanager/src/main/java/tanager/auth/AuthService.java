package tanager.auth;

import java.time.LocalDate;
import java.time.Period;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tanager.auth.dto.LoginRequest;
import tanager.auth.dto.RegisterRequest;
import tanager.shared.error.ApiException;
import tanager.shared.security.JwtService;
import tanager.shared.security.Role;
import tanager.shared.security.UserPrincipal;
import tanager.shared.time.TimeProperties;
import tanager.user.User;
import tanager.user.UserRepository;
import tanager.user.UserResponse;

@Service
@RequiredArgsConstructor
public class AuthService {

 private static final int MINIMUM_PROMOTER_AGE = 18;

 private final UserRepository userRepository;
 private final PasswordEncoder passwordEncoder;
 private final JwtService jwtService;
 private final TimeProperties timeProperties;

 @Transactional
 public AuthenticatedUser register(RegisterRequest request) {
 String email = normalize(request.email());

 if (userRepository.existsByEmail(email)) {
 throw ApiException.conflict("Já existe uma conta com este e-mail.");
 }

 Role role = request.roleOrDefault();

 if (role == Role.ADMIN) {
 throw ApiException.badRequest("Perfil administrativo não pode ser autoatribuído.");
 }

 if (role == Role.PROMOTER && ageOf(request.birthDate()) < MINIMUM_PROMOTER_AGE) {
 throw ApiException.badRequest("Promotores de eventos precisam ter 18 anos ou mais.");
 }

 User user = new User(email, request.name().trim(), passwordEncoder.encode(request.password()), role);
 user.setBirthDate(request.birthDate());

 return authenticated(userRepository.save(user));
 }

 @Transactional(readOnly = true)
 public AuthenticatedUser login(LoginRequest request) {
 User user = userRepository.findByEmail(normalize(request.email()))
 .orElseThrow(() -> ApiException.unauthorized("E-mail ou senha incorretos."));

 if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
 throw ApiException.unauthorized("E-mail ou senha incorretos.");
 }

 if (!user.isActive()) {
 throw ApiException.forbidden("Esta conta está suspensa. Fale com a equipe Tanager.");
 }

 return authenticated(user);
 }

 private int ageOf(LocalDate birthDate) {
 return Period.between(birthDate, LocalDate.now(timeProperties.getZone())).getYears();
 }

 private AuthenticatedUser authenticated(User user) {
 UserPrincipal principal = principal(user);

 return new AuthenticatedUser(jwtService.issue(principal), UserResponse.from(user));
 }

 private UserPrincipal principal(User user) {
 return new UserPrincipal(user.getId(), user.getEmail(), user.getName(), user.getRole());
 }

 private String normalize(String email) {
 return email.trim().toLowerCase(Locale.ROOT);
 }

 public record AuthenticatedUser(String token, UserResponse user) {
 }
}
