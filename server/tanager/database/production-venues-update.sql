SET NAMES utf8mb4;

USE railway;

START TRANSACTION;

INSERT INTO venues (id, name, address, neighborhood, latitude, longitude, created_at, updated_at) VALUES
('40000000-0000-0000-0000-000000000001', 'Praça da Cultura', 'Av. Dr. Arthur da Costa Filho, 25', 'Centro', -23.6243925, -45.4094234, NOW(6), NOW(6)),
('40000000-0000-0000-0000-000000000002', 'Praia do Centro', 'Av. da Praia, s/n', 'Centro', -23.6269985, -45.4114249, NOW(6), NOW(6)),
('40000000-0000-0000-0000-000000000003', 'Porto do Indaiá', 'Av. José Herculano, 1200', 'Indaiá', -23.6482, -45.4214, NOW(6), NOW(6)),
('40000000-0000-0000-0000-000000000004', 'Parque Estadual da Serra do Mar - Núcleo Caraguatatuba', 'Rua do Horto Florestal, 1200', 'Rio do Ouro', -23.5958626, -45.4289642, NOW(6), NOW(6)),
('40000000-0000-0000-0000-000000000005', 'Museu de Arte e Cultura de Caraguatatuba', 'Praça Dr. Cândido Mota, 72', 'Centro', -23.6224668, -45.4109876, NOW(6), NOW(6)),
('40000000-0000-0000-0000-000000000006', 'Praia do Capricórnio', 'Rua da Praia, s/n', 'Balneário Delfim Verde', -23.6128173, -45.3516701, NOW(6), NOW(6)),
('40000000-0000-0000-0000-000000000007', 'Centro Cultural Calixto Leandro', 'Rua Geraldo Alves do Nascimento, 42', 'Massaguaçu', -23.5742235, -45.3345618, NOW(6), NOW(6)),
('40000000-0000-0000-0000-000000000008', 'Orla da Praia da Cocanha', 'Av. Beira-Mar, s/n', 'Cocanha', -23.5766261, -45.3136063, NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE
  name = VALUES(name),
  address = VALUES(address),
  neighborhood = VALUES(neighborhood),
  latitude = VALUES(latitude),
  longitude = VALUES(longitude),
  updated_at = NOW(6);

SET @venue_praca_cultura = (SELECT id FROM venues WHERE id = '40000000-0000-0000-0000-000000000001' LIMIT 1);
SET @venue_praia_centro = (SELECT id FROM venues WHERE id = '40000000-0000-0000-0000-000000000002' LIMIT 1);
SET @venue_parque_serra_mar = (SELECT id FROM venues WHERE id = '40000000-0000-0000-0000-000000000004' LIMIT 1);
SET @venue_macc = (SELECT id FROM venues WHERE id = '40000000-0000-0000-0000-000000000005' LIMIT 1);
SET @venue_praia_capricornio = (SELECT id FROM venues WHERE id = '40000000-0000-0000-0000-000000000006' LIMIT 1);
SET @venue_centro_cultural_massaguacu = (SELECT id FROM venues WHERE id = '40000000-0000-0000-0000-000000000007' LIMIT 1);
SET @venue_orla_cocanha = (SELECT id FROM venues WHERE id = '40000000-0000-0000-0000-000000000008' LIMIT 1);

SET @category_id = (SELECT id FROM categories LIMIT 1);
SET @created_by = (SELECT id FROM users LIMIT 1);

INSERT INTO events (
  id, title, slug, description, venue_id, category_id, created_by,
  starts_at, ends_at, created_at, updated_at, published_at,
  status, price_type, price_label, organizer_name, confirmed_count,
  views_count, version, cover_image_url
) VALUES
('50000000-0000-0000-0000-000000000001', 'Contação de Histórias no Museu', 'contacao-de-historias-no-museu', 'Contação de histórias para toda a família no Museu de Arte e Cultura de Caraguatatuba.', @venue_macc, @category_id, @created_by, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 2 DAY), '15:00:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 2 DAY), '16:30:00'), NOW(6), NOW(6), NOW(6), 'APPROVED', 'FREE', 'Grátis', 'Prefeitura de Caraguatatuba', 0, 0, 1, 'https://images.pexels.com/photos/21832916/pexels-photo-21832916.jpeg?auto=compress&cs=tinysrgb&w=1200'),
('50000000-0000-0000-0000-000000000002', 'Feira de Artesanato da Praia', 'feira-de-artesanato-da-praia', 'Feira de artesanato local na beira da praia do Centro.', @venue_centro_cultural_massaguacu, @category_id, @created_by, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 5 DAY), '10:00:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 5 DAY), '18:00:00'), NOW(6), NOW(6), NOW(6), 'APPROVED', 'FREE', 'Grátis', 'Prefeitura de Caraguatatuba', 0, 0, 1, 'https://images.pexels.com/photos/16063802/pexels-photo-16063802.jpeg?auto=compress&cs=tinysrgb&w=1200'),
('50000000-0000-0000-0000-000000000003', 'Trilha do Bonete ao Amanhecer', 'trilha-do-bonete-ao-amanhecer', 'Trilha guiada até a Praia do Bonete saindo antes do nascer do sol.', @venue_praia_capricornio, @category_id, @created_by, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 9 DAY), '05:30:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 9 DAY), '12:00:00'), NOW(6), NOW(6), NOW(6), 'APPROVED', 'FREE', 'Grátis', 'Prefeitura de Caraguatatuba', 0, 0, 1, 'https://images.pexels.com/photos/36232944/pexels-photo-36232944.jpeg?auto=compress&cs=tinysrgb&w=1200'),
('50000000-0000-0000-0000-000000000004', 'Corrida da Orla', 'corrida-da-orla', 'Corrida de rua pela orla da Praia da Cocanha.', @venue_orla_cocanha, @category_id, @created_by, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 14 DAY), '07:00:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 14 DAY), '10:00:00'), NOW(6), NOW(6), NOW(6), 'APPROVED', 'FREE', 'Grátis', 'Prefeitura de Caraguatatuba', 0, 0, 1, 'https://images.pexels.com/photos/2787846/pexels-photo-2787846.jpeg?auto=compress&cs=tinysrgb&w=1200'),
('50000000-0000-0000-0000-000000000005', 'Domingo em Família no Parque', 'domingo-em-familia-no-parque', 'Atividades recreativas para famílias no Parque Estadual da Serra do Mar.', @venue_parque_serra_mar, @category_id, @created_by, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 20 DAY), '10:00:00'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 20 DAY), '17:00:00'), NOW(6), NOW(6), NOW(6), 'APPROVED', 'FREE', 'Grátis', 'Prefeitura de Caraguatatuba', 0, 0, 1, 'https://images.pexels.com/photos/38394483/pexels-photo-38394483.jpeg?auto=compress&cs=tinysrgb&w=1200')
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
 cover_image_url = VALUES(cover_image_url);

