package com.excelexporter.core;

import com.excelexporter.model.FooterConfig;
import com.excelexporter.model.FormulaType;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * Generates Excel formulas for footer rows.
 * Supports SUM, AVERAGE, COUNT, MIN, and MAX formulas.
 */
public class FormulaGenerator {
    
    private static final Logger log = LoggerFactory.getLogger(FormulaGenerator.class);
    
    /**
     * Generate footer row with formulas.
     * 
     * @param sheet the worksheet
     * @param footerRow the row index for footer
     * @param dataStartRow the first data row index
     * @param startColumn the starting column index
     * @param config footer configuration
     */
    public void generateFooter(Sheet sheet, int footerRow, int dataStartRow, int startColumn, FooterConfig config) {
        if (config == null || config.getFormulas() == null || config.getFormulas().isEmpty()) {
            return;
        }
        
        log.debug("Generating footer at row {} with {} formulas", footerRow, config.getFormulas().size());
        
        Row footer = sheet.getRow(footerRow);
        if (footer == null) {
            footer = sheet.createRow(footerRow);
        }
        
        for (Map.Entry<Integer, FormulaType> entry : config.getFormulas().entrySet()) {
            int columnIndex = startColumn + entry.getKey();
            FormulaType formulaType = entry.getValue();
            
            Cell cell = footer.getCell(columnIndex);
            if (cell == null) {
                cell = footer.createCell(columnIndex);
            }
            
            String formula = buildFormula(formulaType, columnIndex, dataStartRow, footerRow - 1);
            cell.setCellFormula(formula);
            
            log.debug("Added {} formula at column {}: {}", formulaType, columnIndex, formula);
        }
    }
    
    /**
     * Build a formula string for the specified type and range.
     * 
     * @param type formula type
     * @param columnIndex column index
     * @param startRow first data row
     * @param endRow last data row
     * @return formula string
     */
    private String buildFormula(FormulaType type, int columnIndex, int startRow, int endRow) {
        String columnLetter = CellReference.convertNumToColString(columnIndex);
        String range = columnLetter + (startRow + 1) + ":" + columnLetter + (endRow + 1);
        
        return switch (type) {
            case SUM -> "SUM(" + range + ")";
            case AVERAGE -> "AVERAGE(" + range + ")";
            case COUNT -> "COUNT(" + range + ")";
            case MIN -> "MIN(" + range + ")";
            case MAX -> "MAX(" + range + ")";
        };
    }
}
