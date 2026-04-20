import java.util.*;
import java.util.stream.*;

/**
 * Упражнение 4: Stream API
 *
 * Данные для всех заданий:
 */
public class Exercise04Streams {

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

        // ============================================
        // ЗАДАНИЕ 1: Фильтрация и трансформация
        // ============================================
        // TODO: Получи список названий продуктов из категории "Electronics",
        //       цена которых больше 300, отсортированных по цене по убыванию.
        // Ожидаемый результат: [Laptop, Monitor, Phone]

        List<String> expensiveElectronics = null; // замени на stream

        System.out.println("1. " + expensiveElectronics);


        // ============================================
        // ЗАДАНИЕ 2: Статистика
        // ============================================
        // TODO: Найди среднюю цену всех продуктов категории "Electronics"

        OptionalDouble avgElectronicsPrice = OptionalDouble.empty(); // замени на stream

        System.out.println("2. Average electronics price: " + avgElectronicsPrice.getAsDouble());


        // ============================================
        // ЗАДАНИЕ 3: Группировка
        // ============================================
        // TODO: Сгруппируй продукты по категории и посчитай количество продуктов в каждой

        Map<String, Long> countByCategory = null; // замени на stream + groupingBy

        System.out.println("3. " + countByCategory);


        // ============================================
        // ЗАДАНИЕ 4: Группировка с агрегацией
        // ============================================
        // TODO: Для каждого департамента посчитай среднюю зарплату
        // Округли до 2 знаков через Math.round(avg * 100) / 100.0

        Map<String, Double> avgSalaryByDept = null; // замени на stream

        System.out.println("4. " + avgSalaryByDept);


        // ============================================
        // ЗАДАНИЕ 5: flatMap
        // ============================================
        // TODO: У каждого отдела есть список навыков ниже.
        //       Получи УНИКАЛЬНЫЙ список всех навыков по всей компании, отсортированный.
        Map<String, List<String>> departmentSkills = Map.of(
            "Engineering", List.of("Java", "Python", "SQL", "Docker"),
            "Marketing",   List.of("SEO", "SQL", "Analytics"),
            "HR",          List.of("Communication", "Analytics", "Excel")
        );

        List<String> allSkills = null; // замени на stream + flatMap

        System.out.println("5. " + allSkills);


        // ============================================
        // ЗАДАНИЕ 6: reduce
        // ============================================
        // TODO: Посчитай общую стоимость склада:
        //       сумма (price * quantity) по всем продуктам

        double totalInventoryValue = 0; // замени на stream + reduce или mapToDouble

        System.out.printf("6. Total inventory value: %.2f%n", totalInventoryValue);


        // ============================================
        // ЗАДАНИЕ 7: Поиск
        // ============================================
        // TODO: Найди самого высокооплачиваемого сотрудника Engineering

        Optional<Employee> topEarner = Optional.empty(); // замени на stream

        topEarner.ifPresent(e -> System.out.println("7. Top earner: " + e.name() + " - " + e.salary()));


        // ============================================
        // ЗАДАНИЕ 8: joining
        // ============================================
        // TODO: Создай строку со всеми именами сотрудников HR отдела через " & "
        // Ожидаемый результат: "Frank & Grace"

        String hrTeam = null; // замени на stream + joining

        System.out.println("8. HR Team: " + hrTeam);


        // ============================================
        // ЗАДАНИЕ 9: Проверки
        // ============================================
        // TODO: Проверь:
        //       a) Есть ли продукты дороже 1000?
        //       b) Все ли сотрудники Engineering зарабатывают больше 80000?
        //       c) Нет ли продуктов с нулевым количеством?

        boolean hasExpensive = false;    // замени
        boolean allEngWellPaid = false;  // замени
        boolean allInStock = false;      // замени

        System.out.println("9a. Has product > 1000: " + hasExpensive);
        System.out.println("9b. All Engineering > 80k: " + allEngWellPaid);
        System.out.println("9c. All products in stock: " + allInStock);


        // ============================================
        // ЗАДАНИЕ 10 (Сложное): Топ-3 отдела по среднему возрасту
        // ============================================
        // TODO: Найди 3 отдела с наибольшим средним возрастом сотрудников.
        //       Выведи в формате: "Engineering: 34.33, HR: 30.00, Marketing: 27.50"

        String topDeptsByAge = null; // замени на stream-пайплайн

        System.out.println("10. " + topDeptsByAge);
    }
}

