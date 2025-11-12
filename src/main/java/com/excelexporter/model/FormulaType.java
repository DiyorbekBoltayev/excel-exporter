package com.excelexporter.model;

/**
 * Supported formula types for footer calculations.
 */
public enum FormulaType {
    /**
     * Sum of all values in the column.
     */
    SUM,
    
    /**
     * Average of all values in the column.
     */
    AVERAGE,
    
    /**
     * Count of non-empty cells in the column.
     */
    COUNT,
    
    /**
     * Minimum value in the column.
     */
    MIN,
    
    /**
     * Maximum value in the column.
     */
    MAX
}
