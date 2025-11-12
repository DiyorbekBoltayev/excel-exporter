package com.excelexporter.model;

import lombok.Builder;
import lombok.Value;

import java.util.Map;

/**
 * Configuration for footer row with formulas and styling.
 * 
 * <p>Example usage:</p>
 * <pre>
 * FooterConfig footer = FooterConfig.builder()
 *     .formula(3, FormulaType.SUM)
 *     .formula(4, FormulaType.AVERAGE)
 *     .footerStyle(ColumnStyle.builder().font(FontConfig.builder().bold(true).build()).build())
 *     .build();
 * </pre>
 */
@Value
@Builder
public class FooterConfig {
    
    /**
     * Map of column index to formula type.
     * The column index is relative to the data start column.
     */
    Map<Integer, FormulaType> formulas;
    
    /**
     * Optional style to apply to footer cells.
     */
    ColumnStyle footerStyle;
    
    /**
     * Custom builder to support convenience methods.
     */
    public static class FooterConfigBuilder {
        
        /**
         * Add a formula for a specific column.
         * 
         * @param columnIndex column index (relative to data start column)
         * @param formulaType type of formula (SUM, AVERAGE, etc.)
         * @return this builder
         */
        public FooterConfigBuilder formula(int columnIndex, FormulaType formulaType) {
            if (this.formulas == null) {
                this.formulas = new java.util.HashMap<>();
            }
            this.formulas.put(columnIndex, formulaType);
            return this;
        }
    }
}
