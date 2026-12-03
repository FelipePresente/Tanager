package tanager.bootstrap;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;
import tanager.attendance.Attendance;
import tanager.attendance.AttendanceRepository;
import tanager.event.AccessibilityTag;
import tanager.event.AccessibilityTagRepository;
import tanager.event.Category;
import tanager.event.CategoryRepository;
import tanager.event.Event;
import tanager.event.EventPartner;
import tanager.event.EventRepository;
import tanager.event.EventStatus;
import tanager.event.PriceType;
import tanager.event.Venue;
import tanager.event.VenueRepository;
import tanager.interaction.EventRating;
import tanager.interaction.EventRatingRepository;
import tanager.interaction.EventView;
import tanager.interaction.EventViewRepository;
import tanager.interaction.ViewSource;
import tanager.news.Article;
import tanager.news.ArticleRepository;
import tanager.news.ArticleStatus;
import tanager.shared.security.Role;
import tanager.shared.time.TimeProperties;
import tanager.user.User;
import tanager.user.UserRepository;
import tanager.user.UserStatus;

@Component
@Order(Ordered.LOWEST_PRECEDENCE)
@ConditionalOnProperty(prefix = "api.demo-data", name = "enabled", havingValue = "true")
@RequiredArgsConstructor
public class DemoDataBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataBootstrap.class);

    private final DemoDataProperties properties;
    private final TimeProperties timeProperties;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final AccessibilityTagRepository tagRepository;
    private final VenueRepository venueRepository;
    private final EventRepository eventRepository;
    private final EventViewRepository eventViewRepository;
    private final AttendanceRepository attendanceRepository;
    private final EventRatingRepository eventRatingRepository;
    private final ArticleRepository articleRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) {
        validateProperties();

        User promoter = upsertUser(
                properties.getPromoterEmail(),
                properties.getPromoterName(),
                properties.getPromoterPassword(),
                Role.PROMOTER,
                null);

        User visitor = upsertUser(
                properties.getVisitorEmail(),
                properties.getVisitorName(),
                properties.getVisitorPassword(),
                Role.CONSUMER,
                LocalDate.of(2000, 5, 10));

        List<Event> events = seedEvents(promoter, visitor);
        seedArticles(promoter);

        if (!events.isEmpty()) {
            log.info("Eventos, notícias e atividades de exemplo carregados.");
        }
    }

    private void validateProperties() {
        if (!StringUtils.hasText(properties.getPromoterPassword())
                || !StringUtils.hasText(properties.getVisitorPassword())) {
            throw new IllegalStateException(
                    "As senhas de demonstração precisam ser configuradas quando api.demo-data.enabled=true.");
        }
    }

    private User upsertUser(
            String email,
            String name,
            String password,
            Role role,
            LocalDate birthDate) {

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmail(normalizedEmail).orElse(null);

        if (user == null) {
            user = new User(normalizedEmail, name, passwordEncoder.encode(password), role);
        } else {
            user.setName(name);
            user.setPasswordHash(passwordEncoder.encode(password));
            user.setRole(role);
        }

        user.setStatus(UserStatus.ACTIVE);

        if (birthDate != null) {
            user.setBirthDate(birthDate);
        }

        return userRepository.save(user);
    }

    private List<Event> seedEvents(User promoter, User visitor) {
        if (eventRepository.countIncludingDeleted() > 0) {
            return List.of();
        }

        Map<String, Category> categories = new LinkedHashMap<>();
        categoryRepository.findAll().forEach(category -> categories.put(category.getSlug(), category));

        Map<String, AccessibilityTag> tags = new LinkedHashMap<>();
        tagRepository.findAll().forEach(tag -> tags.put(tag.getSlug(), tag));

        LocalDate today = LocalDate.now(timeProperties.getZone());
        Instant now = Instant.now();
        List<Event> seededEvents = new ArrayList<>();

        for (SeedEvent seed : EVENT_SEEDS) {
            Category category = requireSeedValue(categories, seed.categorySlug(), "categoria");
            Venue venue = venueRepository
                    .findFirstByNameIgnoreCaseAndNeighborhoodIgnoreCase(seed.venueName(), seed.neighborhood())
                    .orElseGet(() -> new Venue(
                            seed.venueName(),
                            seed.address(),
                            seed.neighborhood(),
                            seed.latitude(),
                            seed.longitude()));

            venue.relocate(seed.address(), seed.neighborhood(), seed.latitude(), seed.longitude());
            venueRepository.save(venue);

            Event event = new Event(seed.slug(), seed.title(), category, venue, promoter.getId());
            event.setDescription(seed.description());
            event.setStartsAt(instantAt(today, seed.dayOffset(), seed.startsAt()));
            event.setEndsAt(instantAt(today, seed.dayOffset(), seed.endsAt()));
            event.setPriceType(seed.priceType());
            event.setPriceCents(seed.priceType() == PriceType.PAID ? seed.priceCents() : null);
            event.setPriceLabel(seed.priceLabel());
            event.setCoverImageUrl(seed.coverImageUrl());
            event.setOrganizerName(seed.organizerName());
            event.setStatus(seed.status());
            event.setPublishedAt(seed.status() == EventStatus.APPROVED ? now.minus(1, ChronoUnit.DAYS) : null);
            event.setConfirmedCount(seed.confirmedCount());
            event.setViewsCount(seed.status() == EventStatus.APPROVED ? 1 : 0);
            event.setAccessibilityTags(new LinkedHashSet<>(seed.tagSlugs().stream()
                    .map(slug -> requireSeedValue(tags, slug, "tag de acessibilidade"))
                    .toList()));

            List<EventPartner> partners = new ArrayList<>();
            int sortOrder = 0;
            for (SeedPartner partner : seed.partners()) {
                partners.add(new EventPartner(
                        event,
                        partner.name(),
                        partner.category(),
                        partner.detail(),
                        partner.distance(),
                        sortOrder++));
            }
            event.replacePartners(partners);

            seededEvents.add(eventRepository.save(event));
        }

        seedAttendanceAndViews(seededEvents, visitor);
        return seededEvents;
    }

    private void seedAttendanceAndViews(List<Event> events, User visitor) {
        for (Event event : events) {
            if (event.getStatus() == EventStatus.APPROVED) {
                eventViewRepository.save(new EventView(
                        event.getId(),
                        visitor.getId(),
                        ViewSource.DIRECT,
                        UUID.nameUUIDFromBytes(("tanager-demo:" + event.getSlug()).getBytes(StandardCharsets.UTF_8)).toString(),
                        LocalDate.now(timeProperties.getZone())));
            }

            if (event.getConfirmedCount() > 0) {
                attendanceRepository.save(new Attendance(event.getId(), visitor.getId()));
            }

            if ("memoria-caicara".equals(event.getSlug())) {
                eventRatingRepository.save(new EventRating(event.getId(), visitor.getId(), 5, null));
            }
        }
    }

    private void seedArticles(User author) {
        if (articleRepository.count() > 0) {
            return;
        }

        Instant now = Instant.now();

        for (SeedArticle seed : ARTICLE_SEEDS) {
            Article article = new Article(seed.slug(), seed.title(), seed.body(), author.getId());
            article.setExcerpt(seed.excerpt());
            article.setCategory(seed.category());
            article.setCoverImageUrl(seed.coverImageUrl());
            article.setReadingMinutes(seed.readingMinutes());
            article.setStatus(ArticleStatus.PUBLISHED);
            article.setPublishedAt(now.minus(seed.daysAgo(), ChronoUnit.DAYS));

            articleRepository.save(article);
        }
    }

    private Instant instantAt(LocalDate today, int dayOffset, String time) {
        return ZonedDateTime.of(
                today.plusDays(dayOffset),
                LocalTime.parse(time),
                timeProperties.getZone())
                .toInstant();
    }

    private <T> T requireSeedValue(Map<String, T> values, String key, String type) {
        T value = values.get(key);

        if (value == null) {
            throw new IllegalStateException("Não foi encontrado o " + type + " de demonstração: " + key);
        }

        return value;
    }

    private record SeedEvent(
            String slug,
            String title,
            String description,
            String categorySlug,
            int dayOffset,
            String startsAt,
            String endsAt,
            String venueName,
            String address,
            String neighborhood,
            double latitude,
            double longitude,
            PriceType priceType,
            Integer priceCents,
            String priceLabel,
            String coverImageUrl,
            String organizerName,
            EventStatus status,
            List<String> tagSlugs,
            List<SeedPartner> partners,
            int confirmedCount) {
    }

    private record SeedPartner(String name, String category, String detail, String distance) {
    }

    private record SeedArticle(
            String slug,
            String title,
            String excerpt,
            String body,
            String category,
            String coverImageUrl,
            int readingMinutes,
            long daysAgo) {
    }

    private static List<String> tags(String... slugs) {
        return List.of(slugs);
    }

    private static List<SeedPartner> partners(SeedPartner... partners) {
        return List.of(partners);
    }

    private static final List<SeedEvent> EVENT_SEEDS = List.of(
            new SeedEvent(
                    "roda-cultura",
                    "Café com histórias na praça",
                    "Um encontro leve para ouvir histórias da cidade, conhecer artistas locais e conversar ao fim da tarde. Traga sua cadeira e venha como estiver.",
                    "cultura",
                    0,
                    "17:00",
                    "19:00",
                    "Praça Cândido Mota",
                    "Praça Cândido Mota, s/n",
                    "Centro",
                    -23.625,
                    -45.412,
                    PriceType.FREE,
                    null,
                    "Gratuito",
                    "https://images.unsplash.com/photo-1517457373958-b7bdd4587205?auto=format&fit=crop&w=1200&q=85",
                    "Coletivo Memórias de Caraguá",
                    EventStatus.APPROVED,
                    tags("cadeira-de-rodas", "libras", "espaco-familia"),
                    partners(new SeedPartner("Café Caiçara", "Café e lanches", "Café passado na hora", "120 m")),
                    0),
            new SeedEvent(
                    "festival-mar",
                    "Festival de Música à Beira-Mar",
                    "Uma tarde para celebrar a música caiçara e os novos sons da cidade. Artistas locais, feira criativa e pôr do sol de frente para o mar.",
                    "musica",
                    1,
                    "16:00",
                    "22:00",
                    "Praça da Cultura",
                    "Av. da Praia, 100",
                    "Centro",
                    -23.635,
                    -45.415,
                    PriceType.FREE,
                    null,
                    "Gratuito",
                    "https://images.unsplash.com/photo-1501386761578-eac5c94b800a?auto=format&fit=crop&w=1200&q=85",
                    "Fundacc",
                    EventStatus.APPROVED,
                    tags("cadeira-de-rodas", "libras", "pet-friendly", "espaco-familia"),
                    partners(
                            new SeedPartner("Café Caiçara", "Café e lanches", "10% de desconto com ingresso", "180 m"),
                            new SeedPartner("Peixaria do Porto", "Restaurante", "Culinária caiçara", "350 m")),
                    1),
            new SeedEvent(
                    "feira-artesanato",
                    "Feira de Artesanato Caiçara",
                    "Encontre peças feitas à mão por artistas da região, conheça histórias caiçaras e aproveite a praça em família.",
                    "cultura",
                    1,
                    "10:00",
                    "18:00",
                    "Praça Diógenes Ribeiro de Lima",
                    "Av. Dr. Arthur Costa Filho, 25",
                    "Centro",
                    -23.620,
                    -45.410,
                    PriceType.FREE,
                    null,
                    "Gratuito",
                    "https://images.unsplash.com/photo-1452860606245-08befc0ff44b?auto=format&fit=crop&w=1200&q=85",
                    "Associação de Artesãos",
                    EventStatus.APPROVED,
                    tags("cadeira-de-rodas", "pet-friendly", "espaco-familia"),
                    partners(new SeedPartner("Gelato da Praça", "Sorveteria", "Sabores da estação", "90 m")),
                    0),
            new SeedEvent(
                    "trilha-cocanha",
                    "Trilha guiada da Praia da Cocanha",
                    "Caminhada leve com guia local, paradas para observar a paisagem e uma conversa sobre a preservação da costa.",
                    "natureza",
                    3,
                    "07:30",
                    "11:30",
                    "Praia da Cocanha",
                    "Av. Ubatuba, acesso norte",
                    "Cocanha",
                    -23.660,
                    -45.390,
                    PriceType.PAID,
                    2000,
                    "R$ 20",
                    "https://images.unsplash.com/photo-1470770841072-f978cf4d019e?auto=format&fit=crop&w=1200&q=85",
                    "Caminhos de Caraguá",
                    EventStatus.APPROVED,
                    tags("pet-friendly"),
                    partners(new SeedPartner("Quiosque Maré Mansa", "Quiosque", "Café da manhã a partir das 7h", "240 m")),
                    0),
            new SeedEvent(
                    "cinema-praca",
                    "Cinema ao ar livre: Central do Brasil",
                    "Sessão gratuita sob as estrelas, com tela grande, fones para audiodescrição e espaço reservado para cadeiras de rodas.",
                    "cultura",
                    5,
                    "19:00",
                    "21:30",
                    "Mirante do Camaroeiro",
                    "Alameda dos Pescadores, 100",
                    "Camaroeiro",
                    -23.680,
                    -45.380,
                    PriceType.FREE,
                    null,
                    "Gratuito",
                    "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?auto=format&fit=crop&w=1200&q=85",
                    "Cine Club Caraguá",
                    EventStatus.APPROVED,
                    tags("cadeira-de-rodas", "audiodescricao", "espaco-familia"),
                    partners(new SeedPartner("Pipoca da Serra", "Alimentação", "Pipoca e bebidas", "Na praça")),
                    0),
            new SeedEvent(
                    "sabores-mar",
                    "Sabores do Mar — festival gastronômico",
                    "Receitas caiçaras, música e ingredientes frescos do litoral em um encontro feito para toda a família.",
                    "gastronomia",
                    7,
                    "12:00",
                    "20:00",
                    "Entreposto de Pesca",
                    "Av. Dr. Arthur Costa Filho, 681",
                    "Centro",
                    -23.622,
                    -45.408,
                    PriceType.FREE,
                    null,
                    "Entrada gratuita",
                    "https://images.unsplash.com/photo-1559339352-11d035aa65de?auto=format&fit=crop&w=1200&q=85",
                    "Coletivo Sabores Caiçaras",
                    EventStatus.APPROVED,
                    tags("cadeira-de-rodas", "libras", "pet-friendly", "espaco-familia"),
                    partners(
                            new SeedPartner("Empório Caiçara", "Mercado local", "Produtos artesanais", "220 m"),
                            new SeedPartner("Café Caiçara", "Café e lanches", "Aberto até 21h", "450 m")),
                    0),
            new SeedEvent(
                    "corrida-orla",
                    "Corrida e caminhada pela orla",
                    "Percursos de 3 km e 6 km para correr ou caminhar no seu ritmo, com hidratação e vista para o mar.",
                    "esporte",
                    9,
                    "06:30",
                    "09:00",
                    "Praça de Eventos",
                    "Av. da Praia, 200",
                    "Centro",
                    -23.632,
                    -45.413,
                    PriceType.PAID,
                    1500,
                    "R$ 15",
                    "https://images.unsplash.com/photo-1476480862126-209bfaa8edc8?auto=format&fit=crop&w=1200&q=85",
                    "Corre Caraguá",
                    EventStatus.APPROVED,
                    tags("cadeira-de-rodas", "pet-friendly"),
                    partners(new SeedPartner("Açaí da Praia", "Alimentação", "Desconto para participantes", "130 m")),
                    0),
            new SeedEvent(
                    "som-na-praca",
                    "Som na Praça: novos talentos",
                    "Artistas independentes sobem ao palco em uma noite aberta, diversa e gratuita no coração da cidade.",
                    "musica",
                    12,
                    "18:00",
                    "21:00",
                    "Praça Cândido Mota",
                    "Praça Cândido Mota, s/n",
                    "Centro",
                    -23.625,
                    -45.412,
                    PriceType.FREE,
                    null,
                    "Gratuito",
                    "https://images.unsplash.com/photo-1459749411175-04bf5292ceea?auto=format&fit=crop&w=1200&q=85",
                    "Fundacc",
                    EventStatus.APPROVED,
                    tags("cadeira-de-rodas", "libras", "pet-friendly"),
                    partners(new SeedPartner("Lanche do Coreto", "Alimentação", "Lanches e sucos naturais", "80 m")),
                    0),
            new SeedEvent(
                    "festa-criancas",
                    "Manhã de brincadeiras na praia",
                    "Brincadeiras, oficina de pipa e atividades ao ar livre para crianças e suas famílias.",
                    "familia",
                    16,
                    "09:00",
                    "12:00",
                    "Praia do Indaiá",
                    "Av. Geraldo Nogueira da Silva",
                    "Indaiá",
                    -23.650,
                    -45.400,
                    PriceType.FREE,
                    null,
                    "Gratuito",
                    "https://images.unsplash.com/photo-1478131143081-80f7f84ca84d?auto=format&fit=crop&w=1200&q=85",
                    "Brinca Caraguá",
                    EventStatus.APPROVED,
                    tags("cadeira-de-rodas", "pet-friendly", "espaco-familia"),
                    partners(new SeedPartner("Quiosque do Indaiá", "Quiosque", "Banheiros e trocador", "120 m")),
                    0),
            new SeedEvent(
                    "memoria-caicara",
                    "Encontro de Memória Caiçara",
                    "Roda de conversa e exposição sobre histórias, ofícios e modos de vida caiçaras.",
                    "cultura",
                    -18,
                    "15:00",
                    "18:00",
                    "Museu de Arte e Cultura",
                    "Praça Dr. Cândido Mota, 72",
                    "Centro",
                    -23.626,
                    -45.411,
                    PriceType.FREE,
                    null,
                    "Gratuito",
                    "https://images.unsplash.com/photo-1577083552431-6e5fd01aa342?auto=format&fit=crop&w=1200&q=85",
                    "Museu de Arte e Cultura",
                    EventStatus.APPROVED,
                    tags("cadeira-de-rodas", "libras", "espaco-familia"),
                    List.of(),
                    1),
            new SeedEvent(
                    "show-pend",
                    "Ensaio aberto: Banda Horizonte",
                    "Uma noite de música ao vivo com artistas locais.",
                    "musica",
                    20,
                    "20:00",
                    "23:00",
                    "Espaço Cultural",
                    "Rua Santa Cruz, 396",
                    "Centro",
                    -23.623,
                    -45.414,
                    PriceType.PAID,
                    1000,
                    "R$ 10",
                    "https://images.unsplash.com/photo-1516280440614-37939bbacd81?auto=format&fit=crop&w=1200&q=85",
                    "Banda Horizonte",
                    EventStatus.PENDING,
                    tags("pet-friendly"),
                    List.of(),
                    0));

    private static final List<SeedArticle> ARTICLE_SEEDS = List.of(
            new SeedArticle(
                    "fim-de-semana-de-musica-e-arte-na-orla",
                    "Caraguá recebe fim de semana de música e arte na orla",
                    "Programação gratuita reúne artistas locais, feira criativa e atividades para toda a família.",
                    """
                    A orla de Caraguatatuba se prepara para um fim de semana dedicado à música, à arte e aos encontros na cidade. A programação reúne artistas locais, uma feira criativa e atividades pensadas para diferentes públicos.

                    Além dos shows, a agenda convida a conhecer espaços de cultura e comércio. É uma oportunidade de descobrir a cidade pelo fazer, pela conversa e pela circulação criativa.

                    A entrada é gratuita nos eventos de alcance aberto. Consulte os horários e as condições de acesso de cada programação antes de sair de casa.
                    """,
                    "Cultura",
                    "https://images.unsplash.com/photo-1501386761578-eac5c94b800a?auto=format&fit=crop&w=900&q=80",
                    3,
                    2),
            new SeedArticle(
                    "comercio-local-se-prepara-para-a-temporada-de-primavera",
                    "Comércio local se prepara para a temporada de primavera",
                    "Novas parcerias aproximam visitantes de cafés, restaurantes e experiências do bairro.",
                    """
                    O comércio de Caraguatatuba começa a preparar a temporada de primavera com novos horários, alianças e opções de hospitalidade para quem visita a cidade.

                    Cafés, restaurantes e espaços de convivência preparam experiências que valorizam a identidade local. As combinações são especialmente interessantes para quem deseja conhecer os bairros e apoiar os negócios da região.

                    A agenda do Tanager facilita a descoberta desses espaços e mostra quais eventos estão acontecendo por perto de cada região.
                    """,
                    "Cidade",
                    "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=900&q=80",
                    4,
                    4),
            new SeedArticle(
                    "trilhas-guiadas-valorizam-paisagens-e-cuidado-com-a-costa",
                    "Trilhas guiadas valorizam paisagens e cuidado com a costa",
                    "Guias da região compartilham caminhos, histórias e boas práticas para explorar a cidade.",
                    """
                    Caminhos pela faixa de dunas e as trilhas guiadas mantêm o olhar atento sobre a paisagem, a fauna e a história do litoral norte.

                    Os passeios recebem pessoas interessadas em diferentes níveis de experiência e explicam como práticas simples ajudam a preservar essas áreas.

                    Ao final, os encontros reforçam que cada trilha pode ser apreciada com atenção, respeito e identidade local.
                    """,
                    "Natureza",
                    "https://images.unsplash.com/photo-1470770841072-f978cf4d019e?auto=format&fit=crop&w=900&q=80",
                    5,
                    6),
            new SeedArticle(
                    "veja-o-que-fazer-em-caragua-nos-proximos-dias",
                    "Veja o que fazer em Caraguá nos próximos dias",
                    "Nossa seleção reúne shows, cinema ao ar livre, gastronomia e passeios para todos os estilos.",
                    """
                    A cidade tem programas para diferentes ritmos: música ao ar livre, sessões de cinema, encontros culturais e passeios pela natureza. A agenda de Caraguatatuba reúne essas opções em um só lugar.

                    Para encontrar uma programação que combine com o seu momento, consulte os eventos por data, categoria e recursos de acessibilidade. Ao confirmar presença, você ajuda pequenos negócios locais.

                    Continue acompanhando a agenda para descobrir novos lugares e histórias pelo litoral norte de São Paulo.
                    """,
                    "Agenda",
                    "https://images.unsplash.com/photo-1492684223066-81342ee5ff30?auto=format&fit=crop&w=900&q=80",
                    2,
                    8));
}
