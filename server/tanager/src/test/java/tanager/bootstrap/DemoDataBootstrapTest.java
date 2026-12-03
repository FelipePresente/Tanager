package tanager.bootstrap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import tanager.attendance.Attendance;
import tanager.attendance.AttendanceRepository;
import tanager.event.AccessibilityTag;
import tanager.event.AccessibilityTagRepository;
import tanager.event.Category;
import tanager.event.CategoryRepository;
import tanager.event.Event;
import tanager.event.EventRepository;
import tanager.event.Venue;
import tanager.event.VenueRepository;
import tanager.interaction.EventRating;
import tanager.interaction.EventRatingRepository;
import tanager.interaction.EventView;
import tanager.interaction.EventViewRepository;
import tanager.news.Article;
import tanager.news.ArticleRepository;
import tanager.shared.time.TimeProperties;
import tanager.user.User;
import tanager.user.UserRepository;

@ExtendWith(MockitoExtension.class)
class DemoDataBootstrapTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private AccessibilityTagRepository tagRepository;
    @Mock
    private VenueRepository venueRepository;
    @Mock
    private EventRepository eventRepository;
    @Mock
    private EventViewRepository eventViewRepository;
    @Mock
    private AttendanceRepository attendanceRepository;
    @Mock
    private EventRatingRepository eventRatingRepository;
    @Mock
    private ArticleRepository articleRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    private DemoDataBootstrap bootstrap;

    @BeforeEach
    void setUp() {
        DemoDataProperties properties = new DemoDataProperties();
        properties.setEnabled(true);
        properties.setPromoterPassword("Tanager@123");
        properties.setVisitorPassword("Tanager@123");

        List<Category> seededCategories = categories();
        List<AccessibilityTag> seededTags = tags();

        when(passwordEncoder.encode(any(String.class))).thenReturn("encoded-password");
        when(userRepository.findByEmail(any(String.class))).thenReturn(java.util.Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(categoryRepository.findAll()).thenReturn(seededCategories);
        when(tagRepository.findAll()).thenReturn(seededTags);
        when(venueRepository.findFirstByNameIgnoreCaseAndNeighborhoodIgnoreCase(any(String.class), any(String.class)))
                .thenReturn(java.util.Optional.empty());
        when(venueRepository.save(any(Venue.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(eventRepository.countIncludingDeleted()).thenReturn(0L);
        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(eventViewRepository.save(any(EventView.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(attendanceRepository.save(any(Attendance.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(eventRatingRepository.save(any(EventRating.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(articleRepository.count()).thenReturn(0L);
        when(articleRepository.save(any(Article.class))).thenAnswer(invocation -> invocation.getArgument(0));

        bootstrap = new DemoDataBootstrap(
                properties,
                new TimeProperties(),
                passwordEncoder,
                userRepository,
                categoryRepository,
                tagRepository,
                venueRepository,
                eventRepository,
                eventViewRepository,
                attendanceRepository,
                eventRatingRepository,
                articleRepository);
    }

    @Test
    void carregaConteudoInicialConsistenteComOBackend() {
        bootstrap.run(null);

        verify(eventRepository, times(11)).save(any(Event.class));
        verify(eventViewRepository, times(10)).save(any(EventView.class));
        verify(attendanceRepository, times(2)).save(any(Attendance.class));
        verify(eventRatingRepository, times(1)).save(any(EventRating.class));
        verify(articleRepository, times(4)).save(any(Article.class));
        verify(userRepository, times(2)).save(any(User.class));
    }

    private List<Category> categories() {
        List<Category> categories = new ArrayList<>();

        for (String slug : List.of("musica", "cultura", "gastronomia", "natureza", "esporte", "familia")) {
            Category category = mock(Category.class);
            when(category.getSlug()).thenReturn(slug);
            categories.add(category);
        }

        return categories;
    }

    private List<AccessibilityTag> tags() {
        List<AccessibilityTag> tags = new ArrayList<>();

        for (String slug : List.of(
                "cadeira-de-rodas",
                "libras",
                "audiodescricao",
                "pet-friendly",
                "espaco-familia")) {

            AccessibilityTag tag = mock(AccessibilityTag.class);
            when(tag.getSlug()).thenReturn(slug);
            tags.add(tag);
        }

        return tags;
    }
}
