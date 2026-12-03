SET NAMES utf8mb4;

SELECT DATABASE() AS banco_atual;

START TRANSACTION;

INSERT INTO events (
  id, title, slug, description, venue_id, category_id, created_by,
  starts_at, ends_at, created_at, updated_at, published_at,
  status, price_type, price_label, organizer_name, confirmed_count,
  views_count, version, cover_image_url
) VALUES
('50000000-0000-0000-0000-000000000011', 'Cine ao Ar Livre na Praça', 'cine-ao-ar-livre-na-praca', 'Uma noite de cinema sob as estrelas na Praça da Cultura, com pipoca, mantas e um clássico do cinema brasileiro projetado ao ar livre.', COALESCE((SELECT id FROM venues WHERE name = 'Praça da Cultura' LIMIT 1), (SELECT id FROM venues WHERE id = '40000000-0000-0000-0000-000000000001' LIMIT 1)), COALESCE((SELECT id FROM categories WHERE slug = 'cultura' LIMIT 1), (SELECT id FROM categories LIMIT 1)), COALESCE((SELECT id FROM users WHERE role = 'ADMIN' ORDER BY created_at LIMIT 1), (SELECT id FROM users WHERE email = 'felipe.presente@gmail.com' LIMIT 1), (SELECT id FROM users LIMIT 1)), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '19:30:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '21:30:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 30 DAY), '10:00:00'), NOW(6), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 25 DAY), '10:00:00'), 'APPROVED', 'FREE', 'Grátis', 'Cine Clube Caraguá', 1, 0, 1, 'https://images.pexels.com/photos/6521575/pexels-photo-6521575.jpeg?auto=compress&cs=tinysrgb&w=1200'),
('50000000-0000-0000-0000-000000000012', 'Oficina de Cerâmica Caiçara', 'oficina-de-ceramica-caicara', 'Uma tarde de aprendizado com barro e técnicas tradicionais caiçaras no Centro Cultural Calixto Leandro. Cada participante criou sua própria peça para levar para casa.', COALESCE((SELECT id FROM venues WHERE name = 'Centro Cultural Calixto Leandro' LIMIT 1), (SELECT id FROM venues WHERE id = '40000000-0000-0000-0000-000000000007' LIMIT 1)), COALESCE((SELECT id FROM categories WHERE slug = 'cultura' LIMIT 1), (SELECT id FROM categories LIMIT 1)), COALESCE((SELECT id FROM users WHERE role = 'ADMIN' ORDER BY created_at LIMIT 1), (SELECT id FROM users WHERE email = 'felipe.presente@gmail.com' LIMIT 1), (SELECT id FROM users LIMIT 1)), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 12 DAY), '14:00:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 12 DAY), '17:00:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 45 DAY), '10:00:00'), NOW(6), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 35 DAY), '10:00:00'), 'APPROVED', 'FREE', 'Grátis', 'Ateliê Barro Vivo', 1, 0, 1, 'https://images.pexels.com/photos/9736905/pexels-photo-9736905.jpeg?auto=compress&cs=tinysrgb&w=1200'),
('50000000-0000-0000-0000-000000000013', 'Caminhada na Praia do Centro', 'caminhada-na-praia-do-centro', 'Caminhada guiada pela orla da Praia do Centro ao nascer do sol, com conversa sobre a fauna, a maré e a história da ocupação caiçara da região.', COALESCE((SELECT id FROM venues WHERE name = 'Praia do Centro' LIMIT 1), (SELECT id FROM venues WHERE id = '40000000-0000-0000-0000-000000000002' LIMIT 1)), COALESCE((SELECT id FROM categories WHERE slug = 'natureza' LIMIT 1), (SELECT id FROM categories WHERE slug = 'cultura' LIMIT 1), (SELECT id FROM categories LIMIT 1)), COALESCE((SELECT id FROM users WHERE role = 'ADMIN' ORDER BY created_at LIMIT 1), (SELECT id FROM users WHERE email = 'felipe.presente@gmail.com' LIMIT 1), (SELECT id FROM users LIMIT 1)), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 20 DAY), '07:00:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 20 DAY), '09:30:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 55 DAY), '10:00:00'), NOW(6), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 48 DAY), '10:00:00'), 'APPROVED', 'FREE', 'Grátis', 'Caminhantes do Litoral', 1, 0, 1, 'https://images.pexels.com/photos/35555230/pexels-photo-35555230.jpeg?auto=compress&cs=tinysrgb&w=1200')
ON DUPLICATE KEY UPDATE
  title = VALUES(title),
  description = VALUES(description),
  venue_id = VALUES(venue_id),
  category_id = VALUES(category_id),
  starts_at = VALUES(starts_at),
  ends_at = VALUES(ends_at),
  updated_at = NOW(6),
  published_at = VALUES(published_at),
  status = VALUES(status),
  price_type = VALUES(price_type),
  price_label = VALUES(price_label),
  organizer_name = VALUES(organizer_name),
  confirmed_count = VALUES(confirmed_count),
  views_count = VALUES(views_count),
  version = VALUES(version),
  cover_image_url = VALUES(cover_image_url),
  deleted_at = NULL;

INSERT IGNORE INTO attendances (id, event_id, user_id, created_at, updated_at)
SELECT '60000000-0000-0000-0000-000000000011', '50000000-0000-0000-0000-000000000011', u.id, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '21:30:00'), NOW(6) FROM users u WHERE u.email = 'felipe.presente@gmail.com';
INSERT IGNORE INTO attendances (id, event_id, user_id, created_at, updated_at)
SELECT '60000000-0000-0000-0000-000000000012', '50000000-0000-0000-0000-000000000012', u.id, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 12 DAY), '17:00:00'), NOW(6) FROM users u WHERE u.email = 'felipe.presente@gmail.com';
INSERT IGNORE INTO attendances (id, event_id, user_id, created_at, updated_at)
SELECT '60000000-0000-0000-0000-000000000013', '50000000-0000-0000-0000-000000000013', u.id, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 20 DAY), '09:30:00'), NOW(6) FROM users u WHERE u.email = 'felipe.presente@gmail.com';

COMMIT;

SELECT e.slug, e.title, e.starts_at, a.id IS NOT NULL AS presenca
FROM events e
LEFT JOIN attendances a ON a.event_id = e.id AND a.user_id = (SELECT id FROM users WHERE email = 'felipe.presente@gmail.com' LIMIT 1)
WHERE e.id IN (
  '50000000-0000-0000-0000-000000000011',
  '50000000-0000-0000-0000-000000000012',
  '50000000-0000-0000-0000-000000000013'
)
ORDER BY e.starts_at DESC;
