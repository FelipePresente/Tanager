CREATE TABLE media_assets (
    id           VARCHAR(36)  NOT NULL,
    storage_key  VARCHAR(255) NOT NULL,
    url          VARCHAR(500) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    size_bytes   BIGINT       NOT NULL,
    owner_id     VARCHAR(36)  NOT NULL,
    created_at   DATETIME(6)  NOT NULL,
    updated_at   DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_media_key (storage_key),
    KEY idx_media_owner (owner_id),
    CONSTRAINT fk_media_owner FOREIGN KEY (owner_id) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE moderation_logs (
    id           VARCHAR(36)  NOT NULL,
    event_id     VARCHAR(36)  NOT NULL,
    moderator_id VARCHAR(36)  NOT NULL,
    action       VARCHAR(20)  NOT NULL,
    reason       VARCHAR(500) NULL,
    created_at   DATETIME(6)  NOT NULL,
    updated_at   DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    KEY idx_moderation_event (event_id),
    CONSTRAINT fk_moderation_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE CASCADE,
    CONSTRAINT fk_moderation_user FOREIGN KEY (moderator_id) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
