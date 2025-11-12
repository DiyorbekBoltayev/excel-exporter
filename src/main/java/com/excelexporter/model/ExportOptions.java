package com.excelexporter.model;

import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.Map;

/**
 * Immutable configuration options for Excel export operations.
 * Use the builder pattern to create instances with optional parameters.
 * 
 * <p>Example usage:</p>
 * <pre>
 * ExportOptions options = ExportOptions.builder()
 *     .startColumn(1)
 *     .placeholder("B2", "Toshkent viloyati")
 *     .headers("ID", "Name", "Amount")
 *     .build();
 * </pre>
 */
@Value
@Builder
public class ExportOptions {
    
    /**
     * Starting column index (0-based). Default is 0 (column A).
     */
    Integer startColumn;
    
    /**
     * Map of cell references to values for template placeholders.
     * Example: {"B2": "Toshkent viloyati", "B3": LocalDate.now()}
     */
    Map<String, Object> placeholders;
    
    /**
     * List of header column names to override template headers.
     * If null, template headers are preserved.
     */
    List<String> headers;
    
    /**
     * Map of column index to ColumnStyle for custom styling.
     */
    Map<Integer, ColumnStyle> columnStyles;
    
    /**
     * Map of column index to list of conditional styles.
     */
    Map<Integer, List<ConditionalStyle>> conditionalStyles;
    
    /**
     * Footer configuration for formulas and totals.
     */
    FooterConfig footerConfig;
    
    /**
     * Flag to enable large dataset mode (uses SXSSFWorkbook).
     * Default is false.
     */
    @Builder.Default
    boolean largeDataset = false;
    
    /**
     * Row access window size for SXSSFWorkbook.
     * Only used when largeDataset is true. Default is 100.
     */
    @Builder.Default
    int rowAccessWindowSize = 100;
    
    /**
     * Custom builder to support additional convenience methods.
     */
    public static class ExportOptionsBuilder {
        
        /**
         * Set start column by index (0-based).
         * 
         * @param columnIndex column index (0 = A, 1 = B, etc.)
         * @return this builder
         */
        public ExportOptionsBuilder startColumn(int columnIndex) {
            this.startColumn = columnIndex;
            return this;
        }
        
        /**
         * Set start column by letter (e.g., "B" for column 1).
         * 
         * @param columnLetter column letter
         * @return this builder
         */
        public ExportOptionsBuilder startColumn(String columnLetter) {
            if (columnLetter == null || columnLetter.isEmpty()) {
                throw new IllegalArgumentException("Column letter cannot be null or empty");
            }
            this.startColumn = columnLetterToIndex(columnLetter);
            return this;
        }
        
        /**
         * Add a single placeholder.
         * 
         * @param cellRef cell reference (e.g., "B2")
         * @param value value to write
         * @return this builder
         */
        public ExportOptionsBuilder placeholder(String cellRef, Object value) {
            if (this.placeholders == null) {
                this.placeholders = new java.util.HashMap<>();
            }
            this.placeholders.put(cellRef, value);
            return this;
        }
        
        /**
         * Set headers from varargs.
         * 
         * @param headers header strings
         * @return this builder
         */
        public ExportOptionsBuilder headers(String... headers) {
            if (headers != null && headers.length > 0) {
                this.headers = java.util.Arrays.asList(headers);
            }
            return this;
        }
        
        /**
         * Set headers from list.
         * 
         * @param headers list of header strings
         * @return this builder
         */
        public ExportOptionsBuilder headers(java.util.List<String> headers) {
            this.headers = headers;
            return this;
        }
        
        /**
         * Add a column style.
         * 
         * @param columnIndex column index
         * @param style column style
         * @return this builder
         */
        public ExportOptionsBuilder columnStyle(int columnIndex, ColumnStyle style) {
            if (this.columnStyles == null) {
                this.columnStyles = new java.util.HashMap<>();
            }
            this.columnStyles.put(columnIndex, style);
            return this;
        }
        
        /**
         * Add a conditional style for a column.
         * 
         * @param columnIndex column index
         * @param style conditional style
         * @return this builder
         */
        public ExportOptionsBuilder conditionalStyle(int columnIndex, ConditionalStyle style) {
            if (this.conditionalStyles == null) {
                this.conditionalStyles = new java.util.HashMap<>();
            }
            this.conditionalStyles.computeIfAbsent(columnIndex, k -> new java.util.ArrayList<>()).add(style);
            return this;
        }
        
        private int columnLetterToIndex(String columnLetter) {
            int result = 0;
            for (int i = 0; i < columnLetter.length(); i++) {
                result = result * 26 + (columnLetter.charAt(i) - 'A' + 1);
            }
            return result - 1;
        }
    }
}
