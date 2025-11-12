package com.excelexporter;

import com.excelexporter.core.DataWriter;
import com.excelexporter.core.TemplateLoader;
import com.excelexporter.exception.ExcelExportException;
import com.excelexporter.model.ExportOptions;
import org.apache.poi.ss.usermodel.Workbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

/**
 * Main facade for Excel export operations.
 * Provides static methods for simple and advanced export scenarios.
 * 
 * <p>Minimal usage example:</p>
 * <pre>
 * List&lt;InvoiceDto&gt; invoices = invoiceService.getInvoices();
 * byte[] excel = ExcelExporter.export("templates/invoice-template.xlsx", invoices, 6);
 * </pre>
 * 
 * <p>Advanced usage with options:</p>
 * <pre>
 * ExportOptions options = ExportOptions.builder()
 *     .placeholder("B2", "Toshkent viloyati")
 *     .placeholder("B3", LocalDate.now())
 *     .footerConfig(FooterConfig.builder()
 *         .formula(3, FormulaType.SUM)
 *         .build())
 *     .build();
 * 
 * byte[] excel = ExcelExporter.export("templates/report-template.xlsx", data, 8, options);
 * </pre>
 */
public class ExcelExporter {
    
    private static final Logger log = LoggerFactory.getLogger(ExcelExporter.class);
    private static final TemplateLoader templateLoader = new TemplateLoader();
    
    /**
     * Export data to Excel using minimal parameters.
     * 
     * @param templatePath path to Excel template file (classpath or file system)
     * @param data list of data items (Map, Object[], or POJO)
     * @param startRow row number to start writing data (1-based, e.g., 6 means row 6)
     * @return Excel file as byte array
     * @throws ExcelExportException if export fails
     */
    public static byte[] export(String templatePath, List<?> data, int startRow) {
        return export(templatePath, data, startRow, null);
    }
    
    /**
     * Export data to Excel with optional configuration.
     * 
     * @param templatePath path to Excel template file (classpath or file system)
     * @param data list of data items (Map, Object[], or POJO)
     * @param startRow row number to start writing data (1-based, e.g., 6 means row 6)
     * @param options optional export configuration (can be null)
     * @return Excel file as byte array
     * @throws ExcelExportException if export fails
     */
    public static byte[] export(String templatePath, List<?> data, int startRow, ExportOptions options) {
        log.info("Starting export: template={}, dataSize={}, startRow={}", templatePath, data.size(), startRow);
        
        // Validate inputs
        validateInputs(templatePath, data, startRow);
        
        // Determine start column
        int startColumn = (options != null && options.getStartColumn() != null) 
                ? options.getStartColumn() 
                : 0;
        
        Workbook workbook = null;
        try {
            // Load template
            workbook = templateLoader.loadTemplate(templatePath);
            
            // Write data
            DataWriter dataWriter = new DataWriter(workbook);
            dataWriter.writeData(data, startRow - 1, startColumn, options); // Convert to 0-based index
            
            // Generate output
            byte[] result = generateOutput(workbook);
            
            log.info("Export completed successfully: {} bytes", result.length);
            return result;
            
        } catch (ExcelExportException e) {
            log.error("Export failed", e);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during export", e);
            throw new ExcelExportException("Unexpected error during export: " + e.getMessage(), e);
        } finally {
            closeWorkbook(workbook);
        }
    }
    
    /**
     * Validate export inputs.
     */
    private static void validateInputs(String templatePath, List<?> data, int startRow) {
        if (templatePath == null || templatePath.trim().isEmpty()) {
            throw new ExcelExportException("Template path cannot be null or empty");
        }
        
        if (data == null) {
            throw new ExcelExportException("Data list cannot be null");
        }
        
        if (data.isEmpty()) {
            throw new ExcelExportException("Data list cannot be empty");
        }
        
        if (startRow < 1) {
            throw ExcelExportException.builder()
                    .message("Start row must be >= 1, got: " + startRow)
                    .rowNumber(startRow)
                    .build();
        }
    }
    
