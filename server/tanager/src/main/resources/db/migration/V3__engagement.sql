CREATE TABLE attendances (
    id         VARCHAR(36) NOT NULL,
    event_id   VARCHAR(36) NOT NULL,
    user_id    VARCHAR(36) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_attendance (event_id, user_id),
    KEY idx_attendance_user (user_id),
    CONSTRAINT fk_attendance_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE CASCADE,
    CONSTRAINT fk_attendance_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE event_ratings (
    id         VARCHAR(36)  NOT NULL,
    event_id   VARCHAR(36)  NOT NULL,
    user_id    VARCHAR(36)  NOT NULL,
    rating     INT          NOT NULL,
    comment    VARCHAR(500) NULL,
    created_at DATETIME(6)  NOT NULL,
    updated_at DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_rating (event_id, user_id),
    CONSTRAINT fk_rating_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE CASCADE,
    CONSTRAINT fk_rating_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT ck_rating_range CHECK (rating BETWEEN 1 AND 5)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE event_views (
    id         VARCHAR(36) NOT NULL,
    event_id   VARCHAR(36) NOT NULL,
    user_id    VARCHAR(36) NULL,
    source     VARCHAR(20) NOT NULL,
    ip_hash    VARCHAR(64) NOT NULL,
    viewed_on  DATE        NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_view_daily (event_id, ip_hash, viewed_on),
    KEY idx_views_event_day (event_id, viewed_on),
    KEY idx_views_source (event_id, source),
    CONSTRAINT fk_view_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
