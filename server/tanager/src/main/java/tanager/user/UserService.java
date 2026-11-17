package tanager.user;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import tanager.auth.TokenService;
import tanager.exception.ConflictException;
import tanager.exception.ResourceNotFoundException;
import tanager.role.Role;
import tanager.role.RoleRepository;
import tanager.user.dto.UserResponseDTO;
import tanager.user.dto.UserSignUpDTO;

@Service
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final RoleRepository roleRepository;

    @Value("${app.roles.default}")
    private String defaultRoleName;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            TokenService tokenService,
            RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.roleRepository = roleRepository;
    }

    public List<UserResponseDTO> findAll() {
        List<User> users = this.userRepository.findAll();

        return users.stream()
                .map(UserResponseDTO::fromEntity)
                .toList();
    }

    public String create(UserSignUpDTO data) {
        if (this.userRepository.existsByUsername(data.username())) {
            throw new ConflictException("Username already exists");
        }

        String encryptedPassword = this.passwordEncoder.encode(data.password());

        User newUser = new User(data.username(), encryptedPassword);

        Role role = this.roleRepository.findByName(defaultRoleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role 'user' not found"));

        newUser.setRole(role);

        User createdUser = this.userRepository.save(newUser);
        return this.tokenService.generateToken(createdUser);
    }
}
