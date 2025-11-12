package com.excelexporter.model;

import lombok.Builder;
import lombok.Value;
import org.apache.poi.ss.usermodel.BorderStyle;

/**
 * Border configuration for cell styling.
 */
@Value
@Builder
public class BorderConfig {
    
    /**
     * Border style for top border.
     */
    BorderStyle top;
    
    /**
     * Border style for bottom border.
     */
    BorderStyle bottom;
    
    /**
     * Border style for left border.
     */
    BorderStyle left;
    
    /**
     * Border style for right border.
     */
    BorderStyle right;
    
    /**
     * Border color in hex format (e.g., "000000" for black).
     */
    String color;
}
