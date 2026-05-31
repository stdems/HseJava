package orm.repository;

import orm.annotation.Column;
import orm.core.EntityMetadata;
import orm.core.OrmException;
import orm.core.validation.ValidationException;
import orm.core.validation.Validator;
import orm.core.validation.Violation;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EntityManager {

    private final Connection connection;

    public EntityManager(Connection connection) {
        this.connection = connection;
    }

    public void createTable(Class<?> entityClass) {
        EntityMetadata metadata = EntityMetadata.of(entityClass);
        StringBuilder sql = new StringBuilder();
        sql.append("CREATE TABLE IF NOT EXISTS ").append(metadata.tableName).append(" (");
        sql.append(metadata.idColumnName).append(" BIGINT AUTO_INCREMENT PRIMARY KEY");
        for (int index = 0; index < metadata.columnFields.size(); index++) {
            Field field = metadata.columnFields.get(index);
            String columnName = metadata.columnNames.get(index);
            String sqlType = EntityMetadata.toSqlType(field.getType());
            sql.append(", ").append(columnName).append(" ").append(sqlType);
            Column columnAnnotation = field.getAnnotation(Column.class);
            if (columnAnnotation != null && !columnAnnotation.nullable()) {
                sql.append(" NOT NULL");
            }
        }
        sql.append(")");
        try {
            Statement statement = connection.createStatement();
            statement.execute(sql.toString());
        } catch (SQLException exception) {
            throw new OrmException("Ошибка при создании таблицы", exception);
        }
    }

    public Long save(Object entity) {
        validateEntity(entity);
        EntityMetadata metadata = EntityMetadata.of(entity.getClass());
        checkNullableFields(entity, metadata);
        StringBuilder columns = new StringBuilder();
        StringBuilder placeholders = new StringBuilder();
        for (int index = 0; index < metadata.columnFields.size(); index++) {
            if (index > 0) {
                columns.append(", ");
                placeholders.append(", ");
            }
            columns.append(metadata.columnNames.get(index));
            placeholders.append("?");
        }
        String sql = "INSERT INTO " + metadata.tableName + " (" + columns + ") VALUES (" + placeholders + ")";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            setColumnParameters(preparedStatement, entity, metadata, 1);
            preparedStatement.executeUpdate();
            ResultSet generatedKeys = preparedStatement.getGeneratedKeys();
            generatedKeys.next();
            Long generatedId = generatedKeys.getLong(1);
            metadata.idField.set(entity, generatedId);
            return generatedId;
        } catch (SQLException | IllegalAccessException exception) {
            throw new OrmException("Ошибка при сохранении объекта", exception);
        }
    }

    public <T> Optional<T> findById(Class<T> entityClass, Long id) {
        EntityMetadata metadata = EntityMetadata.of(entityClass);
        String sql = buildSelectAllColumns(metadata) + " WHERE " + metadata.idColumnName + " = ?";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setLong(1, id);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (!resultSet.next()) {
                return Optional.empty();
            }
            return Optional.of(fillObjectFromResultSet(entityClass, metadata, resultSet));
        } catch (SQLException exception) {
            throw new OrmException("Ошибка при поиске по id", exception);
        }
    }

    public <T> List<T> findAll(Class<T> entityClass) {
        EntityMetadata metadata = EntityMetadata.of(entityClass);
        String sql = buildSelectAllColumns(metadata);
        List<T> resultList = new ArrayList<>();
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                resultList.add(fillObjectFromResultSet(entityClass, metadata, resultSet));
            }
            return resultList;
        } catch (SQLException exception) {
            throw new OrmException("Ошибка при получении всех записей", exception);
        }
    }

    public int update(Object entity) {
        validateEntity(entity);
        EntityMetadata metadata = EntityMetadata.of(entity.getClass());
        checkNullableFields(entity, metadata);
        StringBuilder setPart = new StringBuilder();
        for (int index = 0; index < metadata.columnFields.size(); index++) {
            if (index > 0) {
                setPart.append(", ");
            }
            setPart.append(metadata.columnNames.get(index)).append(" = ?");
        }
        String sql = "UPDATE " + metadata.tableName + " SET " + setPart + " WHERE " + metadata.idColumnName + " = ?";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            setColumnParameters(preparedStatement, entity, metadata, 1);
            Object idValue = metadata.idField.get(entity);
            preparedStatement.setObject(metadata.columnFields.size() + 1, idValue);
            return preparedStatement.executeUpdate();
        } catch (SQLException | IllegalAccessException exception) {
            throw new OrmException("Ошибка при обновлении объекта", exception);
        }
    }

    public int delete(Object entity) {
        EntityMetadata metadata = EntityMetadata.of(entity.getClass());
        try {
            Long idValue = (Long) metadata.idField.get(entity);
            return deleteById(entity.getClass(), idValue);
        } catch (IllegalAccessException exception) {
            throw new OrmException("Ошибка при удалении объекта", exception);
        }
    }

    public int deleteById(Class<?> entityClass, Long id) {
        EntityMetadata metadata = EntityMetadata.of(entityClass);
        String sql = "DELETE FROM " + metadata.tableName + " WHERE " + metadata.idColumnName + " = ?";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setLong(1, id);
            return preparedStatement.executeUpdate();
        } catch (SQLException exception) {
            throw new OrmException("Ошибка при удалении по id", exception);
        }
    }

    public void saveAll(List<?> entities) {
        if (entities.isEmpty()) {
            return;
        }
        EntityMetadata metadata = EntityMetadata.of(entities.get(0).getClass());
        for (Object entity : entities) {
            if (entity == null) {
                throw new OrmException("Список содержит null элемент");
            }
        }
        for (Object entity : entities) {
            validateEntity(entity);
        }
        for (Object entity : entities) {
            checkNullableFields(entity, metadata);
        }
        StringBuilder columns = new StringBuilder();
        StringBuilder placeholders = new StringBuilder();
        for (int index = 0; index < metadata.columnFields.size(); index++) {
            if (index > 0) {
                columns.append(", ");
                placeholders.append(", ");
            }
            columns.append(metadata.columnNames.get(index));
            placeholders.append("?");
        }
        String sql = "INSERT INTO " + metadata.tableName + " (" + columns + ") VALUES (" + placeholders + ")";
        boolean previousAutoCommit = false;
        try {
            previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            for (Object entity : entities) {
                setColumnParameters(preparedStatement, entity, metadata, 1);
                preparedStatement.addBatch();
            }
            preparedStatement.executeBatch();
            connection.commit();
            connection.setAutoCommit(previousAutoCommit);
            ResultSet generatedKeys = preparedStatement.getGeneratedKeys();
            for (Object entity : entities) {
                generatedKeys.next();
                Long generatedId = generatedKeys.getLong(1);
                metadata.idField.set(entity, generatedId);
            }
        } catch (SQLException | IllegalAccessException exception) {
            try {
                connection.rollback();
                connection.setAutoCommit(previousAutoCommit);
            } catch (SQLException rollbackException) {
                throw new OrmException("Ошибка при откате транзакции", rollbackException);
            }
            throw new OrmException("Ошибка при batch сохранении, транзакция откатилась", exception);
        }
    }

    public <T> List<T> findAllWhere(Class<T> entityClass, String fieldName, Object value) {
        EntityMetadata metadata = EntityMetadata.of(entityClass);
        Field targetField = null;
        String targetColumnName = null;
        for (int index = 0; index < metadata.columnFields.size(); index++) {
            if (metadata.columnFields.get(index).getName().equals(fieldName)) {
                targetField = metadata.columnFields.get(index);
                targetColumnName = metadata.columnNames.get(index);
                break;
            }
        }
        if (targetField == null) {
            throw new OrmException("Поле не найдено: " + fieldName);
        }
        if (value != null && !targetField.getType().isAssignableFrom(value.getClass())) {
            throw new OrmException("Несовместимый тип для поля: " + fieldName);
        }
        String sql = buildSelectAllColumns(metadata) + " WHERE " + targetColumnName + " = ?";
        List<T> resultList = new ArrayList<>();
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            if (value instanceof LocalDate) {
                preparedStatement.setObject(1, Date.valueOf((LocalDate) value));
            } else {
                preparedStatement.setObject(1, value);
            }
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                resultList.add(fillObjectFromResultSet(entityClass, metadata, resultSet));
            }
            return resultList;
        } catch (SQLException exception) {
            throw new OrmException("Ошибка при поиске по полю " + fieldName, exception);
        }
    }

    public <T> Optional<T> findOneWhere(Class<T> entityClass, String fieldName, Object value) {
        List<T> results = findAllWhere(entityClass, fieldName, value);
        if (results.isEmpty()) {
            return Optional.empty();
        }
        if (results.size() > 1) {
            throw new OrmException("Найдено больше одного результата для поля: " + fieldName);
        }
        return Optional.of(results.get(0));
    }

    public long count(Class<?> entityClass) {
        EntityMetadata metadata = EntityMetadata.of(entityClass);
        String sql = "SELECT COUNT(*) FROM " + metadata.tableName;
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            ResultSet resultSet = preparedStatement.executeQuery();
            resultSet.next();
            return resultSet.getLong(1);
        } catch (SQLException exception) {
            throw new OrmException("Ошибка при подсчёте записей", exception);
        }
    }

    public boolean existsById(Class<?> entityClass, Long id) {
        EntityMetadata metadata = EntityMetadata.of(entityClass);
        String sql = "SELECT 1 FROM " + metadata.tableName + " WHERE " + metadata.idColumnName + " = ? LIMIT 1";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setLong(1, id);
            ResultSet resultSet = preparedStatement.executeQuery();
            return resultSet.next();
        } catch (SQLException exception) {
            throw new OrmException("Ошибка при проверке существования записи", exception);
        }
    }

    private void validateEntity(Object entity) {
        List<Violation> violations = Validator.validate(entity);
        if (!violations.isEmpty()) {
            throw new ValidationException(violations);
        }
    }

    private String buildSelectAllColumns(EntityMetadata metadata) {
        StringBuilder sql = new StringBuilder("SELECT ");
        sql.append(metadata.idColumnName);
        for (String columnName : metadata.columnNames) {
            sql.append(", ").append(columnName);
        }
        sql.append(" FROM ").append(metadata.tableName);
        return sql.toString();
    }

    private void setColumnParameters(PreparedStatement preparedStatement, Object entity,
                                     EntityMetadata metadata, int startIndex)
            throws SQLException, IllegalAccessException {
        for (int index = 0; index < metadata.columnFields.size(); index++) {
            Field field = metadata.columnFields.get(index);
            Object fieldValue = field.get(entity);
            if (fieldValue instanceof LocalDate) {
                preparedStatement.setObject(startIndex + index, Date.valueOf((LocalDate) fieldValue));
            } else {
                preparedStatement.setObject(startIndex + index, fieldValue);
            }
        }
    }

    private void checkNullableFields(Object entity, EntityMetadata metadata) {
        for (Field field : metadata.columnFields) {
            Column columnAnnotation = field.getAnnotation(Column.class);
            if (columnAnnotation != null && !columnAnnotation.nullable()) {
                try {
                    Object fieldValue = field.get(entity);
                    if (fieldValue == null) {
                        throw new OrmException("Поле " + field.getName() + " не может быть null");
                    }
                } catch (IllegalAccessException exception) {
                    throw new OrmException("Ошибка доступа к полю " + field.getName(), exception);
                }
            }
        }
    }

    private <T> T fillObjectFromResultSet(Class<T> entityClass, EntityMetadata metadata, ResultSet resultSet) {
        try {
            T object = entityClass.getDeclaredConstructor().newInstance();
            Object idValue = resultSet.getObject(metadata.idColumnName);
            metadata.idField.set(object, idValue);
            for (int index = 0; index < metadata.columnFields.size(); index++) {
                Field field = metadata.columnFields.get(index);
                String columnName = metadata.columnNames.get(index);
                Object value;
                if (field.getType() == LocalDate.class) {
                    Date date = resultSet.getDate(columnName);
                    value = (date != null) ? date.toLocalDate() : null;
                } else {
                    value = resultSet.getObject(columnName);
                }
                field.set(object, value);
            }
            return object;
        } catch (Exception exception) {
            throw new OrmException("Ошибка при создании объекта из ResultSet", exception);
        }
    }
}