UPDATE events SET venue_id = @venue_macc, cover_image_url = 'https://images.pexels.com/photos/21832916/pexels-photo-21832916.jpeg?auto=compress&cs=tinysrgb&w=1200', starts_at = TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 2 DAY), '15:00:00'), ends_at = TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 2 DAY), '16:30:00') WHERE slug = 'contacao-de-historias-no-museu';
UPDATE events SET venue_id = @venue_centro_cultural_massaguacu, cover_image_url = 'https://images.pexels.com/photos/16063802/pexels-photo-16063802.jpeg?auto=compress&cs=tinysrgb&w=1200', starts_at = TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 5 DAY), '10:00:00'), ends_at = TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 5 DAY), '18:00:00') WHERE slug = 'feira-de-artesanato-da-praia';
UPDATE events SET venue_id = @venue_praia_capricornio, cover_image_url = 'https://images.pexels.com/photos/36232944/pexels-photo-36232944.jpeg?auto=compress&cs=tinysrgb&w=1200', starts_at = TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 9 DAY), '05:30:00'), ends_at = TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 9 DAY), '12:00:00') WHERE slug = 'trilha-do-bonete-ao-amanhecer';
UPDATE events SET venue_id = @venue_orla_cocanha, cover_image_url = 'https://images.pexels.com/photos/2787846/pexels-photo-2787846.jpeg?auto=compress&cs=tinysrgb&w=1200', starts_at = TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 14 DAY), '07:00:00'), ends_at = TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 14 DAY), '10:00:00') WHERE slug = 'corrida-da-orla';
UPDATE events SET venue_id = @venue_parque_serra_mar, cover_image_url = 'https://images.pexels.com/photos/38394483/pexels-photo-38394483.jpeg?auto=compress&cs=tinysrgb&w=1200', starts_at = TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 20 DAY), '10:00:00'), ends_at = TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 20 DAY), '17:00:00') WHERE slug = 'domingo-em-familia-no-parque';

COMMIT;
