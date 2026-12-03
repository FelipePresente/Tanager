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

-- Resolve IDs reais: o backend pode já ter criado as categorias com outros UUIDs.
SET @category_musica = (SELECT id FROM categories WHERE slug = 'musica');
SET @category_cultura = (SELECT id FROM categories WHERE slug = 'cultura');
SET @category_gastronomia = (SELECT id FROM categories WHERE slug = 'gastronomia');
SET @category_natureza = (SELECT id FROM categories WHERE slug = 'natureza');
SET @category_esporte = (SELECT id FROM categories WHERE slug = 'esporte');
SET @category_familia = (SELECT id FROM categories WHERE slug = 'familia');


INSERT IGNORE INTO accessibility_tags (id, slug, label, icon, sort_order, created_at, updated_at) VALUES
    ('20000000-0000-0000-0000-000000000001', 'cadeira-de-rodas', 'Acessível para cadeira de rodas', '♿', 0, NOW(6), NOW(6)),
    ('20000000-0000-0000-0000-000000000002', 'libras', 'Libras', '🤟', 1, NOW(6), NOW(6)),
    ('20000000-0000-0000-0000-000000000003', 'audiodescricao', 'Audiodescrição', '◉', 2, NOW(6), NOW(6)),
    ('20000000-0000-0000-0000-000000000004', 'pet-friendly', 'Pet friendly', '🐾', 3, NOW(6), NOW(6)),
    ('20000000-0000-0000-0000-000000000005', 'espaco-familia', 'Espaço família', '♡', 4, NOW(6), NOW(6));
-- Usuário padrão de demonstração e promotor responsável pelos eventos.
-- Senha de ambos: 123123123 (hash BCrypt compatível com o PasswordEncoder da API).
-- Resolve IDs reais das tags de acessibilidade.
SET @tag_cadeira_de_rodas = (SELECT id FROM accessibility_tags WHERE slug = 'cadeira-de-rodas');
SET @tag_libras = (SELECT id FROM accessibility_tags WHERE slug = 'libras');
SET @tag_audiodescricao = (SELECT id FROM accessibility_tags WHERE slug = 'audiodescricao');
SET @tag_pet_friendly = (SELECT id FROM accessibility_tags WHERE slug = 'pet-friendly');
SET @tag_espaco_familia = (SELECT id FROM accessibility_tags WHERE slug = 'espaco-familia');


INSERT IGNORE INTO users (id, email, name, password_hash, role, status, birth_date, avatar_url, created_at, updated_at) VALUES
    ('30000000-0000-0000-0000-000000000001', 'felipe.presente@outlook.com', 'Felipe Presente', '$2a$12$MY9XT1NeOonokhAo7Exzt.6sSHZWBVmxRGuPoIev6LAYOFj93KE5C', 'CONSUMER', 'ACTIVE', '1995-05-10', NULL, NOW(6), NOW(6)),
    ('30000000-0000-0000-0000-000000000002', 'mare.producoes@tanager.local', 'Maré Produções', '$2a$12$MY9XT1NeOonokhAo7Exzt.6sSHZWBVmxRGuPoIev6LAYOFj93KE5C', 'PROMOTER', 'ACTIVE', '1990-03-22', NULL, NOW(6), NOW(6));

-- Resolve IDs reais dos usuários semeados.
SET @user_promoter = (SELECT id FROM users WHERE email = 'mare.producoes@tanager.local');
SET @user_felipe = (SELECT id FROM users WHERE email = 'felipe.presente@outlook.com');


