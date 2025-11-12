package com.excelexporter.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Data structure implementation for Map-based data.
 * Extracts values based on key order from the first map.
 */
public class MapDataStructure implements DataStructure {
    
    private final List<String> keys;
    
    /**
     * Create a MapDataStructure from a sample map.
     * The key order from the sample is preserved for all subsequent extractions.
     * 
     * @param sample sample map to determine key order
     */
    public MapDataStructure(Map<?, ?> sample) {
        this.keys = new ArrayList<>();
        for (Object key : sample.keySet()) {
            this.keys.add(key.toString());
        }
    }
    
    @Override
    public List<Object> extractValues(Object item) {
        if (!(item instanceof Map)) {
            throw new IllegalArgumentException("Expected Map but got " + item.getClass().getName());
        }
        
        Map<?, ?> map = (Map<?, ?>) item;
        List<Object> values = new ArrayList<>(keys.size());
        
        for (String key : keys) {
            values.add(map.get(key));
        }
        
        return values;
    }
    
    @Override
    public int getColumnCount() {
        return keys.size();
    }
    
    /**
     * Get the list of keys in order.
     */
    public List<String> getKeys() {
        return new ArrayList<>(keys);
    }
}
