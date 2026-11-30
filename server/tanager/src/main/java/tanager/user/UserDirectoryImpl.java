package tanager.user;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class UserDirectoryImpl implements UserDirectory {

    private final UserRepository userRepository;

    @Override
    public Map<UUID, LocalDate> birthDatesOf(Collection<UUID> userIds) {
        Map<UUID, LocalDate> birthDates = new HashMap<>();

        if (userIds == null || userIds.isEmpty()) {
            return birthDates;
        }

        userRepository.findAllById(userIds).forEach(user -> {
            if (user.getBirthDate() != null) {
                birthDates.put(user.getId(), user.getBirthDate());
            }
        });

        return birthDates;
    }

    @Override
    public Map<UUID, String> namesOf(Collection<UUID> userIds) {
        Map<UUID, String> names = new HashMap<>();

        if (userIds == null || userIds.isEmpty()) {
            return names;
        }

        userRepository.findAllById(userIds).forEach(user -> names.put(user.getId(), user.getName()));

        return names;
    }
}
