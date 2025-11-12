package com.excelexporter.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for Excel Exporter.
 * Can be configured via application.yml or application.properties.
 * 
 * <p>Example configuration:</p>
 * <pre>
 * excel:
 *   exporter:
 *     enable-cache: true
 *     max-cache-size: 100
 *     default-date-format: "dd/MM/yyyy"
 * </pre>
 */
@ConfigurationProperties(prefix = "excel.exporter")
public class ExcelExporterProperties {
    
    /**
     * Enable template caching.
     */
    private boolean enableCache = true;
    
    /**
     * Maximum number of templates to cache.
     */
    private int maxCacheSize = 100;
    
    /**
     * Use large dataset mode by default.
     */
    private boolean largeDatasetByDefault = false;
    
    /**
     * Row access window size for SXSSFWorkbook.
     */
    private int rowAccessWindowSize = 100;
    
    /**
     * Default date format.
     */
    private String defaultDateFormat = "dd/MM/yyyy";
    
    /**
     * Default date-time format.
     */
    private String defaultDateTimeFormat = "dd/MM/yyyy HH:mm:ss";
    
    // Getters and Setters
    
    public boolean isEnableCache() {
        return enableCache;
    }
    
    public void setEnableCache(boolean enableCache) {
        this.enableCache = enableCache;
    }
    
    public int getMaxCacheSize() {
        return maxCacheSize;
    }
    
    public void setMaxCacheSize(int maxCacheSize) {
        this.maxCacheSize = maxCacheSize;
    }
    
    public boolean isLargeDatasetByDefault() {
        return largeDatasetByDefault;
    }
    
    public void setLargeDatasetByDefault(boolean largeDatasetByDefault) {
        this.largeDatasetByDefault = largeDatasetByDefault;
    }
    
    public int getRowAccessWindowSize() {
        return rowAccessWindowSize;
    }
    
    public void setRowAccessWindowSize(int rowAccessWindowSize) {
        this.rowAccessWindowSize = rowAccessWindowSize;
    }
    
    public String getDefaultDateFormat() {
        return defaultDateFormat;
    }
    
    public void setDefaultDateFormat(String defaultDateFormat) {
        this.defaultDateFormat = defaultDateFormat;
    }
    
    public String getDefaultDateTimeFormat() {
        return defaultDateTimeFormat;
    }
    
    public void setDefaultDateTimeFormat(String defaultDateTimeFormat) {
        this.defaultDateTimeFormat = defaultDateTimeFormat;
    }
}