INSERT IGNORE INTO venues (id, name, address, neighborhood, latitude, longitude, created_at, updated_at) VALUES
    ('40000000-0000-0000-0000-000000000001', 'Praça da Cultura', 'Av. Dr. Arthur da Costa Filho, 25', 'Centro', -23.6243925, -45.4094234, NOW(6), NOW(6)),
    ('40000000-0000-0000-0000-000000000002', 'Praia do Centro', 'Av. da Praia, s/n', 'Centro', -23.6269985, -45.4114249, NOW(6), NOW(6)),
    ('40000000-0000-0000-0000-000000000003', 'Porto do Indaiá', 'Av. José Herculano, 1200', 'Indaiá', -23.6482, -45.4214, NOW(6), NOW(6)),
    ('40000000-0000-0000-0000-000000000004', 'Parque Estadual da Serra do Mar - Núcleo Caraguatatuba', 'Rua do Horto Florestal, 1200', 'Rio do Ouro', -23.5958626, -45.4289642, NOW(6), NOW(6)),
  ('40000000-0000-0000-0000-000000000005', 'Museu de Arte e Cultura de Caraguatatuba', 'Praça Dr. Cândido Mota, 72', 'Centro', -23.6224668, -45.4109876, NOW(6), NOW(6)),
  ('40000000-0000-0000-0000-000000000006', 'Praia do Capricórnio', 'Rua da Praia, s/n', 'Balneário Delfim Verde', -23.6128173, -45.3516701, NOW(6), NOW(6)),
  ('40000000-0000-0000-0000-000000000007', 'Centro Cultural Calixto Leandro', 'Rua Geraldo Alves do Nascimento, 42', 'Massaguaçu', -23.5742235, -45.3345618, NOW(6), NOW(6)),
  ('40000000-0000-0000-0000-000000000008', 'Orla da Praia da Cocanha', 'Av. Beira-Mar, s/n', 'Cocanha', -23.5766261, -45.3136063, NOW(6), NOW(6));

-- Nove eventos cadastrados. Três já aconteceram e compõem as lembranças do Felipe.
-- Resolve IDs reais dos locais semeados.
SET @venue_praca_cultura = (SELECT id FROM venues WHERE name = 'Praça da Cultura' LIMIT 1);
SET @venue_praia_centro = (SELECT id FROM venues WHERE name = 'Praia do Centro' LIMIT 1);
SET @venue_porto_indaia = (SELECT id FROM venues WHERE name = 'Porto do Indaiá' LIMIT 1);
SET @venue_parque_serra_mar = (SELECT id FROM venues WHERE name = 'Parque Estadual da Serra do Mar - Núcleo Caraguatatuba' LIMIT 1);
SET @venue_macc = (SELECT id FROM venues WHERE name = 'Museu de Arte e Cultura de Caraguatatuba' LIMIT 1);
SET @venue_praia_capricornio = (SELECT id FROM venues WHERE name = 'Praia do Capricórnio' LIMIT 1);
SET @venue_centro_cultural_massaguacu = (SELECT id FROM venues WHERE name = 'Centro Cultural Calixto Leandro' LIMIT 1);
SET @venue_orla_cocanha = (SELECT id FROM venues WHERE name = 'Orla da Praia da Cocanha' LIMIT 1);


