SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(36) NOT NULL,
    email VARCHAR(180) NOT NULL,
    name VARCHAR(80) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    birth_date DATE NULL,
    avatar_url VARCHAR(500) NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email),
    KEY idx_user_role (role),
    KEY idx_user_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS categories (
    id VARCHAR(36) NOT NULL,
    slug VARCHAR(60) NOT NULL,
    name VARCHAR(60) NOT NULL,
    color VARCHAR(20) NULL,
    sort_order INT NOT NULL DEFAULT 0,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_categories_slug (slug),
    UNIQUE KEY uk_categories_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS accessibility_tags (
    id VARCHAR(36) NOT NULL,
    slug VARCHAR(60) NOT NULL,
    label VARCHAR(80) NOT NULL,
    icon VARCHAR(16) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_accessibility_slug (slug)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS venues (
    id VARCHAR(36) NOT NULL,
    name VARCHAR(120) NOT NULL,
    address VARCHAR(200) NOT NULL,
    neighborhood VARCHAR(80) NOT NULL,
    latitude DOUBLE NOT NULL,
    longitude DOUBLE NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS events (
    id VARCHAR(36) NOT NULL,
    slug VARCHAR(160) NOT NULL,
    title VARCHAR(120) NOT NULL,
    description LONGTEXT NOT NULL,
    category_id VARCHAR(36) NOT NULL,
    venue_id VARCHAR(36) NOT NULL,
    starts_at DATETIME(6) NOT NULL,
    ends_at DATETIME(6) NOT NULL,
    price_type VARCHAR(20) NOT NULL,
    price_cents INT NULL,
    price_label VARCHAR(60) NOT NULL,
    cover_image_url VARCHAR(500) NULL,
    organizer_name VARCHAR(120) NOT NULL,
    created_by VARCHAR(36) NOT NULL,
    status VARCHAR(20) NOT NULL,
    rejection_reason VARCHAR(500) NULL,
    published_at DATETIME(6) NULL,
    confirmed_count INT NOT NULL DEFAULT 0,
    views_count INT NOT NULL DEFAULT 0,
    deleted_at DATETIME(6) NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_events_slug (slug),
    KEY idx_event_status_starts (status, starts_at),
    KEY idx_event_created_by (created_by),
    KEY idx_event_category (category_id),
    KEY idx_event_venue (venue_id),
    KEY idx_event_published_at (published_at),
    CONSTRAINT fk_events_category FOREIGN KEY (category_id) REFERENCES categories (id),
    CONSTRAINT fk_events_venue FOREIGN KEY (venue_id) REFERENCES venues (id),
    CONSTRAINT fk_events_author FOREIGN KEY (created_by) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS event_accessibility_tags (
    event_id VARCHAR(36) NOT NULL,
    tag_id VARCHAR(36) NOT NULL,
    PRIMARY KEY (event_id, tag_id),
    KEY idx_eat_tag (tag_id),
    CONSTRAINT fk_eat_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE CASCADE,
    CONSTRAINT fk_eat_tag FOREIGN KEY (tag_id) REFERENCES accessibility_tags (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS event_partners (
    id VARCHAR(36) NOT NULL,
    event_id VARCHAR(36) NOT NULL,
    name VARCHAR(120) NOT NULL,
    category VARCHAR(60) NOT NULL,
    detail VARCHAR(200) NOT NULL,
    distance_label VARCHAR(40) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_partners_event (event_id),
    CONSTRAINT fk_partners_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS attendances (
    id VARCHAR(36) NOT NULL,
    event_id VARCHAR(36) NOT NULL,
    user_id VARCHAR(36) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_attendance_event_user (event_id, user_id),
    KEY idx_attendance_user_created (user_id, created_at),
    CONSTRAINT fk_attendance_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE CASCADE,
    CONSTRAINT fk_attendance_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS event_ratings (
    id VARCHAR(36) NOT NULL,
    event_id VARCHAR(36) NOT NULL,
    user_id VARCHAR(36) NOT NULL,
    rating INT NOT NULL,
    comment VARCHAR(500) NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_rating_event_user (event_id, user_id),
    KEY idx_rating_event_created (event_id, created_at),
    CONSTRAINT fk_rating_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE CASCADE,
    CONSTRAINT fk_rating_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT ck_rating_range CHECK (rating BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS event_views (
    id VARCHAR(36) NOT NULL,
    event_id VARCHAR(36) NOT NULL,
    user_id VARCHAR(36) NULL,
    source VARCHAR(20) NOT NULL,
    ip_hash VARCHAR(64) NOT NULL,
    viewed_on DATE NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_view_event_ip_day (event_id, ip_hash, viewed_on),
    KEY idx_view_event_day (event_id, viewed_on),
    KEY idx_view_day (viewed_on),
    CONSTRAINT fk_view_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS articles (
    id VARCHAR(36) NOT NULL,
    slug VARCHAR(180) NOT NULL,
    title VARCHAR(160) NOT NULL,
    excerpt VARCHAR(300) NOT NULL,
    body LONGTEXT NOT NULL,
    category VARCHAR(60) NOT NULL,
    cover_image_url VARCHAR(500) NULL,
    reading_minutes INT NOT NULL DEFAULT 1,
    status VARCHAR(20) NOT NULL,
    author_id VARCHAR(36) NOT NULL,
    published_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_articles_slug (slug),
    KEY idx_articles_feed (status, published_at),
    CONSTRAINT fk_articles_author FOREIGN KEY (author_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS newsletter_subscribers (
    id VARCHAR(36) NOT NULL,
    email VARCHAR(180) NOT NULL,
    status VARCHAR(20) NOT NULL,
    token VARCHAR(64) NOT NULL,
    source VARCHAR(60) NULL,
    confirmed_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_newsletter_email (email),
    UNIQUE KEY uk_newsletter_token (token)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS media_assets (
    id VARCHAR(36) NOT NULL,
    storage_key VARCHAR(255) NOT NULL,
    url VARCHAR(500) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    size_bytes BIGINT NOT NULL,
    owner_id VARCHAR(36) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_media_key (storage_key),
    KEY idx_media_owner (owner_id),
    CONSTRAINT fk_media_owner FOREIGN KEY (owner_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS moderation_logs (
    id VARCHAR(36) NOT NULL,
    event_id VARCHAR(36) NOT NULL,
    moderator_id VARCHAR(36) NOT NULL,
    action VARCHAR(20) NOT NULL,
    reason VARCHAR(500) NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_moderation_event (event_id),
    CONSTRAINT fk_moderation_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE CASCADE,
    CONSTRAINT fk_moderation_user FOREIGN KEY (moderator_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT IGNORE INTO categories (id, slug, name, color, sort_order, created_at, updated_at) VALUES
    ('10000000-0000-0000-0000-000000000001', 'musica', 'Música', '#c2410c', 0, NOW(6), NOW(6)),
    ('10000000-0000-0000-0000-000000000002', 'cultura', 'Cultura', '#7c3aed', 1, NOW(6), NOW(6)),
    ('10000000-0000-0000-0000-000000000003', 'gastronomia', 'Gastronomia', '#b45309', 2, NOW(6), NOW(6)),
    ('10000000-0000-0000-0000-000000000004', 'natureza', 'Natureza', '#15803d', 3, NOW(6), NOW(6)),
    ('10000000-0000-0000-0000-000000000005', 'esporte', 'Esporte', '#0369a1', 4, NOW(6), NOW(6)),
    ('10000000-0000-0000-0000-000000000006', 'familia', 'Família', '#be123c', 5, NOW(6), NOW(6));

INSERT IGNORE INTO accessibility_tags (id, slug, label, icon, sort_order, created_at, updated_at) VALUES
    ('20000000-0000-0000-0000-000000000001', 'cadeira-de-rodas', 'Acessível para cadeira de rodas', '♿', 0, NOW(6), NOW(6)),
    ('20000000-0000-0000-0000-000000000002', 'libras', 'Libras', '🤟', 1, NOW(6), NOW(6)),
    ('20000000-0000-0000-0000-000000000003', 'audiodescricao', 'Audiodescrição', '◉', 2, NOW(6), NOW(6)),
    ('20000000-0000-0000-0000-000000000004', 'pet-friendly', 'Pet friendly', '🐾', 3, NOW(6), NOW(6)),
    ('20000000-0000-0000-0000-000000000005', 'espaco-familia', 'Espaço família', '♡', 4, NOW(6), NOW(6));
