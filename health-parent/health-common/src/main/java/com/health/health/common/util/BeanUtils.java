package com.health.health.common.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cglib.beans.BeanCopier;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 对象转换工具类
 */
@Slf4j
public class BeanUtils extends org.springframework.beans.BeanUtils {

    private static final Map<String, BeanCopier> COPIER_CACHE = new ConcurrentHashMap<>();

    /**
     * 复制对象属性
     */
    public static void copyProperties(Object source, Object target) {
        if (source == null || target == null) {
            return;
        }
        try {
            org.springframework.beans.BeanUtils.copyProperties(source, target);
        } catch (Exception e) {
            log.error("Bean copy failed", e);
        }
    }

    /**
     * 使用BeanCopier复制对象属性（性能更好）
     */
    public static <T> T copy(Object source, Class<T> targetClass) {
        if (source == null) {
            return null;
        }
        try {
            T target = targetClass.getDeclaredConstructor().newInstance();
            String key = source.getClass().getName() + "->" + targetClass.getName();
            BeanCopier copier = COPIER_CACHE.computeIfAbsent(
                key,
                k -> BeanCopier.create(source.getClass(), targetClass, false)
            );
            copier.copy(source, target, null);
            return target;
        } catch (Exception e) {
            log.error("Bean copy failed", e);
            return null;
        }
    }

    /**
     * 列表对象转换
     */
    public static <S, T> List<T> copyList(List<S> sourceList, Class<T> targetClass) {
        if (sourceList == null || sourceList.isEmpty()) {
            return new ArrayList<>();
        }
        List<T> targetList = new ArrayList<>(sourceList.size());
        for (S source : sourceList) {
            T target = copy(source, targetClass);
            if (target != null) {
                targetList.add(target);
            }
        }
        return targetList;
    }

    /**
     * 将Map转换为对象
     */
    public static <T> T mapToBean(Map<String, Object> map, Class<T> beanClass) {
        if (map == null || map.isEmpty()) {
            return null;
        }
        try {
            T bean = beanClass.getDeclaredConstructor().newInstance();
            for (Map.Entry<String, Object> entry : map.entrySet()) {
                String fieldName = entry.getKey();
                Object value = entry.getValue();
                try {
                    Field field = getField(beanClass, fieldName);
                    if (field != null) {
                        field.setAccessible(true);
                        if (value != null) {
                            value = convertValue(value, field.getType());
                        }
                        field.set(bean, value);
                    }
                } catch (Exception e) {
                    log.debug("Field not found: {}", fieldName);
                }
            }
            return bean;
        } catch (Exception e) {
            log.error("Map to bean conversion failed", e);
            return null;
        }
    }

    /**
     * 将对象转换为Map
     */
    public static Map<String, Object> beanToMap(Object bean) {
        if (bean == null) {
            return new HashMap<>();
        }
        Map<String, Object> map = new HashMap<>();
        try {
            Field[] fields = bean.getClass().getDeclaredFields();
            for (Field field : fields) {
                field.setAccessible(true);
                Object value = field.get(bean);
                if (value != null) {
                    map.put(field.getName(), value);
                }
            }
        } catch (IllegalAccessException e) {
            log.error("Bean to map conversion failed", e);
        }
        return map;
    }

    /**
     * 获取字段（包括父类）
     */
    private static Field getField(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        Class<?> currentClass = clazz;
        while (currentClass != null && currentClass != Object.class) {
            try {
                return currentClass.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                currentClass = currentClass.getSuperclass();
            }
        }
        throw new NoSuchFieldException(fieldName);
    }

    /**
     * 类型转换
     */
    private static Object convertValue(Object value, Class<?> targetType) {
        if (value == null || targetType.isAssignableFrom(value.getClass())) {
            return value;
        }
        try {
            if (targetType == String.class) {
                return value.toString();
            }
            if (targetType == Integer.class || targetType == int.class) {
                if (value instanceof Number) {
                    return ((Number) value).intValue();
                }
                return Integer.parseInt(value.toString());
            }
            if (targetType == Long.class || targetType == long.class) {
                if (value instanceof Number) {
                    return ((Number) value).longValue();
                }
                return Long.parseLong(value.toString());
            }
            if (targetType == Double.class || targetType == double.class) {
                if (value instanceof Number) {
                    return ((Number) value).doubleValue();
                }
                return Double.parseDouble(value.toString());
            }
            if (targetType == Boolean.class || targetType == boolean.class) {
                if (value instanceof Boolean) {
                    return value;
                }
                if (value instanceof Number) {
                    return ((Number) value).intValue() != 0;
                }
                return Boolean.parseBoolean(value.toString());
            }
            return value;
        } catch (Exception e) {
            log.warn("Type conversion failed: {} -> {}", value.getClass(), targetType);
            return null;
        }
    }

    private BeanUtils() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
