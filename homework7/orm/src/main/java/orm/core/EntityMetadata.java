package orm.core;

import orm.annotation.Column;
import orm.annotation.Id;
import orm.annotation.Table;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EntityMetadata {

    private static final Map<Class<?>, EntityMetadata> cache = new HashMap<>();

    public final String tableName;
    public final Field idField;
    public final String idColumnName;
    public final List<Field> columnFields;
    public final List<String> columnNames;

    private EntityMetadata(String tableName, Field idField, String idColumnName,
                           List<Field> columnFields, List<String> columnNames) {
        this.tableName = tableName;
        this.idField = idField;
        this.idColumnName = idColumnName;
        this.columnFields = columnFields;
        this.columnNames = columnNames;
    }

    public static EntityMetadata of(Class<?> entityClass) {
        if (cache.containsKey(entityClass)) {
            return cache.get(entityClass);
        }

        if (!entityClass.isAnnotationPresent(Table.class)) {
            throw new OrmException("Класс не помечен аннотацией @Table: " + entityClass.getName());
        }

        Table tableAnnotation = entityClass.getAnnotation(Table.class);
        String tableName;
        if (tableAnnotation.name().isEmpty()) {
            tableName = entityClass.getSimpleName().toLowerCase();
        } else {
            tableName = tableAnnotation.name();
        }

        Field idField = null;
        String idColumnName = null;
        List<Field> columnFields = new ArrayList<>();
        List<String> columnNames = new ArrayList<>();

        for (Field field : entityClass.getDeclaredFields()) {
            field.setAccessible(true);

            if (field.isAnnotationPresent(Id.class)) {
                idField = field;
                if (field.isAnnotationPresent(Column.class) && !field.getAnnotation(Column.class).name().isEmpty()) {
                    idColumnName = field.getAnnotation(Column.class).name();
                } else {
                    idColumnName = field.getName();
                }
            } else if (field.isAnnotationPresent(Column.class)) {
                columnFields.add(field);
                Column columnAnnotation = field.getAnnotation(Column.class);
                if (columnAnnotation.name().isEmpty()) {
                    columnNames.add(field.getName());
                } else {
                    columnNames.add(columnAnnotation.name());
                }
            }
        }

        EntityMetadata metadata = new EntityMetadata(tableName, idField, idColumnName, columnFields, columnNames);
        cache.put(entityClass, metadata);
        return metadata;
    }

    public static String toSqlType(Class<?> javaType) {
        if (javaType == Long.class || javaType == long.class) {
            return "BIGINT";
        }
        if (javaType == Integer.class || javaType == int.class) {
            return "INT";
        }
        if (javaType == Double.class || javaType == double.class) {
            return "DOUBLE";
        }
        if (javaType == Boolean.class || javaType == boolean.class) {
            return "BOOLEAN";
        }
        if (javaType == String.class) {
            return "VARCHAR(255)";
        }
        if (javaType == LocalDate.class) {
            return "DATE";
        }
        throw new OrmException("Неподдерживаемый тип: " + javaType.getName());
    }
}
