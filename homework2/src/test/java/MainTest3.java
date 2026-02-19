import com.homework.task3.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MainTest3 {
    static class AlwaysStableManager implements ConnectionManager {
        @Override
        public Connection getConnection() {
            return new StableConnection();
        }
    }

    static class AlwaysFailConnection implements Connection {
        @Override
        public void execute(String command) {
            throw new ConnectionException("fail");
        }

        @Override
        public void close() {
        }
    }

    static class AlwaysFailManager implements ConnectionManager {
        @Override
        public Connection getConnection() {
            return new AlwaysFailConnection();
        }
    }

    static class FailTwiceManager implements ConnectionManager {
        int count = 0;
        @Override
        public Connection getConnection() {
            ++count;
            if (count <= 2) return new AlwaysFailConnection();
            return new StableConnection();
        }
    }

    @Test
    void testStableWorks() {
        PopularCommandExecutor executor = new PopularCommandExecutor(new AlwaysStableManager(), 3);
        assertDoesNotThrow(() -> executor.tryExecute("cmd"));
    }

    @Test
    void testFailsAndHasCause() {
        PopularCommandExecutor executor = new PopularCommandExecutor(new AlwaysFailManager(), 3);
        ConnectionException ex = assertThrows(ConnectionException.class,
                () -> executor.tryExecute("cmd"));
        assertNotNull(ex.getCause());
    }

    @Test
    void testRetriesUntilSuccess() {
        FailTwiceManager manager = new FailTwiceManager();
        PopularCommandExecutor executor = new PopularCommandExecutor(manager, 5);
        assertDoesNotThrow(() -> executor.tryExecute("cmd"));
        assertEquals(3, manager.count);
    }
}