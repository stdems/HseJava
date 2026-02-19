package com.homework.task5;

public class SerializerFactory {
    public static ArraySerializer forFormat(String format) {
        if (format == null) throw new IllegalArgumentException();
        String f = format.trim().toLowerCase();
        String rashir = f;

        int dot = f.lastIndexOf('.');
        if (dot >= 0 && dot < f.length() - 1) {
            rashir = f.substring(dot + 1);
        }

        return switch (rashir) {
            case "csv" -> new CsvArraySerializer();
            case "json" -> new JsonArraySerializer();
            case "xml" -> new XmlArraySerializer();
            case "bin" -> new BinaryArraySerializer();
            default -> throw new IllegalArgumentException("Format not finded: " + format);
        };
    }
}