INSERT IGNORE INTO events (id, slug, title, description, category_id, venue_id, starts_at, ends_at, price_type, price_cents, price_label, cover_image_url, organizer_name, created_by, status, rejection_reason, published_at, confirmed_count, views_count, deleted_at, version, created_at, updated_at) VALUES
    ('50000000-0000-0000-0000-000000000001', 'roda-de-samba-na-praia', 'Roda de Samba na Praia', 'Uma tarde de samba de raiz à beira-mar, com músicos da região e participação aberta de quem quiser cantar junto.', @category_musica, @venue_praia_centro, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL -7 DAY), '19:00:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL -7 DAY), '22:00:00'), 'FREE', NULL, 'Gratuito', 'https://images.pexels.com/photos/31043120/pexels-photo-31043120.jpeg?auto=compress&cs=tinysrgb&w=1200', 'Maré Produções', @user_promoter, 'APPROVED', NULL, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL -20 DAY), '10:00:00'), 1, 184, NULL, 0, NOW(6), NOW(6)),
    ('50000000-0000-0000-0000-000000000002', 'festival-gastronomico-do-centro', 'Festival Gastronômico do Centro', 'Restaurantes e cozinhas artesanais de Caraguatatuba reunidos em um dia de degustação, oficinas e música ao vivo.', @category_gastronomia, @venue_praca_cultura, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL -14 DAY), '11:00:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL -14 DAY), '18:00:00'), 'PAID', 2500, 'R$ 25,00', 'https://images.pexels.com/photos/20147044/pexels-photo-20147044.jpeg?auto=compress&cs=tinysrgb&w=1200', 'Maré Produções', @user_promoter, 'APPROVED', NULL, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL -30 DAY), '09:00:00'), 1, 236, NULL, 0, NOW(6), NOW(6)),
    ('50000000-0000-0000-0000-000000000003', 'contacao-de-historias-no-museu', 'Contação de Histórias no Museu', 'Uma manhã de histórias caiçaras contadas por mestres da cultura popular, com atividade especial para crianças.', @category_esporte, @venue_macc, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL -28 DAY), '15:00:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL -28 DAY), '16:30:00'), 'FREE', NULL, 'Gratuito', 'https://images.pexels.com/photos/21832916/pexels-photo-21832916.jpeg?auto=compress&cs=tinysrgb&w=1200', 'Maré Produções', @user_promoter, 'APPROVED', NULL, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL -40 DAY), '14:00:00'), 1, 117, NULL, 0, NOW(6), NOW(6)),
    ('50000000-0000-0000-0000-000000000004', 'festival-caicara-de-inverno', 'Festival Caiçara de Inverno', 'Música, dança e artesanato caiçara em uma noite para celebrar as tradições do litoral norte.', @category_cultura, @venue_praca_cultura, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 3 DAY), '19:00:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 3 DAY), '23:00:00'), 'DONATION', NULL, 'Contribuição livre', 'https://images.pexels.com/photos/9211866/pexels-photo-9211866.jpeg?auto=compress&cs=tinysrgb&w=1200', 'Maré Produções', @user_promoter, 'APPROVED', NULL, NOW(6), 0, 128, NULL, 0, NOW(6), NOW(6)),
    ('50000000-0000-0000-0000-000000000005', 'feira-de-artesanato-da-praia', 'Feira de Artesanato da Praia', 'Artesãos locais apresentam peças em madeira, cerâmica, tecelagem e outros trabalhos feitos à mão.', @category_cultura, @venue_centro_cultural_massaguacu, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 6 DAY), '10:00:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 6 DAY), '18:00:00'), 'FREE', NULL, 'Gratuito', 'https://images.pexels.com/photos/16063802/pexels-photo-16063802.jpeg?auto=compress&cs=tinysrgb&w=1200', 'Maré Produções', @user_promoter, 'APPROVED', NULL, NOW(6), 0, 96, NULL, 0, NOW(6), NOW(6)),
        ('50000000-0000-0000-0000-000000000007', 'trilha-do-bonete-ao-amanhecer', 'Trilha do Bonete ao Amanhecer', 'Caminhada guiada por trilha de mata atlântica com saída cedo e parada na praia ao nascer do sol.', @category_natureza, @venue_praia_capricornio, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 13 DAY), '05:30:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 13 DAY), '12:00:00'), 'FREE', NULL, 'Gratuito', 'https://images.pexels.com/photos/38917628/pexels-photo-38917628.jpeg?auto=compress&cs=tinysrgb&w=1200', 'Maré Produções', @user_promoter, 'APPROVED', NULL, NOW(6), 0, 211, NULL, 0, NOW(6), NOW(6)),
    ('50000000-0000-0000-0000-000000000008', 'corrida-da-orla', 'Corrida da Orla', 'Percurso de cinco quilômetros pela orla da cidade, com categorias para iniciantes e corredores experientes.', @category_esporte, @venue_orla_cocanha, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 18 DAY), '07:00:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 18 DAY), '10:00:00'), 'PAID', 3000, 'R$ 30,00', 'https://images.pexels.com/photos/2787846/pexels-photo-2787846.jpeg?auto=compress&cs=tinysrgb&w=1200', 'Maré Produções', @user_promoter, 'APPROVED', NULL, NOW(6), 0, 73, NULL, 0, NOW(6), NOW(6)),
    ('50000000-0000-0000-0000-000000000009', 'domingo-em-familia-no-parque', 'Domingo em Família no Parque', 'Oficinas, brincadeiras e piquenique coletivo para aproveitar o domingo ao ar livre com toda a família.', @category_familia, @venue_parque_serra_mar, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 24 DAY), '10:00:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 24 DAY), '17:00:00'), 'FREE', NULL, 'Gratuito', 'https://images.pexels.com/photos/38394483/pexels-photo-38394483.jpeg?auto=compress&cs=tinysrgb&w=1200', 'Maré Produções', @user_promoter, 'APPROVED', NULL, NOW(6), 0, 64, NULL, 0, NOW(6), NOW(6)),
    ('50000000-0000-0000-0000-000000000010', 'sarau-das-palavras', 'Sarau das Palavras', 'Noite de poesia e música autoral com microfone aberto para artistas da comunidade.', @category_musica, @venue_praca_cultura, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 30 DAY), '19:00:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 30 DAY), '21:00:00'), 'FREE', NULL, 'Gratuito', 'https://images.pexels.com/photos/15789096/pexels-photo-15789096.jpeg?auto=compress&cs=tinysrgb&w=1200', 'Maré Produções', @user_promoter, 'PENDING', NULL, NULL, 0, 0, NULL, 0, NOW(6), NOW(6));

