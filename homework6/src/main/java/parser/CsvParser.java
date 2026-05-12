package parser;

import annotations.CsvCollection;
import annotations.CsvName;

import java.io.*;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class CsvParser {

    private boolean isSimpleType(Class<?> type) {
        return type.isPrimitive()
                || type == String.class
                || type == Integer.class
                || type == Long.class
                || type == Double.class
                || type == Boolean.class;
    }

    private boolean isList(Class<?> type) {
        return List.class.isAssignableFrom(type);
    }

    private String getColumnName(Field field) {
        CsvName csvName = field.getAnnotation(CsvName.class);
        return csvName != null ? csvName.value() : field.getName();
    }

    private List<String> getColumns(Class<?> klass, String prefix) {
        List<String> columns = new ArrayList<>();
        for (Field field : klass.getDeclaredFields()) {
            if (isSimpleType(field.getType()) || isList(field.getType())) {
                columns.add(prefix + getColumnName(field));
            } else {
                columns.addAll(getColumns(field.getType(), prefix + getColumnName(field) + "."));
            }
        }
        return columns;
    }

    private Object convertValue(String value, Class<?> type) {
        if (type == int.class || type == Integer.class) return Integer.parseInt(value);
        if (type == long.class || type == Long.class)   return Long.parseLong(value);
        if (type == double.class || type == Double.class) return Double.parseDouble(value);
        if (type == boolean.class || type == Boolean.class) return Boolean.parseBoolean(value);
        if (type == String.class) return value;
        throw new RuntimeException("Неподдерживаемый тип: " + type);
    }

    private Field findField(Class<?> klass, String columnName) {
        for (Field field : klass.getDeclaredFields()) {
            if (getColumnName(field).equals(columnName)) {
                return field;
            }
        }
        throw new RuntimeException("Поле не найдено: " + columnName);
    }

    private List<String> getValues(Object obj, Class<?> klass) {
        List<String> values = new ArrayList<>();
        try {
            for (Field field : klass.getDeclaredFields()) {
                field.setAccessible(true);
                Object value = field.get(obj);
                if (isList(field.getType())) {
                    String delimiter = field.isAnnotationPresent(CsvCollection.class)
                            ? field.getAnnotation(CsvCollection.class).delimiter()
                            : "|";
                    List<?> list = (List<?>) value;
                    values.add(String.join(delimiter, list.stream().map(String::valueOf).toList()));
                } else if (isSimpleType(field.getType())) {
                    values.add(String.valueOf(value));
                } else {
                    values.addAll(getValues(value, field.getType()));
                }
            }
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        return values;
    }

    private void setValueByHeader(Object root, Class<?> klass, String header, String value) {
        try {
            if (header.contains(".")) {
                String[] parts = header.split("\\.", 2);
                Field parentField = findField(klass, parts[0]);
                parentField.setAccessible(true);
                Object nested = parentField.get(root);
                if (nested == null) {
                    nested = parentField.getType().getDeclaredConstructor().newInstance();
                    parentField.set(root, nested);
                }
                setValueByHeader(nested, parentField.getType(), parts[1], value);
            } else {
                Field field = findField(klass, header);
                field.setAccessible(true);
                if (isList(field.getType())) {
                    String delimiter = field.isAnnotationPresent(CsvCollection.class)
                            ? field.getAnnotation(CsvCollection.class).delimiter()
                            : "|";
                    ParameterizedType pt = (ParameterizedType) field.getGenericType();
                    Class<?> elementType = (Class<?>) pt.getActualTypeArguments()[0];
                    String[] parts = value.split(Pattern.quote(delimiter));
                    List<Object> list = Arrays.stream(parts)
                            .map(s -> convertValue(s, elementType))
                            .collect(Collectors.toList());
                    field.set(root, list);
                } else {
                    field.set(root, convertValue(value, field.getType()));
                }
            }
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    public <T> List<T> parseFromCsv(String filename, Class<T> klass) {
        try {
            BufferedReader reader;
            if (filename.endsWith(".zip")) {
                ZipInputStream zis = new ZipInputStream(new FileInputStream(filename));
                zis.getNextEntry();
                reader = new BufferedReader(new InputStreamReader(zis, StandardCharsets.UTF_8));
            } else if (filename.endsWith(".gz")) {
                reader = new BufferedReader(new InputStreamReader(
                        new GZIPInputStream(new FileInputStream(filename)), StandardCharsets.UTF_8));
            } else {
                reader = new BufferedReader(new InputStreamReader(
                        new FileInputStream(filename), StandardCharsets.UTF_8));
            }
            try (reader) {
                String headerLine = reader.readLine();
                String[] headers = headerLine.split(",");
                List<T> result = new ArrayList<>();
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] values = line.split(",");
                    T obj = klass.getDeclaredConstructor().newInstance();
                    for (int i = 0; i < headers.length; i++) {
                        setValueByHeader(obj, klass, headers[i], values[i]);
                    }
                    result.add(obj);
                }
                return result;
            }
        } catch (IOException | ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    public <T> void saveToCsv(String filename, Collection<T> collection, Class<T> klass) {
        try {
            BufferedWriter writer;
            if (filename.endsWith(".zip")) {
                ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(filename));
                zos.putNextEntry(new ZipEntry("data.csv"));
                writer = new BufferedWriter(new OutputStreamWriter(zos, StandardCharsets.UTF_8));
            } else if (filename.endsWith(".gz")) {
                writer = new BufferedWriter(new OutputStreamWriter(
                        new GZIPOutputStream(new FileOutputStream(filename)), StandardCharsets.UTF_8));
            } else {
                writer = new BufferedWriter(new OutputStreamWriter(
                        new FileOutputStream(filename), StandardCharsets.UTF_8));
            }
            try (writer) {
                List<String> headers = getColumns(klass, "");
                writer.write(String.join(",", headers));
                writer.newLine();
                for (T obj : collection) {
                    List<String> values = getValues(obj, klass);
                    writer.write(String.join(",", values));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
