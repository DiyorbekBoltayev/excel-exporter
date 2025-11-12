package com.excelexporter.core;

import com.excelexporter.exception.ExcelExportException;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Data structure implementation for POJO (Plain Old Java Object) data.
 * Uses reflection to extract field values via getter methods or direct field access.
 */
public class PojoDataStructure implements DataStructure {
    
    private final List<Field> fields;
    private final List<Method> getters;
    
    /**
     * Create a PojoDataStructure from a class.
     * Discovers accessible fields and getter methods.
     * 
     * @param clazz the POJO class
     */
    public PojoDataStructure(Class<?> clazz) {
        this.fields = findAccessibleFields(clazz);
        this.getters = findGetterMethods(clazz);
    }
    
    @Override
    public List<Object> extractValues(Object item) {
        List<Object> values = new ArrayList<>();
        
        // Try getters first
        for (Method getter : getters) {
            try {
                Object value = getter.invoke(item);
                values.add(value);
            } catch (Exception e) {
                throw new ExcelExportException("Failed to invoke getter: " + getter.getName(), e);
            }
        }
        
        // If no getters, use direct field access
        if (values.isEmpty()) {
            for (Field field : fields) {
                try {
                    field.setAccessible(true);
                    Object value = field.get(item);
                    values.add(value);
                } catch (Exception e) {
                    throw new ExcelExportException("Failed to access field: " + field.getName(), e);
                }
            }
        }
        
        return values;
    }
    
    @Override
    public int getColumnCount() {
        return !getters.isEmpty() ? getters.size() : fields.size();
    }
    
    /**
     * Find all accessible fields in the class hierarchy.
     */
    private List<Field> findAccessibleFields(Class<?> clazz) {
        List<Field> allFields = new ArrayList<>();
        Class<?> current = clazz;
        
        while (current != null && current != Object.class) {
            Field[] declaredFields = current.getDeclaredFields();
            for (Field field : declaredFields) {
                // Skip static and transient fields
                if (!java.lang.reflect.Modifier.isStatic(field.getModifiers()) &&
                    !java.lang.reflect.Modifier.isTransient(field.getModifiers())) {
                    allFields.add(field);
                }
            }
            current = current.getSuperclass();
        }
        
        return allFields;
    }
    
    /**
     * Find all getter methods in the class.
     * A getter is a method that starts with "get" or "is", has no parameters, and returns a value.
     */
    private List<Method> findGetterMethods(Class<?> clazz) {
        List<Method> getters = new ArrayList<>();
        Method[] methods = clazz.getMethods();
        
        for (Method method : methods) {
            String name = method.getName();
            boolean isGetter = (name.startsWith("get") || name.startsWith("is")) &&
                              method.getParameterCount() == 0 &&
                              !method.getReturnType().equals(Void.TYPE) &&
                              !name.equals("getClass");
            
            if (isGetter) {
                getters.add(method);
            }
        }
        
        return getters;
    }
}