INSERT IGNORE INTO event_accessibility_tags (event_id, tag_id) VALUES
    ('50000000-0000-0000-0000-000000000001', @tag_libras),
    ('50000000-0000-0000-0000-000000000001', @tag_espaco_familia),
    ('50000000-0000-0000-0000-000000000002', @tag_cadeira_de_rodas),
    ('50000000-0000-0000-0000-000000000002', @tag_espaco_familia),
    ('50000000-0000-0000-0000-000000000003', @tag_libras),
    ('50000000-0000-0000-0000-000000000003', @tag_audiodescricao),
    ('50000000-0000-0000-0000-000000000004', @tag_cadeira_de_rodas),
    ('50000000-0000-0000-0000-000000000004', @tag_pet_friendly),
    ('50000000-0000-0000-0000-000000000005', @tag_cadeira_de_rodas),
    ('50000000-0000-0000-0000-000000000005', @tag_pet_friendly),
    
    
    ('50000000-0000-0000-0000-000000000007', @tag_cadeira_de_rodas),
    ('50000000-0000-0000-0000-000000000008', @tag_cadeira_de_rodas),
    ('50000000-0000-0000-0000-000000000009', @tag_cadeira_de_rodas),
    ('50000000-0000-0000-0000-000000000009', @tag_espaco_familia),
    ('50000000-0000-0000-0000-000000000010', @tag_libras);

-- Três lembranças do usuário padrão.
INSERT IGNORE INTO attendances (id, event_id, user_id, created_at, updated_at) VALUES
    ('60000000-0000-0000-0000-000000000001', '50000000-0000-0000-0000-000000000001', @user_felipe, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL -8 DAY), '12:00:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL -8 DAY), '12:00:00')),
    ('60000000-0000-0000-0000-000000000002', '50000000-0000-0000-0000-000000000002', @user_felipe, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL -15 DAY), '12:00:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL -15 DAY), '12:00:00')),
    ('60000000-0000-0000-0000-000000000003', '50000000-0000-0000-0000-000000000003', @user_felipe, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL -29 DAY), '12:00:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL -29 DAY), '12:00:00'));

-- Origens antigas deixaram de existir; o histórico passa a contar como acesso direto.
UPDATE event_views SET source = 'DIRECT' WHERE source NOT IN ('DIRECT', 'SEARCH', 'MAP');