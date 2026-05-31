package orm.repository;

import orm.core.OrmException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConfig {

    public static Connection getConnection() {
        String url = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
        try {
            return DriverManager.getConnection(url);
        } catch (SQLException exception) {
            throw new OrmException("Не удалось подключиться к базе данных", exception);
        }
    }
}
