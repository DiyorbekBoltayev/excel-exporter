package com.excelexporter.core;

import org.apache.poi.ss.usermodel.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Writes values to Excel cells with automatic type detection and formatting.
 * Supports String, Number, Boolean, Date, LocalDate, and LocalDateTime types.
 */
public class CellValueWriter {
    
    private final Map<String, CellStyle> dateStyleCache = new HashMap<>();
    
    /**
     * Write a value to a cell with automatic type detection.
     * 
     * @param cell the target cell
     * @param value the value to write (can be null)
     */
    public void writeValue(Cell cell, Object value) {
        if (value == null) {
            cell.setBlank();
            return;
        }
        
        if (value instanceof String) {
            cell.setCellValue((String) value);
        } else if (value instanceof Integer) {
            cell.setCellValue(((Integer) value).doubleValue());
        } else if (value instanceof Long) {
            cell.setCellValue(((Long) value).doubleValue());
        } else if (value instanceof Double) {
            cell.setCellValue((Double) value);
        } else if (value instanceof Float) {
            cell.setCellValue(((Float) value).doubleValue());
        } else if (value instanceof BigDecimal) {
            cell.setCellValue(((BigDecimal) value).doubleValue());
        } else if (value instanceof Boolean) {
            cell.setCellValue((Boolean) value);
        } else if (value instanceof Date) {
            cell.setCellValue((Date) value);
            applyCellStyle(cell, getDateCellStyle(cell.getSheet().getWorkbook(), "dd/MM/yyyy"));
        } else if (value instanceof LocalDate) {
            LocalDate localDate = (LocalDate) value;
            Date date = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
            cell.setCellValue(date);
            applyCellStyle(cell, getDateCellStyle(cell.getSheet().getWorkbook(), "dd/MM/yyyy"));
        } else if (value instanceof LocalDateTime) {
            LocalDateTime localDateTime = (LocalDateTime) value;
            Date date = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
            cell.setCellValue(date);
            applyCellStyle(cell, getDateTimeCellStyle(cell.getSheet().getWorkbook()));
        } else {
            // Fallback: convert to string
            cell.setCellValue(value.toString());
        }
    }
    
    /**
     * Apply a cell style, preserving existing style if possible.
     */
    private void applyCellStyle(Cell cell, CellStyle style) {
        if (style != null) {
            cell.setCellStyle(style);
        }
    }
    
    /**
     * Get or create a date cell style with the specified format.
     */
    private CellStyle getDateCellStyle(Workbook workbook, String format) {
        String cacheKey = "date_" + format;
        return dateStyleCache.computeIfAbsent(cacheKey, k -> {
            CellStyle style = workbook.createCellStyle();
            CreationHelper createHelper = workbook.getCreationHelper();
            style.setDataFormat(createHelper.createDataFormat().getFormat(format));
            return style;
        });
    }
    
    /**
     * Get or create a date-time cell style.
     */
    private CellStyle getDateTimeCellStyle(Workbook workbook) {
        return getDateCellStyle(workbook, "dd/MM/yyyy HH:mm:ss");
    }
    
    /**
     * Clear the date style cache.
     * Should be called when starting a new export to avoid style limit issues.
     */
    public void clearCache() {
        dateStyleCache.clear();
    }
}
