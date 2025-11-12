package com.excelexporter.core;

import com.excelexporter.exception.ExcelExportException;
import com.excelexporter.model.ExportOptions;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

/**
 * Core component for writing data to Excel sheets.
 * Handles placeholders, headers, data rows, and footers.
 */
public class DataWriter {
    
    private static final Logger log = LoggerFactory.getLogger(DataWriter.class);
    
    private final Workbook workbook;
    private final Sheet sheet;
    private final TypeDetector typeDetector;
    private final CellValueWriter cellValueWriter;
    private final FormulaGenerator formulaGenerator;
    private final StyleApplier styleApplier;
    
    /**
     * Create a DataWriter for the given workbook.
     * 
     * @param workbook the workbook to write to
     */
    public DataWriter(Workbook workbook) {
        this.workbook = workbook;
        this.sheet = workbook.getSheetAt(0); // Use first sheet by default
        this.typeDetector = new TypeDetector();
        this.cellValueWriter = new CellValueWriter();
        this.formulaGenerator = new FormulaGenerator();
        this.styleApplier = new StyleApplier(workbook);
    }
    
    /**
     * Write data to sheet starting from specified row.
     * Executes in order: placeholders -&gt; headers -&gt; data -&gt; footer.
     * 
     * @param data list of data items
     * @param startRow starting row index (0-based)
     * @param startColumn starting column index (0-based)
     * @param options export options (can be null)
     */
    public void writeData(List<?> data, int startRow, int startColumn, ExportOptions options) {
        log.info("Writing data: {} rows, starting at row {}, column {}", data.size(), startRow, startColumn);
        
        // 1. Write placeholders if provided
        if (options != null && options.getPlaceholders() != null) {
            writePlaceholders(options.getPlaceholders());
        }
        
        // 2. Write headers if provided
        if (options != null && options.getHeaders() != null) {
            writeHeaders(options.getHeaders(), startRow - 1, startColumn);
        }
        
        // 3. Detect data structure
        DataStructure structure = typeDetector.detectStructure(data);
        log.debug("Detected data structure: {}", structure.getClass().getSimpleName());
        
        // 4. Write data rows
        int currentRow = startRow;
        for (Object item : data) {
            writeDataRow(item, currentRow++, startColumn, structure);
        }
        
        int lastDataRow = currentRow - 1;
        
        // 5. Apply column styles if configured
        if (options != null && options.getColumnStyles() != null) {
            styleApplier.applyColumnStyles(sheet, startRow, lastDataRow, options.getColumnStyles());
        }
        
        // 6. Apply conditional styles if configured
        if (options != null && options.getConditionalStyles() != null) {
            styleApplier.applyConditionalStyles(sheet, startRow, lastDataRow, options.getConditionalStyles());
        }
        
        // 7. Write footer if configured
        if (options != null && options.getFooterConfig() != null) {
            writeFooter(options.getFooterConfig(), currentRow, startRow, startColumn);
        }
        
        log.info("Data writing completed: {} rows written", data.size());
    }
    
    /**
     * Write placeholder values to specific cells.
     */
    private void writePlaceholders(Map<String, Object> placeholders) {
        log.debug("Writing {} placeholders", placeholders.size());
        
        for (Map.Entry<String, Object> entry : placeholders.entrySet()) {
            try {
                CellReference cellRef = new CellReference(entry.getKey());
                Cell cell = getOrCreateCell(cellRef.getRow(), cellRef.getCol());
                cellValueWriter.writeValue(cell, entry.getValue());
                
                log.debug("Placeholder written: {} = {}", entry.getKey(), entry.getValue());
            } catch (Exception e) {
                throw ExcelExportException.builder()
                        .message("Failed to write placeholder: " + entry.getKey())
                        .cellReference(entry.getKey())
                        .cause(e)
                        .build();
            }
        }
    }
    
    /**
     * Write header row.
     */
    private void writeHeaders(List<String> headers, int headerRow, int startColumn) {
        log.debug("Writing {} headers at row {}", headers.size(), headerRow);
        
        Row row = getOrCreateRow(headerRow);
        
        for (int i = 0; i < headers.size(); i++) {
            Cell cell = getOrCreateCell(row, startColumn + i);
            cell.setCellValue(headers.get(i));
        }
    }
    
    /**
     * Write a single data row.
     */
    private void writeDataRow(Object item, int rowIndex, int startColumn, DataStructure structure) {
        try {
            Row row = getOrCreateRow(rowIndex);
            List<Object> values = structure.extractValues(item);
            
            for (int i = 0; i < values.size(); i++) {
                Cell cell = getOrCreateCell(row, startColumn + i);
                cellValueWriter.writeValue(cell, values.get(i));
            }
        } catch (Exception e) {
            throw ExcelExportException.builder()
                    .message("Failed to write data row")
                    .rowNumber(rowIndex)
                    .cause(e)
                    .build();
        }
    }
    
    /**
     * Write footer row with formulas.
     */
    private void writeFooter(com.excelexporter.model.FooterConfig footerConfig, 
                            int footerRow, int dataStartRow, int startColumn) {
        log.debug("Writing footer at row {}", footerRow);
        
        formulaGenerator.generateFooter(sheet, footerRow, dataStartRow, startColumn, footerConfig);
        
        // Apply footer style if configured
        if (footerConfig.getFooterStyle() != null) {
            Map<Integer, com.excelexporter.model.ColumnStyle> footerStyles = new java.util.HashMap<>();
            for (Integer columnIndex : footerConfig.getFormulas().keySet()) {
                footerStyles.put(startColumn + columnIndex, footerConfig.getFooterStyle());
            }
            styleApplier.applyColumnStyles(sheet, footerRow, footerRow, footerStyles);
        }
    }
    
    /**
     * Get or create a cell at the specified position.
     */
    private Cell getOrCreateCell(int rowIndex, int columnIndex) {
        Row row = getOrCreateRow(rowIndex);
        return getOrCreateCell(row, columnIndex);
    }
    
    /**
     * Get or create a cell in the specified row.
     */
    private Cell getOrCreateCell(Row row, int columnIndex) {
        Cell cell = row.getCell(columnIndex);
        if (cell == null) {
            cell = row.createCell(columnIndex);
        }
        return cell;
    }
    
    /**
     * Get or create a row at the specified index.
     */
    private Row getOrCreateRow(int rowIndex) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            row = sheet.createRow(rowIndex);
        }
        return row;
    }
}
