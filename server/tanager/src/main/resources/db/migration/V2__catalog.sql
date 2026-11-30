CREATE TABLE venues (
    id           VARCHAR(36)  NOT NULL,
    name         VARCHAR(120) NOT NULL,
    address      VARCHAR(200) NOT NULL,
    neighborhood VARCHAR(80)  NOT NULL,
    latitude     DOUBLE       NOT NULL,
    longitude    DOUBLE       NOT NULL,
    created_at   DATETIME(6)  NOT NULL,
    updated_at   DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    KEY idx_venues_name (name(60))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE categories (
    id         VARCHAR(36)  NOT NULL,
    slug       VARCHAR(60)  NOT NULL,
    name       VARCHAR(60)  NOT NULL,
    color      VARCHAR(20)  NULL,
    sort_order INT          NOT NULL DEFAULT 0,
    created_at DATETIME(6)  NOT NULL,
    updated_at DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_categories_slug (slug),
    UNIQUE KEY uk_categories_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE accessibility_tags (
    id         VARCHAR(36)  NOT NULL,
    slug       VARCHAR(60)  NOT NULL,
    label      VARCHAR(80)  NOT NULL,
    icon       VARCHAR(16)  NOT NULL,
    sort_order INT          NOT NULL DEFAULT 0,
    created_at DATETIME(6)  NOT NULL,
    updated_at DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_accessibility_slug (slug)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE events (
    id              VARCHAR(36)  NOT NULL,
    slug            VARCHAR(160) NOT NULL,
    title           VARCHAR(120) NOT NULL,
    description     TEXT         NOT NULL,
    category_id     VARCHAR(36)  NOT NULL,
    venue_id        VARCHAR(36)  NOT NULL,
    starts_at       DATETIME(6)  NOT NULL,
    ends_at         DATETIME(6)  NOT NULL,
    price_type      VARCHAR(20)  NOT NULL,
    price_cents     INT          NULL,
    price_label     VARCHAR(60)  NOT NULL,
    cover_image_url VARCHAR(500) NULL,
    organizer_name  VARCHAR(120) NOT NULL,
    created_by      VARCHAR(36)  NOT NULL,
    status          VARCHAR(20)  NOT NULL,
    rejection_reason VARCHAR(500) NULL,
    published_at    DATETIME(6)  NULL,
    confirmed_count INT          NOT NULL DEFAULT 0,
    views_count     INT          NOT NULL DEFAULT 0,
    deleted_at      DATETIME(6)  NULL,
    version         BIGINT       NOT NULL DEFAULT 0,
    created_at      DATETIME(6)  NOT NULL,
    updated_at      DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_events_slug (slug),
    KEY idx_events_browse (status, starts_at),
    KEY idx_events_category (category_id, starts_at),
    KEY idx_events_venue (venue_id),
    KEY idx_events_created_by (created_by),
    CONSTRAINT fk_events_category FOREIGN KEY (category_id) REFERENCES categories (id),
    CONSTRAINT fk_events_venue FOREIGN KEY (venue_id) REFERENCES venues (id),
    CONSTRAINT fk_events_author FOREIGN KEY (created_by) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE event_accessibility_tags (
    event_id VARCHAR(36) NOT NULL,
    tag_id   VARCHAR(36) NOT NULL,
    PRIMARY KEY (event_id, tag_id),
    KEY idx_eat_tag (tag_id),
    CONSTRAINT fk_eat_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE CASCADE,
    CONSTRAINT fk_eat_tag FOREIGN KEY (tag_id) REFERENCES accessibility_tags (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE event_partners (
    id         VARCHAR(36)  NOT NULL,
    event_id   VARCHAR(36)  NOT NULL,
    name       VARCHAR(120) NOT NULL,
    category   VARCHAR(60)  NOT NULL,
    detail     VARCHAR(200) NOT NULL,
    distance_label VARCHAR(40) NOT NULL,
    sort_order INT          NOT NULL DEFAULT 0,
    created_at DATETIME(6)  NOT NULL,
    updated_at DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    KEY idx_partners_event (event_id),
    CONSTRAINT fk_partners_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
