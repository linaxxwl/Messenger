package com.example.messenger;

public class Transform {
    public static int parseIntOrDefault(String whatParse, int defaultValue) {
        int parse;
        // проверяем на возможность перевода
        try {
            parse = Integer.parseInt(whatParse);
        } catch (NumberFormatException e) {
            // устанавливаем defaultValue, если не получилось
            parse = defaultValue;
        }
        return parse;
    }
}