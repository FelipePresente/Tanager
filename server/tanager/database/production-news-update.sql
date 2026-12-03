SET NAMES utf8mb4;

START TRANSACTION;

INSERT INTO articles (
  id, slug, title, excerpt, body, category, cover_image_url,
  reading_minutes, status, author_id, published_at, created_at, updated_at
) VALUES
('70000000-0000-0000-0000-000000000001', 'noticias-musica-arte-orla-caraguatatuba', 'Caraguá recebe fim de semana de música e arte na orla', 'Programação gratuita reúne artistas locais, feira criativa e atividades para toda a família.', 'A orla de Caraguatatuba se prepara para um fim de semana dedicado à música, à arte e aos encontros na cidade. A programação reúne artistas locais, uma feira criativa e atividades pensadas para diferentes públicos.\n\nAlém dos shows, a agenda convida a conhecer espaços de cultura e comércio. É uma oportunidade de descobrir a cidade pelo fazer, pela conversa e pela circulação criativa.\n\nA entrada é gratuita nos eventos de alcance aberto. Consulte os horários e as condições de acesso de cada programação antes de sair de casa.', 'Cultura', 'https://images.unsplash.com/photo-1501386761578-eac5c94b800a?auto=format&fit=crop&w=900&q=80', 3, 'PUBLISHED', COALESCE((SELECT id FROM users WHERE role = 'ADMIN' ORDER BY created_at LIMIT 1), (SELECT id FROM users LIMIT 1)), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '09:00:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '09:00:00'), NOW(6)),
('70000000-0000-0000-0000-000000000002', 'noticias-comercio-local-primavera', 'Comércio local se prepara para a temporada de primavera', 'Novas parcerias aproximam visitantes de cafés, restaurantes e experiências do bairro.', 'O comércio de Caraguatatuba começa a preparar a temporada de primavera com novos horários, parcerias e opções de hospitalidade para quem visita a cidade.\n\nCafés, restaurantes e espaços de convivência preparam experiências que valorizam a identidade local. As combinações são especialmente interessantes para quem deseja conhecer os bairros e apoiar os negócios da região.\n\nA agenda do Tanager facilita a descoberta desses espaços e mostra quais eventos estão acontecendo por perto de cada região.', 'Cidade', 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=900&q=80', 4, 'PUBLISHED', COALESCE((SELECT id FROM users WHERE role = 'ADMIN' ORDER BY created_at LIMIT 1), (SELECT id FROM users LIMIT 1)), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '11:00:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '11:00:00'), NOW(6)),
('70000000-0000-0000-0000-000000000003', 'noticias-trilhas-guiadas-litoral', 'Trilhas guiadas valorizam paisagens e cuidado com a costa', 'Guias da região compartilham caminhos, histórias e boas práticas para explorar a cidade.', 'Caminhos pela faixa de dunas e as trilhas guiadas mantêm o olhar atento sobre a paisagem, a fauna e a história do litoral norte.\n\nOs passeios recebem pessoas interessadas em diferentes níveis de experiência e explicam como práticas simples ajudam a preservar essas áreas.\n\nAo final, os encontros reforçam que cada trilha pode ser apreciada com atenção, respeito e identidade local.', 'Natureza', 'https://images.unsplash.com/photo-1470770841072-f978cf4d019e?auto=format&fit=crop&w=900&q=80', 5, 'PUBLISHED', COALESCE((SELECT id FROM users WHERE role = 'ADMIN' ORDER BY created_at LIMIT 1), (SELECT id FROM users LIMIT 1)), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '08:30:00'), NOW(6)),
('70000000-0000-0000-0000-000000000004', 'noticias-agenda-caragua-proximos-dias', 'Veja o que fazer em Caraguá nos próximos dias', 'Nossa seleção reúne shows, cinema ao ar livre, gastronomia e passeios para todos os estilos.', 'A cidade tem programas para diferentes ritmos: música ao ar livre, sessões de cinema, encontros culturais e passeios pela natureza. A agenda de Caraguatatuba reúne essas opções em um só lugar.\n\nPara encontrar uma programação que combine com o seu momento, consulte os eventos por data, categoria e recursos de acessibilidade. Ao confirmar presença, você ajuda pequenos negócios locais.\n\nContinue acompanhando a agenda para descobrir novos lugares e histórias pelo litoral norte de São Paulo.', 'Agenda', 'https://images.unsplash.com/photo-1492684223066-81342ee5ff30?auto=format&fit=crop&w=900&q=80', 2, 'PUBLISHED', COALESCE((SELECT id FROM users WHERE role = 'ADMIN' ORDER BY created_at LIMIT 1), (SELECT id FROM users LIMIT 1)), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 7 DAY), '10:00:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 7 DAY), '10:00:00'), NOW(6))
ON DUPLICATE KEY UPDATE
  title = VALUES(title),
  excerpt = VALUES(excerpt),
  body = VALUES(body),
  category = VALUES(category),
  cover_image_url = VALUES(cover_image_url),
  reading_minutes = VALUES(reading_minutes),
  status = VALUES(status),
  author_id = VALUES(author_id),
  published_at = VALUES(published_at),
  updated_at = NOW(6);

COMMIT;

SELECT slug, title, category, published_at
FROM articles
WHERE id IN (
  '70000000-0000-0000-0000-000000000001',
  '70000000-0000-0000-0000-000000000002',
  '70000000-0000-0000-0000-000000000003',
  '70000000-0000-0000-0000-000000000004'
)
ORDER BY published_at DESC;
