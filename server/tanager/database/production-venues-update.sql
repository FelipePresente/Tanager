-- Atualização segura de locais já publicados.
-- Use este script em produção quando o banco já existe e você NÃO quer
-- recriar tabelas nem reaplicar todos os dados iniciais.
-- Faça backup antes. O script não remove eventos nem usuários.

SET NAMES utf8mb4;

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

UPDATE events SET venue_id = @venue_macc WHERE slug = 'contacao-de-historias-no-museu' AND venue_id <> @venue_macc;
UPDATE events SET venue_id = @venue_centro_cultural_massaguacu WHERE slug = 'feira-de-artesanato-da-praia' AND venue_id <> @venue_centro_cultural_massaguacu;
UPDATE events SET venue_id = @venue_praia_capricornio WHERE slug = 'trilha-do-bonete-ao-amanhecer' AND venue_id <> @venue_praia_capricornio;
UPDATE events SET venue_id = @venue_orla_cocanha WHERE slug = 'corrida-da-orla' AND venue_id <> @venue_orla_cocanha;
UPDATE events SET venue_id = @venue_parque_serra_mar WHERE slug = 'domingo-em-familia-no-parque' AND venue_id <> @venue_parque_serra_mar;

COMMIT;
