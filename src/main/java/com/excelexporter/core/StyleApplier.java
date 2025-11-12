package com.excelexporter.core;

import com.excelexporter.model.BorderConfig;
import com.excelexporter.model.ColumnStyle;
import com.excelexporter.model.ConditionalStyle;
import com.excelexporter.model.FontConfig;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Applies styles to Excel cells and columns.
 * Caches styles to avoid exceeding POI's 64,000 style limit.
 */
public class StyleApplier {
    
    private static final Logger log = LoggerFactory.getLogger(StyleApplier.class);
    
    private final Workbook workbook;
    private final Map<String, CellStyle> styleCache = new HashMap<>();
    
    public StyleApplier(Workbook workbook) {
        this.workbook = workbook;
    }
    
    /**
     * Apply column-level styles to a range of rows.
     */
    public void applyColumnStyles(Sheet sheet, int startRow, int endRow, Map<Integer, ColumnStyle> columnStyles) {
        if (columnStyles == null || columnStyles.isEmpty()) {
            return;
        }
        
        log.debug("Applying column styles from row {} to {}", startRow, endRow);
        
        for (Map.Entry<Integer, ColumnStyle> entry : columnStyles.entrySet()) {
            int columnIndex = entry.getKey();
            ColumnStyle style = entry.getValue();
            
            CellStyle cellStyle = createCellStyle(style);
            
            for (int rowIndex = startRow; rowIndex <= endRow; rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row != null) {
                    Cell cell = row.getCell(columnIndex);
                    if (cell != null) {
                        cell.setCellStyle(cellStyle);
                    }
                }
            }
        }
    }
    
    /**
     * Apply conditional styles based on cell values.
     */
    public void applyConditionalStyles(Sheet sheet, int startRow, int endRow, 
                                      Map<Integer, List<ConditionalStyle>> conditionalStyles) {
        if (conditionalStyles == null || conditionalStyles.isEmpty()) {
            return;
        }
        
        log.debug("Applying conditional styles from row {} to {}", startRow, endRow);
        
        for (Map.Entry<Integer, List<ConditionalStyle>> entry : conditionalStyles.entrySet()) {
            int columnIndex = entry.getKey();
            List<ConditionalStyle> styles = entry.getValue();
            
            for (int rowIndex = startRow; rowIndex <= endRow; rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row != null) {
                    Cell cell = row.getCell(columnIndex);
                    if (cell != null) {
                        applyConditionalStyle(cell, styles);
                    }
                }
            }
        }
    }
    
    /**
     * Apply the first matching conditional style to a cell.
     */
    private void applyConditionalStyle(Cell cell, List<ConditionalStyle> styles) {
        Object cellValue = getCellValue(cell);
        
        for (ConditionalStyle style : styles) {
            if (style.matches(cellValue)) {
                CellStyle cellStyle = createCellStyle(style.getStyle());
                cell.setCellStyle(cellStyle);
                break; // First match wins
            }
        }
    }
    
    /**
     * Get cell value as Object for conditional evaluation.
     */
    private Object getCellValue(Cell cell) {
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield cell.getDateCellValue();
                } else {
                    yield cell.getNumericCellValue();
                }
            }
            case BOOLEAN -> cell.getBooleanCellValue();
            case FORMULA -> cell.getCellFormula();
            default -> null;
        };
    }
    
    /**
     * Create a CellStyle from ColumnStyle configuration.
     * Uses caching to avoid style limit.
     */
    private CellStyle createCellStyle(ColumnStyle columnStyle) {
        if (columnStyle == null) {
            return null;
        }
        
        String cacheKey = generateStyleCacheKey(columnStyle);
        return styleCache.computeIfAbsent(cacheKey, k -> buildCellStyle(columnStyle));
    }
    
    /**
     * Build a new CellStyle from ColumnStyle configuration.
     */
    private CellStyle buildCellStyle(ColumnStyle columnStyle) {
        CellStyle cellStyle = workbook.createCellStyle();
        
        // Apply font
        if (columnStyle.getFont() != null) {
            Font font = createFont(columnStyle.getFont());
            cellStyle.setFont(font);
        }
        
        // Apply background color
        if (columnStyle.getBackgroundColor() != null && cellStyle instanceof XSSFCellStyle) {
            XSSFCellStyle xssfStyle = (XSSFCellStyle) cellStyle;
            xssfStyle.setFillForegroundColor(new XSSFColor(hexToRgb(columnStyle.getBackgroundColor()), null));
            xssfStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        }
        
        // Apply borders
        if (columnStyle.getBorder() != null) {
            applyBorders(cellStyle, columnStyle.getBorder());
        }
        
        // Apply number format
        if (columnStyle.getNumberFormat() != null) {
            CreationHelper createHelper = workbook.getCreationHelper();
            cellStyle.setDataFormat(createHelper.createDataFormat().getFormat(columnStyle.getNumberFormat()));
        }
        
        // Apply date format
        if (columnStyle.getDateFormat() != null) {
            CreationHelper createHelper = workbook.getCreationHelper();
            cellStyle.setDataFormat(createHelper.createDataFormat().getFormat(columnStyle.getDateFormat()));
        }
        
        // Apply alignment
        if (columnStyle.getAlignment() != null) {
            cellStyle.setAlignment(columnStyle.getAlignment());
        }
        
        if (columnStyle.getVerticalAlignment() != null) {
            cellStyle.setVerticalAlignment(columnStyle.getVerticalAlignment());
        }
        
        return cellStyle;
    }
    
    /**
     * Create a Font from FontConfig.
     */
    private Font createFont(FontConfig fontConfig) {
        Font font = workbook.createFont();
        
        if (fontConfig.getName() != null) {
            font.setFontName(fontConfig.getName());
        }
        
        if (fontConfig.getSize() != null) {
            font.setFontHeightInPoints(fontConfig.getSize());
        }
        
        font.setBold(fontConfig.isBold());
        font.setItalic(fontConfig.isItalic());
        
        if (fontConfig.getColor() != null && font instanceof XSSFFont) {
            XSSFFont xssfFont = (XSSFFont) font;
            xssfFont.setColor(new XSSFColor(hexToRgb(fontConfig.getColor()), null));
        }
        
        return font;
    }
    
    /**
     * Apply border configuration to cell style.
     */
    private void applyBorders(CellStyle cellStyle, BorderConfig borderConfig) {
        if (borderConfig.getTop() != null) {
            cellStyle.setBorderTop(borderConfig.getTop());
        }
        if (borderConfig.getBottom() != null) {
            cellStyle.setBorderBottom(borderConfig.getBottom());
        }
        if (borderConfig.getLeft() != null) {
            cellStyle.setBorderLeft(borderConfig.getLeft());
        }
        if (borderConfig.getRight() != null) {
            cellStyle.setBorderRight(borderConfig.getRight());
        }
    }
    
    /**
     * Generate a cache key for a ColumnStyle.
     */
    private String generateStyleCacheKey(ColumnStyle style) {
        return style.toString(); // Lombok @Value generates good hashCode/toString
    }
    
    /**
     * Convert hex color string to RGB byte array.
     */
    private byte[] hexToRgb(String hex) {
        if (hex.startsWith("#")) {
            hex = hex.substring(1);
        }
        
        int r = Integer.parseInt(hex.substring(0, 2), 16);
        int g = Integer.parseInt(hex.substring(2, 4), 16);
        int b = Integer.parseInt(hex.substring(4, 6), 16);
        
        return new byte[]{(byte) r, (byte) g, (byte) b};
    }
    
    /**
     * Get the number of cached styles.
     */
    public int getCacheSize() {
        return styleCache.size();
    }
}
