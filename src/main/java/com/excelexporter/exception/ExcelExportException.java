package com.excelexporter.exception;

/**
 * Runtime exception for Excel export operations.
 * Provides context information about the error including template path, row number, and cell reference.
 */
public class ExcelExportException extends RuntimeException {
    
    private final String templatePath;
    private final Integer rowNumber;
    private final String cellReference;
    
    public ExcelExportException(String message) {
        super(message);
        this.templatePath = null;
        this.rowNumber = null;
        this.cellReference = null;
    }
    
    public ExcelExportException(String message, Throwable cause) {
        super(message, cause);
        this.templatePath = null;
        this.rowNumber = null;
        this.cellReference = null;
    }
    
    private ExcelExportException(Builder builder) {
        super(builder.message, builder.cause);
        this.templatePath = builder.templatePath;
        this.rowNumber = builder.rowNumber;
        this.cellReference = builder.cellReference;
    }
    
    public String getTemplatePath() {
        return templatePath;
    }
    
    public Integer getRowNumber() {
        return rowNumber;
    }
    
    public String getCellReference() {
        return cellReference;
    }
    
    @Override
    public String getMessage() {
        StringBuilder sb = new StringBuilder(super.getMessage());
        
        if (templatePath != null) {
            sb.append(" [Template: ").append(templatePath).append("]");
        }
        if (rowNumber != null) {
            sb.append(" [Row: ").append(rowNumber).append("]");
        }
        if (cellReference != null) {
            sb.append(" [Cell: ").append(cellReference).append("]");
        }
        
        return sb.toString();
    }
    
    /**
     * Builder for creating ExcelExportException with context information.
     */
    public static class Builder {
        private String message;
        private Throwable cause;
        private String templatePath;
        private Integer rowNumber;
        private String cellReference;
        
        public Builder message(String message) {
            this.message = message;
            return this;
        }
        
        public Builder cause(Throwable cause) {
            this.cause = cause;
            return this;
        }
        
        public Builder templatePath(String templatePath) {
            this.templatePath = templatePath;
            return this;
        }
        
        public Builder rowNumber(int rowNumber) {
            this.rowNumber = rowNumber;
            return this;
        }
        
        public Builder cellReference(String cellReference) {
            this.cellReference = cellReference;
            return this;
        }
        
        public ExcelExportException build() {
            if (message == null) {
                throw new IllegalStateException("Message is required");
            }
            return new ExcelExportException(this);
        }
    }
    
    /**
     * Creates a new builder for ExcelExportException.
     */
    public static Builder builder() {
        return new Builder();
    }
}
