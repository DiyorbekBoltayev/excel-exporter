# Excel Exporter Library

Thread-safe, reusable Excel export library for Spring Boot applications. Built on Apache POI with a minimal API design.

## Features

- **Minimal API**: Export with just 3 parameters (template, data, startRow)
- **Thread-Safe**: Concurrent exports without data corruption
- **Type Flexible**: Supports POJO, Map, and Object[] data structures
- **Template-Based**: Use existing Excel templates with formatting
- **Progressive Enhancement**: Add features as needed (placeholders, headers, formulas, styling)
- **Spring Boot Integration**: Auto-configuration support
- **Zero Configuration**: Works out of the box with sensible defaults

## Installation

Add the dependency to your `pom.xml`:

```xml
<dependency>
    <groupId>com.excelexporter</groupId>
    <artifactId>excel-exporter</artifactId>
    <version>1.0.0</version>
</dependency>
```

## Quick Start

### Minimal Export (3 Parameters)

```java
List<InvoiceDto> invoices = invoiceService.getInvoices();
byte[] excel = ExcelExporter.export(
    "templates/invoice-template.xlsx",  // Template path
    invoices,                            // Data list
    6                                    // Start row (1-based)
);

// Return as HTTP response
return ResponseEntity.ok()
    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=invoices.xlsx")
    .contentType(MediaType.APPLICATION_OCTET_STREAM)
    .body(excel);
```

### With Placeholders

```java
ExportOptions options = ExportOptions.builder()
    .placeholder("B2", "Toshkent viloyati")
    .placeholder("B3", LocalDate.now())
    .placeholder("B4", "ABC Korxonasi")
    .build();

byte[] excel = ExcelExporter.export(
    "templates/report-template.xlsx",
    reportData,
    8,
    options
);
```

### With Footer Totals

```java
FooterConfig footer = FooterConfig.builder()
    .formula(3, FormulaType.SUM)      // Column 3: SUM
    .formula(4, FormulaType.AVERAGE)  // Column 4: AVERAGE
    .build();

ExportOptions options = ExportOptions.builder()
    .footerConfig(footer)
    .build();

byte[] excel = ExcelExporter.export(
    "templates/sales-template.xlsx",
    salesData,
    5,
    options
);
```

### With Custom Styling

```java
ColumnStyle redStyle = ColumnStyle.builder()
    .font(FontConfig.builder().color("FF0000").bold(true).build())
    .build();

ExportOptions options = ExportOptions.builder()
    .conditionalStyle(3, ConditionalStyle.negative(redStyle))
    .build();

byte[] excel = ExcelExporter.export(
    "templates/financial-template.xlsx",
    financialData,
    7,
    options
);
```

### Builder Pattern

```java
byte[] excel = ExcelExporter.builder()
    .templatePath("templates/report-template.xlsx")
    .data(reportData)
    .startRow(8)
    .placeholder("B2", "Toshkent viloyati")
    .placeholder("B3", LocalDate.now())
    .headers("ID", "Name", "Amount", "Date")
    .execute();
```

## Data Structure Support

The library automatically detects and handles different data structures:

### POJO (Plain Old Java Object)

```java
public class InvoiceDto {
    private Long id;
    private String customerName;
    private BigDecimal amount;
    private LocalDate date;
    // getters...
}

List<InvoiceDto> invoices = ...;
byte[] excel = ExcelExporter.export("template.xlsx", invoices, 6);
```

### Map

```java
List<Map<String, Object>> data = List.of(
    Map.of("id", 1, "name", "John", "amount", 1000.0),
    Map.of("id", 2, "name", "Jane", "amount", 2000.0)
);

byte[] excel = ExcelExporter.export("template.xlsx", data, 6);
```

### Object Array

```java
List<Object[]> data = List.of(
    new Object[]{1, "John", 1000.0, LocalDate.now()},
    new Object[]{2, "Jane", 2000.0, LocalDate.now()}
);

byte[] excel = ExcelExporter.export("template.xlsx", data, 6);
```

## Advanced Features

### Custom Headers

```java
ExportOptions options = ExportOptions.builder()
    .headers("ID", "Customer Name", "Amount", "Date")
    .build();
```

### Column Styling

```java
ColumnStyle headerStyle = ColumnStyle.builder()
    .font(FontConfig.builder().bold(true).size((short) 12).build())
    .backgroundColor("FFFF00")
    .alignment(HorizontalAlignment.CENTER)
    .build();

ExportOptions options = ExportOptions.builder()
    .columnStyle(0, headerStyle)
    .build();
```

### Conditional Styling

```java
// Negative numbers in red
ColumnStyle redStyle = ColumnStyle.builder()
    .font(FontConfig.builder().color("FF0000").bold(true).build())
    .build();

// Values > 1000 in green
ColumnStyle greenStyle = ColumnStyle.builder()
    .font(FontConfig.builder().color("00FF00").build())
    .build();

ExportOptions options = ExportOptions.builder()
    .conditionalStyle(3, ConditionalStyle.negative(redStyle))
    .conditionalStyle(3, ConditionalStyle.greaterThan(1000, greenStyle))
    .build();
```

### Footer Formulas

```java
FooterConfig footer = FooterConfig.builder()
    .formula(2, FormulaType.SUM)
    .formula(3, FormulaType.AVERAGE)
    .formula(4, FormulaType.COUNT)
    .formula(5, FormulaType.MIN)
    .formula(6, FormulaType.MAX)
    .build();
```

## Spring Boot Integration

The library auto-configures when added to a Spring Boot project:

```java
@Service
public class ReportService {
    
    public byte[] generateReport(List<ReportData> data) {
        return ExcelExporter.export(
            "templates/report-template.xlsx",
            data,
            6
        );
    }
}
```

### Configuration

Configure via `application.yml`:

```yaml
excel:
  exporter:
    enable-cache: true
    max-cache-size: 100
    default-date-format: "dd/MM/yyyy"
    default-date-time-format: "dd/MM/yyyy HH:mm:ss"
```

## Template Guidelines

1. Create your Excel template with desired formatting
2. Leave rows empty where data will be written
3. Use placeholders for dynamic values (e.g., report date, region)
4. Headers can be in the template or provided programmatically

## Thread Safety

The library is fully thread-safe:
- Templates are cached as immutable byte arrays
- Each export creates a new Workbook instance
- No shared mutable state between exports

## Performance

- Template caching reduces file I/O
- Efficient type detection
- Style caching to avoid POI's 64,000 style limit
- Support for large datasets (10,000+ rows)

## Requirements

- Java 17+
- Apache POI 5.2.5
- Spring Boot 3.2.0 (optional, for auto-configuration)

## License

[Your License Here]

## Contributing

[Contributing Guidelines]

## Support

For issues and questions, please open an issue on GitHub.
