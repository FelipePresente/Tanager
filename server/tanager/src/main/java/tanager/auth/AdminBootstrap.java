package tanager.auth;

import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;
import tanager.shared.security.Role;
import tanager.user.User;
import tanager.user.UserRepository;

@Component
@RequiredArgsConstructor
public class AdminBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final BootstrapProperties properties;

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) {
        if (userRepository.findFirstByRole(Role.ADMIN).isPresent()) {
            return;
        }

        if (!StringUtils.hasText(properties.getAdminEmail()) || !StringUtils.hasText(properties.getAdminPassword())) {
            log.warn("Nenhum administrador existe e o bootstrap não está configurado.");

            return;
        }

        User admin = new User(
                properties.getAdminEmail().trim().toLowerCase(Locale.ROOT),
                properties.getAdminName(),
                passwordEncoder.encode(properties.getAdminPassword()),
                Role.ADMIN);

        userRepository.save(admin);

        log.info("Administrador inicial criado para {}", admin.getEmail());
    }
}
