/**
 * Упражнение 9: Spring Core — IoC, DI, Beans
 *
 * ИНСТРУКЦИЯ: Это концептуальное упражнение.
 * Ниже представлен "плохой" код без Spring и задачи по его рефакторингу.
 * Напиши исправленные версии в комментариях / отдельных классах.
 *
 * Для запуска Spring-кода создай Spring Boot проект на start.spring.io
 * с зависимостями: Spring Web, Spring Data JPA, H2
 */
public class Exercise09SpringCore {

    // ============================================
    // ЗАДАНИЕ 1: Определи тип DI
    // ============================================
    // Ниже три класса. Определи для каждого тип DI и его проблемы.

    // Класс A:
    static class NotificationServiceA {
        // @Autowired  ← что это за DI? Что с ним не так?
        private EmailSender emailSender;
        private SmsSender smsSender;
    }

    // Класс B:
    static class NotificationServiceB {
        private final EmailSender emailSender;
        private final SmsSender smsSender;

        // Что это за DI? Почему это лучше?
        public NotificationServiceB(EmailSender emailSender, SmsSender smsSender) {
            this.emailSender = emailSender;
            this.smsSender = smsSender;
        }
    }

    // Класс C:
    static class NotificationServiceC {
        private EmailSender emailSender;

        // Что это за DI? Когда использовать?
        // @Autowired(required = false)
        public void setEmailSender(EmailSender emailSender) {
            this.emailSender = emailSender;
        }
    }

    // TODO: Запиши ответы:
    // Класс A: тип = ___, проблема = ___
    // Класс B: тип = ___, преимущество = ___
    // Класс C: тип = ___, использовать когда = ___


    // ============================================
    // ЗАДАНИЕ 2: Рефакторинг — убери new()
    // ============================================
    // Этот код создаёт зависимости вручную. Перепиши с Spring DI.
    // (напиши как это должно выглядеть в комментарии)

    static class BadUserService {
        // ПЛОХО:
        private final UserRepository repo     = new UserRepositoryImpl();
        private final PasswordEncoder encoder = new BCryptPasswordEncoder();
        private final EmailSender emailSender = new SmtpEmailSender("smtp.gmail.com", 587);
        private final Logger logger           = new FileLogger("/var/log/app.log");

        public void createUser(String email, String password) {
            // ...
        }
    }

    // TODO: Напиши GoodUserService с правильным DI
    // (все зависимости через конструктор, без new)
    // Подсказка: добавь @Service, убери new(), используй final поля


    // ============================================
    // ЗАДАНИЕ 3: @Configuration + @Bean
    // ============================================
    // Нужно зарегистрировать ObjectMapper с кастомными настройками.
    // Класс ObjectMapper не твой — нельзя добавить @Component.

    // TODO: Создай класс AppConfig с аннотацией @Configuration
    //       Добавь @Bean метод objectMapper(), который создаёт ObjectMapper:
    //       - отключает FAIL_ON_UNKNOWN_PROPERTIES
    //       - включает WRITE_DATES_AS_TIMESTAMPS = false
    //       - регистрирует JavaTimeModule

    // Пример скелета:
    // @Configuration
    // public class AppConfig {
    //     @Bean
    //     public ObjectMapper objectMapper() {
    //         // TODO
    //     }
    // }


    // ============================================
    // ЗАДАНИЕ 4: Scopes — угадай баг
    // ============================================
    // Найди баг в этом коде и объясни почему он возникает

    // @Component
    // @Scope("singleton")
    // class ReportService {
    //     private final ReportBuilder builder; // @Scope("prototype") — новый для каждого отчёта
    //
    //     public ReportService(ReportBuilder builder) {
    //         this.builder = builder; // ← БАГ! Почему?
    //     }
    //
    //     public Report generate(String type) {
    //         return builder.build(type); // builder всегда один и тот же!
    //     }
    // }

    // TODO: Объясни почему это баг и как это исправить.
    // Подсказка: ApplicationContext.getBean() или @Lookup


    // ============================================
    // ЗАДАНИЕ 5: Жизненный цикл — порядок
    // ============================================
    // Что выведет этот код при старте Spring? Расставь вывод в правильном порядке.

    // @Service
    // class ConnectionPool {
    //     public ConnectionPool() {
    //         System.out.println("A: Constructor");
    //     }
    //
    //     @Autowired
    //     public void setDataSource(DataSource ds) {
    //         System.out.println("B: Setter injection");
    //     }
    //
    //     @PostConstruct
    //     public void init() {
    //         System.out.println("C: PostConstruct");
    //     }
    // }
    //
    // При остановке приложения:
    //     @PreDestroy
    //     public void cleanup() {
    //         System.out.println("D: PreDestroy");
    //     }

    // TODO: В каком порядке выведутся A, B, C, D?
    // Старт: ___, ___, ___
    // Остановка: ___


    // ============================================
    // ЗАДАНИЕ 6: @Value — прочитай конфиг
    // ============================================
    // Дан application.properties:
    //
    // app.name=MyApp
    // app.version=1.0.0
    // app.max-retries=3
    // app.supported-formats=PDF,CSV,XLSX
    // app.debug=false
    //
    // TODO: Создай класс AppSettings (@Component) и прочитай все эти значения
    // через @Value. Используй правильные типы (String, int, List<String>, boolean)


    // ============================================
    // ЗАДАНИЕ 7: Profiles
    // ============================================
    // Нужны две реализации NotificationSender:
    // - dev профиль: просто печатает в консоль
    // - prod профиль: отправляет настоящий email

    interface NotificationSender {
        void send(String to, String message);
    }

    // TODO: Создай два класса:
    // 1. ConsoleNotificationSender (@Profile("dev")) — выводит в System.out
    // 2. EmailNotificationSender (@Profile("prod")) — пишет "Sending email to: " + to

    // И создай @Configuration класс или используй @Component + @Profile напрямую


    // Заглушки (не менять)
    interface EmailSender { void send(String email, String msg); }
    interface SmsSender { void send(String phone, String msg); }
    interface UserRepository { }
    static class UserRepositoryImpl implements UserRepository { }
    static class BCryptPasswordEncoder { }
    static class SmtpEmailSender {
        SmtpEmailSender(String host, int port) {}
    }
    static class FileLogger { FileLogger(String path) {} }
}

