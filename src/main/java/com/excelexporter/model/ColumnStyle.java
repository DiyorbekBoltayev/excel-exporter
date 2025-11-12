package com.excelexporter.model;

import lombok.Builder;
import lombok.Value;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;

/**
 * Style configuration for a column.
 * 
 * <p>Example usage:</p>
 * <pre>
 * ColumnStyle style = ColumnStyle.builder()
 *     .font(FontConfig.builder().bold(true).size((short) 12).build())
 *     .backgroundColor("FFFF00")
 *     .alignment(HorizontalAlignment.CENTER)
 *     .build();
 * </pre>
 */
@Value
@Builder
public class ColumnStyle {
    
    /**
     * Font configuration.
     */
    FontConfig font;
    
    /**
     * Background color in hex format (e.g., "FFFF00" for yellow).
     */
    String backgroundColor;
    
    /**
     * Border configuration.
     */
    BorderConfig border;
    
    /**
     * Number format for numeric cells (e.g., "#,##0.00").
     */
    String numberFormat;
    
    /**
     * Date format for date cells (e.g., "dd/MM/yyyy").
     */
    String dateFormat;
    
    /**
     * Horizontal alignment.
     */
    HorizontalAlignment alignment;
    
    /**
     * Vertical alignment.
     */
    VerticalAlignment verticalAlignment;
}
