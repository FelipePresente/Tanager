INSERT INTO categories (id, slug, name, color, sort_order, created_at, updated_at) VALUES
    ('10000000-0000-0000-0000-000000000001', 'musica',      'Música',      '#c2410c', 0, NOW(6), NOW(6)),
    ('10000000-0000-0000-0000-000000000002', 'cultura',     'Cultura',     '#7c3aed', 1, NOW(6), NOW(6)),
    ('10000000-0000-0000-0000-000000000003', 'gastronomia', 'Gastronomia', '#b45309', 2, NOW(6), NOW(6)),
    ('10000000-0000-0000-0000-000000000004', 'natureza',    'Natureza',    '#15803d', 3, NOW(6), NOW(6)),
    ('10000000-0000-0000-0000-000000000005', 'esporte',     'Esporte',     '#0369a1', 4, NOW(6), NOW(6)),
    ('10000000-0000-0000-0000-000000000006', 'familia',     'Família',     '#be123c', 5, NOW(6), NOW(6))
AS novo
ON DUPLICATE KEY UPDATE name = novo.name, color = novo.color, sort_order = novo.sort_order;

INSERT INTO accessibility_tags (id, slug, label, icon, sort_order, created_at, updated_at) VALUES
    ('20000000-0000-0000-0000-000000000001', 'cadeira-de-rodas', 'Acessível para cadeira de rodas', '♿', 0, NOW(6), NOW(6)),
    ('20000000-0000-0000-0000-000000000002', 'libras',           'Libras',                          '🤟', 1, NOW(6), NOW(6)),
    ('20000000-0000-0000-0000-000000000003', 'audiodescricao',   'Audiodescrição',                  '◉', 2, NOW(6), NOW(6)),
    ('20000000-0000-0000-0000-000000000004', 'pet-friendly',     'Pet friendly',                    '🐾', 3, NOW(6), NOW(6)),
    ('20000000-0000-0000-0000-000000000005', 'espaco-familia',   'Espaço família',                  '♡', 4, NOW(6), NOW(6))
AS novo
ON DUPLICATE KEY UPDATE label = novo.label, icon = novo.icon, sort_order = novo.sort_order;
