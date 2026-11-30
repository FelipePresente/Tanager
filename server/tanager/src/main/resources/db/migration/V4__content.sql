CREATE TABLE articles (
    id              VARCHAR(36)  NOT NULL,
    slug            VARCHAR(180) NOT NULL,
    title           VARCHAR(160) NOT NULL,
    excerpt         VARCHAR(300) NOT NULL,
    body            TEXT         NOT NULL,
    category        VARCHAR(60)  NOT NULL,
    cover_image_url VARCHAR(500) NULL,
    reading_minutes INT          NOT NULL DEFAULT 1,
    status          VARCHAR(20)  NOT NULL,
    author_id       VARCHAR(36)  NOT NULL,
    published_at    DATETIME(6)  NULL,
    created_at      DATETIME(6)  NOT NULL,
    updated_at      DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_articles_slug (slug),
    KEY idx_articles_feed (status, published_at),
    CONSTRAINT fk_articles_author FOREIGN KEY (author_id) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE newsletter_subscribers (
    id             VARCHAR(36)  NOT NULL,
    email          VARCHAR(180) NOT NULL,
    status         VARCHAR(20)  NOT NULL,
    token          VARCHAR(64)  NOT NULL,
    source         VARCHAR(60)  NULL,
    confirmed_at   DATETIME(6)  NULL,
    created_at     DATETIME(6)  NOT NULL,
    updated_at     DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_newsletter_email (email),
    UNIQUE KEY uk_newsletter_token (token)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
