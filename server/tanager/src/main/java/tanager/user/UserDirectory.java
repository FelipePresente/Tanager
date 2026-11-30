package tanager.user;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;

public interface UserDirectory {

    Map<UUID, LocalDate> birthDatesOf(Collection<UUID> userIds);

    Map<UUID, String> namesOf(Collection<UUID> userIds);
}
