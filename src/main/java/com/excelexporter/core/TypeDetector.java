package com.excelexporter.core;

import com.excelexporter.exception.ExcelExportException;

import java.util.List;
import java.util.Map;

/**
 * Detects the data structure type from a list of data items.
 * Supports Map, Object[], and POJO types.
 */
public class TypeDetector {
    
    /**
     * Detect the data structure from the first element of the list.
     * 
     * @param data list of data items
     * @return DataStructure implementation for the detected type
     * @throws ExcelExportException if data is null, empty, or unsupported type
     */
    public DataStructure detectStructure(List<?> data) {
        if (data == null || data.isEmpty()) {
            throw new ExcelExportException("Data list is empty or null");
        }
        
        Object first = data.get(0);
        
        if (first == null) {
            throw new ExcelExportException("First data item is null, cannot detect structure");
        }
        
        // Detect Map
        if (first instanceof Map) {
            return new MapDataStructure((Map<?, ?>) first);
        }
        
        // Detect Object array
        if (first instanceof Object[]) {
            return new ArrayDataStructure((Object[]) first);
        }
        
        // Default to POJO
        return new PojoDataStructure(first.getClass());
    }
}
