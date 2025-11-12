package com.excelexporter.model;

import lombok.Builder;
import lombok.Value;

/**
 * Font configuration for cell styling.
 */
@Value
@Builder
public class FontConfig {
    
    /**
     * Font name (e.g., "Arial", "Calibri").
     */
    String name;
    
    /**
     * Font size in points.
     */
    @Builder.Default
    Short size = 11;
    
    /**
     * Bold flag.
     */
    @Builder.Default
    boolean bold = false;
    
    /**
     * Italic flag.
     */
    @Builder.Default
    boolean italic = false;
    
    /**
     * Font color in hex format (e.g., "FF0000" for red).
     */
    String color;
}