    /**
     * Generate byte array output from workbook.
     */
    private static byte[] generateOutput(Workbook workbook) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException e) {
            throw new ExcelExportException("Failed to generate output", e);
        }
    }
    
    /**
     * Close workbook quietly.
     */
    private static void closeWorkbook(Workbook workbook) {
        if (workbook != null) {
            try {
                workbook.close();
            } catch (IOException e) {
                log.warn("Failed to close workbook", e);
            }
        }
    }
    
    /**
     * Create a builder for complex export scenarios.
     * 
     * @return ExportBuilder instance
     */
    public static ExportBuilder builder() {
        return new ExportBuilder();
    }
    
    /**
     * Builder for complex export scenarios with fluent API.
     */
    public static class ExportBuilder {
        private String templatePath;
        private List<?> data;
        private int startRow;
        private ExportOptions.ExportOptionsBuilder optionsBuilder = ExportOptions.builder();
        
        /**
         * Set template path.
         * @param templatePath path to template file
         * @return this builder
         */
        public ExportBuilder templatePath(String templatePath) {
            this.templatePath = templatePath;
            return this;
        }
        
        /**
         * Set data list.
         * @param data list of data items
         * @return this builder
         */
        public ExportBuilder data(List<?> data) {
            this.data = data;
            return this;
        }
        
        /**
         * Set start row.
         * @param startRow row number to start writing data
         * @return this builder
         */
        public ExportBuilder startRow(int startRow) {
            this.startRow = startRow;
            return this;
        }
        
        /**
         * Set start column by index.
         * @param startColumn column index (0-based)
         * @return this builder
         */
        public ExportBuilder startColumn(int startColumn) {
            this.optionsBuilder.startColumn(startColumn);
            return this;
        }
        
        /**
         * Set start column by letter.
         * @param columnLetter column letter (e.g., "B")
         * @return this builder
         */
        public ExportBuilder startColumn(String columnLetter) {
            this.optionsBuilder.startColumn(columnLetter);
            return this;
        }
        
        /**
         * Add a placeholder.
         * @param cellRef cell reference (e.g., "B2")
         * @param value value to write
         * @return this builder
         */
        public ExportBuilder placeholder(String cellRef, Object value) {
            this.optionsBuilder.placeholder(cellRef, value);
            return this;
        }
        
        /**
         * Set headers from varargs.
         * @param headers header strings
         * @return this builder
         */
        public ExportBuilder headers(String... headers) {
            this.optionsBuilder.headers(headers);
            return this;
        }
        
        /**
         * Set headers from list.
         * @param headers list of header strings
         * @return this builder
         */
        public ExportBuilder headers(List<String> headers) {
            this.optionsBuilder.headers(headers);
            return this;
        }
        
        /**
         * Merge with existing options.
         * @param options export options to merge
         * @return this builder
         */
        public ExportBuilder options(ExportOptions options) {
            // Merge with existing options builder
            if (options != null) {
                if (options.getStartColumn() != null) {
                    this.optionsBuilder.startColumn(options.getStartColumn().intValue());
                }
                if (options.getPlaceholders() != null) {
                    this.optionsBuilder.placeholders(options.getPlaceholders());
                }
                if (options.getHeaders() != null) {
                    this.optionsBuilder.headers(options.getHeaders());
                }
                if (options.getColumnStyles() != null) {
                    this.optionsBuilder.columnStyles(options.getColumnStyles());
                }
                if (options.getConditionalStyles() != null) {
                    this.optionsBuilder.conditionalStyles(options.getConditionalStyles());
                }
                if (options.getFooterConfig() != null) {
                    this.optionsBuilder.footerConfig(options.getFooterConfig());
                }
                this.optionsBuilder.largeDataset(options.isLargeDataset());
                this.optionsBuilder.rowAccessWindowSize(options.getRowAccessWindowSize());
            }
            return this;
        }
        
        /**
         * Execute the export and return byte array.
         * 
         * @return Excel file as byte array
         */
        public byte[] execute() {
            ExportOptions options = optionsBuilder.build();
            return export(templatePath, data, startRow, options);
        }
    }
}
