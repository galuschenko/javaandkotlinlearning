# Урок 3: SOLID — 5 принципов хорошего кода

## 🎯 Цель урока
Понять SOLID так, чтобы можно было объяснить даже бабушке. С реальными примерами и антипаттернами.

---

## 🤔 Что такое SOLID и зачем это нужно?

Представь: ты уходишь в отпуск на 2 недели. Коллега берёт твой код, добавляет одну маленькую фичу — и ломает три другие несвязанных вещи. Все в панике. Это называется **хрупкий код** (fragile code).

Или другая ситуация: нужно покрыть код тестами, но оказывается, что класс создаёт соединение с БД прямо в конструкторе. Тест невозможен без реальной базы. Это называется **жёсткосвязанный код** (tightly coupled).

SOLID — это 5 принципов проектирования, которые решают эти проблемы системно:
- **Лёгким для чтения** — любой разработчик команды поймёт что происходит
- **Лёгким для изменения** — новая фича не ломает старое
- **Лёгким для тестирования** — каждую часть можно проверить изолированно
- **Лёгким для расширения** — новый функционал добавляется, а не переписывается

Каждая буква — один принцип. Разберём все пять с реальными последствиями нарушений.

---

## 📌 S — Single Responsibility Principle (Принцип единственной ответственности)

> **"У класса должна быть одна причина для изменения."**

Проще говоря: **один класс — одна работа.**

### 🤔 Почему это важно?
Если класс отвечает за 5 разных вещей — при изменении любой из них ты рискуешь сломать остальные четыре. Кроме того, такой класс невозможно протестировать: тест на валидацию тянет за собой БД и SMTP-сервер.

### ❌ Плохо — класс делает всё сам:
```java
public class UserService {
    public void createUser(String name, String email) {
        // 1. Валидация
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Bad email");
        }
        // 2. Сохранение в БД
        String sql = "INSERT INTO users VALUES (?, ?)";
        // ... jdbc code ...

        // 3. Отправка email
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        // ... java mail code ...

        // 4. Логирование
        System.out.println("User created: " + name);
    }
}
```
**Проблема:** Если изменилась логика email-рассылки — тебе нужно лезть в UserService. Если изменилась БД — снова в UserService. Четыре причины для изменения в одном классе — это нарушение SRP.

### ✅ Хорошо — разделяем ответственности:
```java
// Каждый класс делает ОДНО
public class UserValidator {
    public void validate(String name, String email) {
        if (email == null || !email.contains("@"))
            throw new IllegalArgumentException("Bad email");
    }
}

public class UserRepository {
    public void save(User user) {
        // только работа с БД
    }
}

public class EmailService {
    public void sendWelcome(String email) {
        // только отправка email
    }
}

public class UserService {
    private final UserValidator validator;
    private final UserRepository repository;
    private final EmailService emailService;

    public void createUser(String name, String email) {
        validator.validate(name, email);
        repository.save(new User(name, email));
        emailService.sendWelcome(email);
    }
}
```
Теперь если изменится логика email — меняем только `EmailService`. Всё чисто!

### Признаки нарушения SRP:
- Класс импортирует и использует более 5-7 несвязанных библиотек
- Любое изменение требований затрагивает один и тот же класс по разным причинам
- Юнит-тест требует поднять БД или HTTP-сервер

---

## 📌 O — Open/Closed Principle (Принцип открытости/закрытости)

> **"Классы должны быть открыты для расширения, но закрыты для модификации."**

Проще говоря: **добавляй новое, не трогая старое.**

### 🤔 Почему это важно?
Представь: ты написал `DiscountCalculator`, он прошёл code review, покрыт тестами, работает в production. Приходит новый тип клиента — и тебе надо лезть в уже проверенный класс, добавлять ветку. Ты СНОВА рискуешь сломать то, что уже работало. OCP говорит: не трогай работающий код, расширяй его.

### Аналогия из жизни 🔌
Розетка закрыта для модификации (нельзя менять её внутренности), но открыта для расширения — ты можешь воткнуть любую вилку.

### ❌ Плохо — каждый новый тип требует изменения существующего кода:
```java
public class DiscountCalculator {
    public double calculate(Order order, String customerType) {
        if (customerType.equals("REGULAR")) {
            return order.getTotal() * 0.05;
        } else if (customerType.equals("VIP")) {
            return order.getTotal() * 0.15;
        } else if (customerType.equals("EMPLOYEE")) {  // добавили новый тип — меняем класс!
            return order.getTotal() * 0.30;
        }
        return 0;
    }
}
```

