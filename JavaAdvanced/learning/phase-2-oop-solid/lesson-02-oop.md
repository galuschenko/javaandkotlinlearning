# Урок 2: ООП в Java — классика и современные фишки

## 🎯 Цель урока
Вспомнить ООП-основы и познакомиться с крутыми современными возможностями Java (Records, Sealed Classes, Pattern Matching).

---

## 📚 1. Быстро про основы ООП

### Класс и объект
```java
public class User {
    // Поля
    private final String name;   // final = immutable после инициализации
    private int age;

    // Конструктор
    public User(String name, int age) {
        this.name = name;
        this.age = age;
    }

    // Геттер
    public String getName() { return name; }
    public int getAge() { return age; }

    // Метод
    public String greet() {
        return "Hi, I'm " + name + ", age " + age;
    }
}

User user = new User("Alex", 30);
System.out.println(user.greet()); // "Hi, I'm Alex, age 30"
```

### Наследование (Inheritance)
```java
public class Employee extends User {
    private String department;

    public Employee(String name, int age, String department) {
        super(name, age);  // вызываем конструктор родителя
        this.department = department;
    }

    @Override  // ВСЕГДА пишем эту аннотацию — компилятор проверит
    public String greet() {
        return super.greet() + " from " + department;
    }
}
```

### Интерфейсы (Interfaces)
```java
// Интерфейс — контракт "что умеет объект"
public interface Printable {
    void print(); // абстрактный метод

    // Default метод (Java 8+) — реализация по умолчанию
    default void printWithBorder() {
        System.out.println("---");
        print();
        System.out.println("---");
    }
}

// Класс может реализовывать несколько интерфейсов
public class Report implements Printable, Serializable {
    @Override
    public void print() {
        System.out.println("Report content...");
    }
}
```

---

## 🔥 2. Records (Java 16+) — прощай бойлерплейт!

Устал писать геттеры, equals, hashCode, toString? Встречай **Record**:

```java
// Было (обычный класс):
public class Point {
    private final int x;
    private final int y;
    public Point(int x, int y) { this.x = x; this.y = y; }
    public int getX() { return x; }
    public int getY() { return y; }
    @Override public boolean equals(Object o) { ... }
    @Override public int hashCode() { ... }
    @Override public String toString() { ... }
}

// Стало (Record):
public record Point(int x, int y) {}

// Всё! Java автоматически генерирует конструктор, геттеры (x(), y()), equals, hashCode, toString
Point p = new Point(3, 4);
System.out.println(p.x());    // 3
System.out.println(p);        // Point[x=3, y=4]
System.out.println(p.equals(new Point(3, 4))); // true

// Records — immutable (неизменяемые). Идеальны для DTO, Value Objects
public record UserDTO(String name, String email, int age) {}
UserDTO dto = new UserDTO("Alex", "alex@test.com", 30);
```

### Compact Constructor в Record — для валидации:
```java
public record Product(String name, double price) {
    // Compact constructor — валидация без повторения параметров
    public Product {
        if (price < 0) throw new IllegalArgumentException("Price can't be negative");
        name = name.trim(); // можно трансформировать
    }
}
```

---

## 🔥 3. Sealed Classes (Java 17+) — контролируемая иерархия

Хочешь, чтобы никто не мог неожиданно расширить твой класс?

```java
// Только указанные классы могут быть наследниками
public sealed interface Shape permits Circle, Rectangle, Triangle {}

public record Circle(double radius) implements Shape {}
public record Rectangle(double width, double height) implements Shape {}
public record Triangle(double base, double height) implements Shape {}

// Попытка добавить новый наследник = ошибка компиляции
// public class Pentagon implements Shape {} ❌
```

**Зачем это нужно?** Компилятор знает ВСЕ возможные варианты — это позволяет безопасный switch:

```java
double area = switch (shape) {
    case Circle c -> Math.PI * c.radius() * c.radius();
    case Rectangle r -> r.width() * r.height();
    case Triangle t -> 0.5 * t.base() * t.height();
    // default не нужен! Компилятор знает, что варианты исчерпаны
};
```

