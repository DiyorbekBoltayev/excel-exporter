package com.excelexporter.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Data structure implementation for Object array data.
 * Extracts values by array index.
 */
public class ArrayDataStructure implements DataStructure {
    
    private final int columnCount;
    
    /**
     * Create an ArrayDataStructure from a sample array.
     * 
     * @param sample sample array to determine column count
     */
    public ArrayDataStructure(Object[] sample) {
        this.columnCount = sample.length;
    }
    
    @Override
    public List<Object> extractValues(Object item) {
        if (!(item instanceof Object[])) {
            throw new IllegalArgumentException("Expected Object[] but got " + item.getClass().getName());
        }
        
        Object[] array = (Object[]) item;
        return new ArrayList<>(Arrays.asList(array));
    }
    
    @Override
    public int getColumnCount() {
        return columnCount;
    }
}