### ✅ Хорошо — расширяем через новые классы:
```java
// Контракт — закрыт для изменений
public interface DiscountStrategy {
    double calculate(Order order);
}

// Реализации — можно добавлять сколько угодно, не трогая остальное
public class RegularDiscount implements DiscountStrategy {
    public double calculate(Order order) { return order.getTotal() * 0.05; }
}

public class VipDiscount implements DiscountStrategy {
    public double calculate(Order order) { return order.getTotal() * 0.15; }
}

// Новый тип? Просто добавляем новый класс — никого не трогаем!
public class EmployeeDiscount implements DiscountStrategy {
    public double calculate(Order order) { return order.getTotal() * 0.30; }
}

public class DiscountCalculator {
    public double calculate(Order order, DiscountStrategy strategy) {
        return strategy.calculate(order); // не знает о конкретных стратегиях!
    }
}
```

---

## 📌 L — Liskov Substitution Principle (Принцип подстановки Лисков)

> **"Объект дочернего класса должен полностью заменять объект родительского класса."**

Проще говоря: **если используешь наследование — наследник должен вести себя как родитель, без сюрпризов.**

### Аналогия 🦆
Если что-то крякает как утка и выглядит как утка — это утка. Но если оно крякает как утка, а при попытке заставить плыть — взрывается, это НЕ утка.

### ❌ Классический пример нарушения — Прямоугольник и Квадрат:
```java
public class Rectangle {
    protected int width;
    protected int height;

    public void setWidth(int width)   { this.width = width; }
    public void setHeight(int height) { this.height = height; }
    public int area() { return width * height; }
}

// Квадрат — частный случай прямоугольника? Математически да. В коде — НЕТ!
public class Square extends Rectangle {
    @Override
    public void setWidth(int width) {
        this.width = width;
        this.height = width; // стороны всегда равны!
    }

    @Override
    public void setHeight(int height) {
        this.width = height;
        this.height = height;
    }
}

// Это код, который работает с Rectangle:
Rectangle rect = new Square(); // подставляем Square вместо Rectangle
rect.setWidth(5);
rect.setHeight(3);
System.out.println(rect.area()); // Ожидаем 15, получаем 9 — СЮРПРИЗ! 🤯
```

### ✅ Правильное решение:
```java
// Если наследование ломает логику — не используй наследование
public interface Shape {
    int area();
}

public class Rectangle implements Shape {
    private final int width;
    private final int height;
    public Rectangle(int width, int height) { this.width = width; this.height = height; }
    public int area() { return width * height; }
}

public class Square implements Shape {
    private final int side;
    public Square(int side) { this.side = side; }
    public int area() { return side * side; }
}

// Теперь обе фигуры реализуют Shape честно, без сюрпризов
```

### 🤔 Почему это важно?
Если нарушить LSP, код работает для одних объектов и таинственно ломается для других. Разработчик пишет `Shape shape = ...` и обоснованно ожидает, что `shape.area()` работает. Но если кто-то создал `Shape`, который бросает `UnsupportedOperationException` — весь код вокруг него может упасть. LSP — это договор: "я обещаю вести себя как родитель".

### Признаки нарушения LSP:
- В переопределённом методе есть `throw new UnsupportedOperationException()`
- Метод переопределён как пустой (`void doX() {}`) чтобы "отключить" функцию
- Есть проверки `instanceof` перед вызовом методов: `if (shape instanceof Square)`
- Тесты работают для родительского класса, но падают для дочернего

---

## 📌 I — Interface Segregation Principle (Принцип разделения интерфейсов)

> **"Клиент не должен зависеть от методов, которые он не использует."**

Проще говоря: **много маленьких интерфейсов лучше, чем один большой.**

### 🤔 Почему это важно?
Представь: ты пишешь `Robot`, который только работает. Но интерфейс `Worker` требует реализовать `eat()` и `sleep()`. Что ты напишешь? `throw new UnsupportedOperationException()`. Это LSP нарушение! Плюс: если кто-то добавит в `Worker` новый метод `takeVacation()` — тебе придётся менять `Robot`, хотя роботы в отпуск не ходят.

### Аналогия 🔧
Лучше иметь отдельные инструменты (молоток, отвёртка, пила), чем один швейцарский нож, которым неудобно делать всё.

### ❌ Плохо — "толстый" интерфейс:
```java
public interface Worker {
    void work();
    void eat();
    void sleep();
}

// Робот не ест и не спит, но вынужден реализовывать эти методы!
public class Robot implements Worker {
    public void work() { System.out.println("Beep boop, working..."); }
    public void eat()  { throw new UnsupportedOperationException("Robots don't eat!"); }
    public void sleep(){ throw new UnsupportedOperationException("Robots don't sleep!"); }
}
```

### ✅ Хорошо — разделяем интерфейсы:
```java
public interface Workable {
    void work();
}

public interface Eatable {
    void eat();
}

public interface Sleepable {
    void sleep();
}

// Человек реализует всё
public class Human implements Workable, Eatable, Sleepable {
    public void work()  { System.out.println("Working..."); }
    public void eat()   { System.out.println("Eating..."); }
    public void sleep() { System.out.println("Sleeping..."); }
}

// Робот реализует только то, что умеет
public class Robot implements Workable {
    public void work() { System.out.println("Beep boop, working..."); }
}
```