---

## 🔥 4. Pattern Matching (Java 16-21+)

### instanceof без каста (Java 16+)
```java
// Было:
if (obj instanceof String) {
    String s = (String) obj; // лишний каст
    System.out.println(s.length());
}

// Стало:
if (obj instanceof String s) {
    System.out.println(s.length()); // s уже String!
}

// С условием (Java 21 Guarded Patterns):
if (obj instanceof String s && s.length() > 5) {
    System.out.println("Длинная строка: " + s);
}
```

### Switch с pattern matching (Java 21+)
```java
Object obj = "Hello";
String result = switch (obj) {
    case Integer i -> "Число: " + i;
    case String s when s.isEmpty() -> "Пустая строка";
    case String s -> "Строка: " + s;
    case null -> "Null!";
    default -> "Что-то другое";
};
```

---

## 🔥 5. Полезные паттерны в Java

### Builder Pattern — для объектов с множеством полей
```java
public class HttpRequest {
    private final String url;
    private final String method;
    private final Map<String, String> headers;
    private final String body;

    private HttpRequest(Builder builder) {
        this.url = builder.url;
        this.method = builder.method;
        this.headers = builder.headers;
        this.body = builder.body;
    }

    public static class Builder {
        private String url;
        private String method = "GET";
        private Map<String, String> headers = new HashMap<>();
        private String body;

        public Builder url(String url) { this.url = url; return this; }
        public Builder method(String method) { this.method = method; return this; }
        public Builder header(String key, String value) {
            headers.put(key, value); return this;
        }
        public Builder body(String body) { this.body = body; return this; }
        public HttpRequest build() { return new HttpRequest(this); }
    }
}

// Использование — читается как предложение!
HttpRequest request = new HttpRequest.Builder()
    .url("https://api.example.com/users")
    .method("POST")
    .header("Content-Type", "application/json")
    .body("{\"name\": \"Alex\"}")
    .build();
```

### Enum с поведением
```java
// Java enum — не просто константы, это полноценные классы!
public enum OrderStatus {
    PENDING("Ожидает") {
        @Override
        public boolean canTransitionTo(OrderStatus next) {
            return next == PROCESSING || next == CANCELLED;
        }
    },
    PROCESSING("В обработке") {
        @Override
        public boolean canTransitionTo(OrderStatus next) {
            return next == SHIPPED || next == CANCELLED;
        }
    },
    SHIPPED("Отправлен") {
        @Override
        public boolean canTransitionTo(OrderStatus next) {
            return next == DELIVERED;
        }
    },
    DELIVERED("Доставлен") {
        @Override
        public boolean canTransitionTo(OrderStatus next) {
            return false; // финальный статус
        }
    },
    CANCELLED("Отменён") {
        @Override
        public boolean canTransitionTo(OrderStatus next) {
            return false;
        }
    };

    private final String displayName;

    OrderStatus(String displayName) {
        this.displayName = displayName;
    }

    public abstract boolean canTransitionTo(OrderStatus next);
    public String getDisplayName() { return displayName; }
}

// Использование
OrderStatus status = OrderStatus.PENDING;
System.out.println(status.canTransitionTo(OrderStatus.PROCESSING)); // true
System.out.println(status.canTransitionTo(OrderStatus.DELIVERED));  // false
```

---

## ✅ Чек-лист

- [ ] Знаю разницу между абстрактным классом и интерфейсом
- [ ] Использую `@Override` всегда при переопределении
- [ ] Умею создавать и использовать Records (Java 16+)
- [ ] Понимаю Sealed Classes и зачем они нужны
- [ ] Использую Pattern Matching для instanceof
- [ ] Знаю Builder Pattern и когда его применять
- [ ] Понимаю что enum может иметь методы и состояние

---

**Следующий урок:** SOLID — 5 принципов хорошего кода 🏗️

