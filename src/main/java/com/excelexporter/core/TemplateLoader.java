package com.excelexporter.core;

import com.excelexporter.exception.ExcelExportException;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Loads and caches Excel templates.
 * Thread-safe implementation using ConcurrentHashMap for caching.
 */
public class TemplateLoader {
    
    private static final Logger log = LoggerFactory.getLogger(TemplateLoader.class);
    private static final ConcurrentHashMap<String, byte[]> TEMPLATE_CACHE = new ConcurrentHashMap<>();
    
    /**
     * Load a template from classpath or file system.
     * Returns a cloned workbook for thread safety.
     * 
     * @param templatePath path to template file
     * @return cloned Workbook instance
     * @throws ExcelExportException if template cannot be loaded
     */
    public Workbook loadTemplate(String templatePath) {
        log.debug("Loading template: {}", templatePath);
        
        byte[] templateBytes = TEMPLATE_CACHE.computeIfAbsent(templatePath, this::loadAndValidateTemplate);
        
        log.debug("Template loaded from cache: {}", templatePath);
        return cloneWorkbook(templateBytes, templatePath);
    }
    
    /**
     * Load and validate a template file.
     * Tries classpath first, then file system.
     * 
     * @param path template path
     * @return template as byte array
     * @throws ExcelExportException if template cannot be loaded or is invalid
     */
    private byte[] loadAndValidateTemplate(String path) {
        log.info("Loading and validating template: {}", path);
        
        InputStream inputStream = null;
        
        // Try classpath first
        inputStream = getClass().getClassLoader().getResourceAsStream(path);
        
        // Try file system if not found in classpath
        if (inputStream == null) {
            File file = new File(path);
            if (file.exists() && file.isFile()) {
                try {
                    inputStream = new FileInputStream(file);
                } catch (FileNotFoundException e) {
                    throw ExcelExportException.builder()
                            .message("Template file not found: " + path)
                            .templatePath(path)
                            .cause(e)
                            .build();
                }
            }
        }
        
        if (inputStream == null) {
            throw ExcelExportException.builder()
                    .message("Template file not found: " + path)
                    .templatePath(path)
                    .build();
        }
        
        // Validate Excel format by trying to open it
        try {
            validateExcelFormat(inputStream, path);
            
            // Reload to get bytes (stream was consumed during validation)
            inputStream = getClass().getClassLoader().getResourceAsStream(path);
            if (inputStream == null) {
                inputStream = new FileInputStream(new File(path));
            }
            
            byte[] bytes = readAllBytes(inputStream);
            log.info("Template loaded and cached: {} ({} bytes)", path, bytes.length);
            return bytes;
            
        } catch (IOException e) {
            throw ExcelExportException.builder()
                    .message("Failed to read template file: " + path)
                    .templatePath(path)
                    .cause(e)
                    .build();
        } finally {
            closeQuietly(inputStream);
        }
    }
    
    /**
     * Validate that the file is a valid Excel format.
     */
    private void validateExcelFormat(InputStream inputStream, String path) {
        try {
            Workbook workbook = WorkbookFactory.create(inputStream);
            workbook.close();
        } catch (Exception e) {
            throw ExcelExportException.builder()
                    .message("Invalid Excel format: " + path)
                    .templatePath(path)
                    .cause(e)
                    .build();
        }
    }
    
    /**
     * Clone a workbook from byte array.
     * Creates a new Workbook instance for thread safety.
     */
    private Workbook cloneWorkbook(byte[] templateBytes, String templatePath) {
        try (ByteArrayInputStream bais = new ByteArrayInputStream(templateBytes)) {
            return WorkbookFactory.create(bais);
        } catch (Exception e) {
            throw ExcelExportException.builder()
                    .message("Failed to clone workbook from template: " + templatePath)
                    .templatePath(templatePath)
                    .cause(e)
                    .build();
        }
    }
    
    /**
     * Read all bytes from input stream.
     */
    private byte[] readAllBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] data = new byte[8192];
        int bytesRead;
        
        while ((bytesRead = inputStream.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, bytesRead);
        }
        
        return buffer.toByteArray();
    }
    
    /**
     * Close stream quietly without throwing exceptions.
     */
    private void closeQuietly(Closeable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (IOException e) {
                log.warn("Failed to close stream", e);
            }
        }
    }
    
    /**
     * Clear the template cache.
     * Useful for testing or when templates are updated.
     */
    public static void clearCache() {
        TEMPLATE_CACHE.clear();
        log.info("Template cache cleared");
    }
    
    /**
     * Get the number of cached templates.
     */
    public static int getCacheSize() {
        return TEMPLATE_CACHE.size();
    }
}