### Признаки нарушения ISP:
- Интерфейс содержит 10+ методов и реализуется многими классами
- В реализациях часто встречается `throw new UnsupportedOperationException()`
- Класс реализует интерфейс, но половина методов возвращает `null` или пустое значение
- Добавление метода в интерфейс заставляет менять 20 реализующих классов

---

## 📌 D — Dependency Inversion Principle (Принцип инверсии зависимостей)

> **"Зависи от абстракций, не от конкретных реализаций."**

Проще говоря: **высокоуровневый код не должен знать детали низкоуровневого.**

### 🤔 Почему это важно?
Если `OrderService` создаёт `new MySqlRepository()` внутри себя — он **намертво** привязан к MySQL. Захотел перейти на PostgreSQL? Меняй `OrderService`. Хочешь протестировать без БД? Не можешь — класс сам создаёт соединение. DIP говорит: **высокоуровневая логика не должна знать, откуда берутся данные** — это детали, которые можно подменить.

Именно DIP лежит в основе **Spring IoC** — Spring сам создаёт зависимости и "вставляет" их в твои классы (`@Autowired`).

### Аналогия 💡
Выключатель света не знает, какая именно лампочка к нему подключена — LED, накаливания или неоновая. Он работает с абстракцией «лампочка».

### ❌ Плохо — прямая зависимость от реализации:
```java
public class OrderService {
    // OrderService жёстко привязан к MySqlOrderRepository!
    private MySqlOrderRepository repository = new MySqlOrderRepository();

    public void placeOrder(Order order) {
        repository.save(order);
    }
}

// Если захочешь перейти на PostgreSQL или добавить кэш — придётся менять OrderService!
```

### ✅ Хорошо — зависим от интерфейса:
```java
// Абстракция
public interface OrderRepository {
    void save(Order order);
    Optional<Order> findById(long id);
}

// Конкретные реализации — их может быть сколько угодно
public class MySqlOrderRepository implements OrderRepository {
    public void save(Order order) { /* MySQL code */ }
    public Optional<Order> findById(long id) { /* MySQL code */ return Optional.empty(); }
}

public class InMemoryOrderRepository implements OrderRepository {
    private Map<Long, Order> storage = new HashMap<>();
    public void save(Order order) { storage.put(order.getId(), order); }
    public Optional<Order> findById(long id) { return Optional.ofNullable(storage.get(id)); }
}

// OrderService знает только об интерфейсе!
public class OrderService {
    private final OrderRepository repository; // интерфейс, не реализация

    // Dependency Injection через конструктор
    public OrderService(OrderRepository repository) {
        this.repository = repository;
    }

    public void placeOrder(Order order) {
        repository.save(order);
    }
}

// Подставляем нужную реализацию снаружи
OrderService service = new OrderService(new MySqlOrderRepository());
// Или для тестов:
OrderService testService = new OrderService(new InMemoryOrderRepository()); // быстро, без БД!
```

### Признаки нарушения DIP:
- В коде есть `new ConcreteClass()` внутри другого сервиса/класса
- Поле типа — конкретный класс (`private MySqlRepository repo`), а не интерфейс
- Невозможно написать тест без запуска реальной БД / внешнего сервиса
- Чтобы сменить реализацию — нужно менять 10 мест в коде

---

## 🎓 SOLID в одной таблице

| Принцип | Кратко | Ключевой вопрос |
|---------|--------|-----------------|
| **S**ingle Responsibility | Один класс — одна задача | "Почему этот класс изменится?" |
| **O**pen/Closed | Открыт для расширения, закрыт для изменений | "Могу ли я добавить фичу без правки старого кода?" |
| **L**iskov Substitution | Наследник заменяет родителя без сюрпризов | "Ломается ли что-то при подстановке наследника?" |
| **I**nterface Segregation | Много маленьких интерфейсов лучше одного большого | "Реализует ли класс методы, которые ему не нужны?" |
| **D**ependency Inversion | Зависи от абстракций, не от конкретики | "Привязан ли я к конкретному классу вместо интерфейса?" |

---

## ✅ Чек-лист

- [ ] Понимаю SRP и могу найти классы с несколькими ответственностями
- [ ] Знаю как применить OCP через Strategy Pattern / полиморфизм
- [ ] Понимаю LSP и знаю, что наследование — не всегда правильный выбор
- [ ] Умею делать маленькие, сфокусированные интерфейсы (ISP)
- [ ] Применяю Dependency Injection через конструктор (DIP)
- [ ] Понимаю, что DIP — это основа того, как работает Spring!

---

**Следующий урок:** Stream API — декларативная обработка данных 🌊

