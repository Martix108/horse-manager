package Stadnina.util;

import java.lang.reflect.Field;

public class ValidatorUtil {
    public static void validate(Object obj) throws IllegalArgumentException, IllegalAccessException {
        for (Field f : obj.getClass().getDeclaredFields()) {
            if (f.isAnnotationPresent(NotEmpty.class)) {
                f.setAccessible(true);
                Object value = f.get(obj);
                if (value == null || value.toString().isBlank()) {
                    throw new IllegalArgumentException(f.getName() + " nie może być puste");
                }
            }
        }
    }
}