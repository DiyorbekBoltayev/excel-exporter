package com.excelexporter.core;

import java.util.List;

/**
 * Interface for extracting values from different data structures.
 * Implementations handle Map, Object[], and POJO types.
 */
public interface DataStructure {
    
    /**
     * Extract values from a data item in column order.
     * 
     * @param item the data item (Map, Object[], or POJO)
     * @return list of values in column order
     */
    List<Object> extractValues(Object item);
    
    /**
     * Get the number of columns in this data structure.
     * 
     * @return column count
     */
    int getColumnCount();
}
