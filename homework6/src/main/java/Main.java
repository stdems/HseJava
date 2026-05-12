import model.Address;
import model.Course;
import model.Employee;
import model.Person;
import parser.CsvParser;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        CsvParser parser = new CsvParser();

        List<Person> people = List.of(
                new Person(1, "Ivan Ivanov", 25),
                new Person(2, "Maria Petrova", 30)
        );
        parser.saveToCsv("people.csv", people, Person.class);
        parser.saveToCsv("people.csv.gz", people, Person.class);
        parser.saveToCsv("people.zip", people, Person.class);

        System.out.println("people.csv:");
        parser.parseFromCsv("people.csv", Person.class).forEach(System.out::println);
        System.out.println("people.csv.gz:");
        parser.parseFromCsv("people.csv.gz", Person.class).forEach(System.out::println);
        System.out.println("people.zip:");
        parser.parseFromCsv("people.zip", Person.class).forEach(System.out::println);

        Employee e1 = new Employee(1, "Ivan Ivanov", new Address("Lenina 10", 42));
        Employee e2 = new Employee(2, "Maria Petrova", new Address("Pushkina 5", 7));
        List<Employee> employees = List.of(e1, e2);
        parser.saveToCsv("employees.csv", employees, Employee.class);
        System.out.println("employees.csv:");
        parser.parseFromCsv("employees.csv", Employee.class).forEach(System.out::println);

        Course c1 = new Course("Java Basics", List.of("oop", "collections", "streams"), List.of("Gandalf", "Frodo"));
        Course c2 = new Course("Spring Basics", List.of("spring", "boot", "web"), List.of("Arathorn", "Legolas"));
        List<Course> courses = List.of(c1, c2);
        parser.saveToCsv("courses.csv", courses, Course.class);
        System.out.println("courses.csv:");
        parser.parseFromCsv("courses.csv", Course.class).forEach(System.out::println);
    }
}
