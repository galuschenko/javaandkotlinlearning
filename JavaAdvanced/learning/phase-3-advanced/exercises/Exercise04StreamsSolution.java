import java.util.*;
import java.util.stream.*;

/**
 * РЕШЕНИЕ: Упражнение 4 — Stream API
 */
public class Exercise04StreamsSolution {

    record Product(String name, String category, double price, int quantity) {}
    record Employee(String name, String department, double salary, int age) {}

    static List<Product> products = List.of(
        new Product("Laptop",      "Electronics", 1200.0, 15),
        new Product("Phone",       "Electronics",  800.0, 50),
        new Product("Headphones",  "Electronics",  150.0, 100),
        new Product("Desk",        "Furniture",    350.0, 20),
        new Product("Chair",       "Furniture",    200.0, 30),
        new Product("Notebook",    "Stationery",     5.0, 500),
        new Product("Pen",         "Stationery",     1.5, 1000),
        new Product("Monitor",     "Electronics",  400.0, 25)
    );

    static List<Employee> employees = List.of(
        new Employee("Alice",   "Engineering", 95000, 28),
        new Employee("Bob",     "Engineering", 88000, 35),
        new Employee("Charlie", "Marketing",   72000, 30),
        new Employee("Diana",   "Marketing",   68000, 25),
        new Employee("Eve",     "Engineering", 105000, 40),
        new Employee("Frank",   "HR",          60000, 27),
        new Employee("Grace",   "HR",          62000, 33)
    );

    public static void main(String[] args) {

        // 1. Фильтрация и трансформация
        List<String> expensiveElectronics = products.stream()
            .filter(p -> p.category().equals("Electronics"))
            .filter(p -> p.price() > 300)
            .sorted(Comparator.comparingDouble(Product::price).reversed())
            .map(Product::name)
            .collect(Collectors.toList());
        System.out.println("1. " + expensiveElectronics); // [Laptop, Monitor, Phone]

        // 2. Средняя цена Electronics
        OptionalDouble avgElectronicsPrice = products.stream()
            .filter(p -> p.category().equals("Electronics"))
            .mapToDouble(Product::price)
            .average();
        System.out.printf("2. Average electronics price: %.2f%n", avgElectronicsPrice.getAsDouble());

        // 3. Количество продуктов по категориям
        Map<String, Long> countByCategory = products.stream()
            .collect(Collectors.groupingBy(Product::category, Collectors.counting()));
        System.out.println("3. " + countByCategory);

        // 4. Средняя зарплата по департаментам
        Map<String, Double> avgSalaryByDept = employees.stream()
            .collect(Collectors.groupingBy(
                Employee::department,
                Collectors.collectingAndThen(
                    Collectors.averagingDouble(Employee::salary),
                    avg -> Math.round(avg * 100) / 100.0
                )
            ));
        System.out.println("4. " + avgSalaryByDept);

        // 5. Уникальные навыки по всей компании
        Map<String, List<String>> departmentSkills = Map.of(
            "Engineering", List.of("Java", "Python", "SQL", "Docker"),
            "Marketing",   List.of("SEO", "SQL", "Analytics"),
            "HR",          List.of("Communication", "Analytics", "Excel")
        );
        List<String> allSkills = departmentSkills.values().stream()
            .flatMap(Collection::stream)
            .distinct()
            .sorted()
            .collect(Collectors.toList());
        System.out.println("5. " + allSkills);

        // 6. Общая стоимость склада
        double totalInventoryValue = products.stream()
            .mapToDouble(p -> p.price() * p.quantity())
            .sum();
        System.out.printf("6. Total inventory value: %.2f%n", totalInventoryValue);

        // 7. Самый высокооплачиваемый в Engineering
        Optional<Employee> topEarner = employees.stream()
            .filter(e -> e.department().equals("Engineering"))
            .max(Comparator.comparingDouble(Employee::salary));
        topEarner.ifPresent(e -> System.out.println("7. Top earner: " + e.name() + " - " + e.salary()));

        // 8. Сотрудники HR через " & "
        String hrTeam = employees.stream()
            .filter(e -> e.department().equals("HR"))
            .map(Employee::name)
            .collect(Collectors.joining(" & "));
        System.out.println("8. HR Team: " + hrTeam); // Frank & Grace

        // 9. Проверки
        boolean hasExpensive   = products.stream().anyMatch(p -> p.price() > 1000);
        boolean allEngWellPaid = employees.stream()
            .filter(e -> e.department().equals("Engineering"))
            .allMatch(e -> e.salary() > 80000);
        boolean allInStock     = products.stream().noneMatch(p -> p.quantity() == 0);
        System.out.println("9a. Has product > 1000: " + hasExpensive);
        System.out.println("9b. All Engineering > 80k: " + allEngWellPaid);
        System.out.println("9c. All products in stock: " + allInStock);

        // 10. Топ-3 отдела по среднему возрасту
        String topDeptsByAge = employees.stream()
            .collect(Collectors.groupingBy(Employee::department, Collectors.averagingInt(Employee::age)))
            .entrySet().stream()
            .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
            .limit(3)
            .map(e -> String.format("%s: %.2f", e.getKey(), e.getValue()))
            .collect(Collectors.joining(", "));
        System.out.println("10. " + topDeptsByAge);
    }
}

