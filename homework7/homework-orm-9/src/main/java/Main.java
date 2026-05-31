import model.Book;
import orm.core.OrmException;
import orm.repository.DBConfig;
import orm.repository.EntityManager;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Main {

    public static void main(String[] args) {
        Connection connection = DBConfig.getConnection();
        EntityManager entityManager = new EntityManager(connection);

        entityManager.createTable(Book.class);

        List<Book> books = new ArrayList<>();
        books.add(new Book("Война и мир", "Толстой", 1869, false));
        books.add(new Book("Анна Каренина", "Толстой", 1877, false));
        books.add(new Book("Преступление и наказание", "Достоевский", 1866, true));
        books.add(new Book("Идиот", "Достоевский", 1869, true));
        books.add(new Book("Мастер и Маргарита", "Булгаков", 1967, true));

        entityManager.saveAll(books);
        System.out.println("Сохранено книг: " + books.size());

        System.out.println("\n--- findAllWhere author=Толстой ---");
        List<Book> tolstoyBooks = entityManager.findAllWhere(Book.class, "author", "Толстой");
        for (Book book : tolstoyBooks) {
            System.out.println(book);
        }

        System.out.println("\n--- update: изменить available у первой книги ---");
        List<Book> allBooks = entityManager.findAll(Book.class);
        Book firstBook = allBooks.get(0);
        firstBook.setAvailable(true);
        int updatedRows = entityManager.update(firstBook);
        System.out.println("Изменено строк: " + updatedRows);
        System.out.println("После update: " + entityManager.findById(Book.class, firstBook.getId()));

        System.out.println("\n--- findOneWhere title=Идиот ---");
        Optional<Book> foundBook = entityManager.findOneWhere(Book.class, "title", "Идиот");
        System.out.println(foundBook);

        System.out.println("\n--- delete первой книги ---");
        int deletedRows = entityManager.delete(firstBook);
        System.out.println("Удалено строк: " + deletedRows);

        System.out.println("\n--- count ---");
        long totalBooks = entityManager.count(Book.class);
        System.out.println("Книг в таблице: " + totalBooks);

        System.out.println("\n--- saveAll с null title: ожидаем OrmException ---");
        List<Book> invalidBooks = new ArrayList<>();
        invalidBooks.add(new Book(null, "Чехов", 1898, true));
        try {
            entityManager.saveAll(invalidBooks);
        } catch (OrmException exception) {
            System.out.println("Поймано: " + exception.getMessage());
        }
    }
}
