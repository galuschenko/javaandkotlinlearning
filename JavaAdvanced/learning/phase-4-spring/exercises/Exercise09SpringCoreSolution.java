/**
 * РЕШЕНИЕ: Упражнение 9 — Spring Core
 */
public class Exercise09SpringCoreSolution {

    // ============================================
    // ЗАДАНИЕ 1: Ответы
    // ============================================
    // Класс A: тип = Field Injection (@Autowired на поле)
    //          проблема = поле private, нельзя сделать final, тяжело тестировать
    //          (нужна рефлексия чтобы подставить mock)
    //
    // Класс B: тип = Constructor Injection
    //          преимущество = поля final (immutability), явные зависимости,
    //          легко тестировать — просто передать mock в конструктор
    //
    // Класс C: тип = Setter Injection
    //          использовать когда = зависимость опциональна (@Autowired(required=false))


    // ============================================
    // ЗАДАНИЕ 2: GoodUserService
    // ============================================
    //
    // @Service
    // public class GoodUserService {
    //     private final UserRepository repo;
    //     private final PasswordEncoder encoder;
    //     private final EmailSender emailSender;
    //     private final Logger logger;
    //
    //     public GoodUserService(UserRepository repo,
    //                            PasswordEncoder encoder,
    //                            EmailSender emailSender,
    //                            Logger logger) {
    //         this.repo        = repo;
    //         this.encoder     = encoder;
    //         this.emailSender = emailSender;
    //         this.logger      = logger;
    //     }
    //
    //     public void createUser(String email, String password) {
    //         String hashed = encoder.encode(password);
    //         repo.save(new User(email, hashed));
    //         emailSender.send(email, "Welcome!");
    //         logger.info("User created: " + email);
    //     }
    // }
    //
    // Все зависимости регистрируются как бины:
    // @Repository — UserRepositoryImpl
    // @Bean — BCryptPasswordEncoder (из Spring Security)
    // @Service — SmtpEmailSender
    // и т.д.


    // ============================================
    // ЗАДАНИЕ 3: AppConfig с ObjectMapper
    // ============================================
    //
    // @Configuration
    // public class AppConfig {
    //
    //     @Bean
    //     public ObjectMapper objectMapper() {
    //         ObjectMapper mapper = new ObjectMapper();
    //         mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    //         mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
    //         mapper.registerModule(new JavaTimeModule());
    //         return mapper;
    //     }
    // }
    //
    // После этого ObjectMapper доступен через DI везде:
    // @Service
    // class MyService {
    //     public MyService(ObjectMapper mapper) { ... }  // Spring внедрит сам
    // }


    // ============================================
    // ЗАДАНИЕ 4: Баг со Scopes
    // ============================================
    // БАГ: singleton-бин ReportService создаётся ОДИН РАЗ.
    // При создании Spring внедряет ReportBuilder — тоже один раз.
    // Несмотря на @Scope("prototype") у ReportBuilder, он создастся
    // только при создании ReportService (= при старте приложения).
    // Все последующие вызовы generate() будут использовать ОДИН и тот же builder!
    //
    // РЕШЕНИЕ 1: ApplicationContext
    // @Component
    // @Scope("singleton")
    // class ReportService implements ApplicationContextAware {
    //     private ApplicationContext context;
    //
    //     @Override
    //     public void setApplicationContext(ApplicationContext ctx) { this.context = ctx; }
    //
    //     public Report generate(String type) {
    //         ReportBuilder builder = context.getBean(ReportBuilder.class); // новый каждый раз!
    //         return builder.build(type);
    //     }
    // }
    //
    // РЕШЕНИЕ 2: @Lookup (Spring переопределяет метод через CGLIB)
    // @Component
    // @Scope("singleton")
    // abstract class ReportService {
    //
    //     @Lookup
    //     protected abstract ReportBuilder getReportBuilder(); // Spring сам реализует
    //
    //     public Report generate(String type) {
    //         return getReportBuilder().build(type); // новый builder каждый раз
    //     }
    // }


    // ============================================
    // ЗАДАНИЕ 5: Порядок жизненного цикла
    // ============================================
    // При старте:
    //   1. A: Constructor     — Spring создаёт объект
    //   2. B: Setter injection — Spring внедряет зависимости
    //   3. C: PostConstruct   — Spring вызывает init-метод
    //
    // При остановке:
    //   4. D: PreDestroy      — Spring вызывает cleanup


    // ============================================
    // ЗАДАНИЕ 6: @Value
    // ============================================
    //
    // @Component
    // public class AppSettings {
    //
    //     @Value("${app.name}")
    //     private String name;
    //
    //     @Value("${app.version}")
    //     private String version;
    //
    //     @Value("${app.max-retries}")
    //     private int maxRetries;
    //
    //     @Value("${app.supported-formats}")
    //     private List<String> supportedFormats;
    //
    //     @Value("${app.debug}")
    //     private boolean debug;
    //
    //     @PostConstruct
    //     public void printSettings() {
    //         System.out.printf("App: %s v%s (debug=%b, retries=%d, formats=%s)%n",
    //             name, version, debug, maxRetries, supportedFormats);
    //     }
    // }
    //
    // Лучше через @ConfigurationProperties:
    // @ConfigurationProperties(prefix = "app")
    // @Component
    // public class AppSettings {
    //     private String name;
    //     private String version;
    //     private int maxRetries;
    //     private List<String> supportedFormats;
    //     private boolean debug;
    //     // getters + setters
    // }


    // ============================================
    // ЗАДАНИЕ 7: Profiles
    // ============================================
    //
    // @Component
    // @Profile("dev")
    // public class ConsoleNotificationSender implements NotificationSender {
    //     @Override
    //     public void send(String to, String message) {
    //         System.out.printf("[DEV] Notification to %s: %s%n", to, message);
    //     }
    // }
    //
    // @Component
    // @Profile("prod")
    // public class EmailNotificationSender implements NotificationSender {
    //
    //     private final JavaMailSender mailSender;
    //
    //     public EmailNotificationSender(JavaMailSender mailSender) {
    //         this.mailSender = mailSender;
    //     }
    //
    //     @Override
    //     public void send(String to, String message) {
    //         System.out.println("Sending email to: " + to);
    //         SimpleMailMessage mail = new SimpleMailMessage();
    //         mail.setTo(to);
    //         mail.setText(message);
    //         mailSender.send(mail);
    //     }
    // }
    //
    // Теперь в application-dev.properties: spring.profiles.active=dev
    //      в application-prod.properties:  spring.profiles.active=prod
    // Spring автоматически выберет нужную реализацию!

    interface NotificationSender {
        void send(String to, String message);
    }
}

