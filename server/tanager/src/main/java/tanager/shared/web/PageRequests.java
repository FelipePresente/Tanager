package tanager.shared.web;

import java.util.Set;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PageRequests {

    private PageRequests() {
    }

    public static Pageable of(
            int page, int size, String sort, Sort.Direction direction, Set<String> allowed, String defaultSort, int maxSize) {

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), maxSize);
        String property = sort != null && allowed.contains(sort) ? sort : defaultSort;

        return PageRequest.of(safePage, safeSize, Sort.by(direction, property));
    }
}
