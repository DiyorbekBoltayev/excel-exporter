# Excel Exporter Library - To'liq Foydalanish Qo'llanmasi

## Mundarija

1. [O'rnatish](#ornatish)
2. [Tezkor Boshlash](#tezkor-boshlash)
3. [Asosiy Kontseptsiyalar](#asosiy-kontseptsiyalar)
4. [Minimal API](#minimal-api)
5. [Kengaytirilgan Funksiyalar](#kengaytirilgan-funksiyalar)
6. [Spring Boot Integratsiyasi](#spring-boot-integratsiyasi)
7. [Misollar](#misollar)
8. [Best Practices](#best-practices)
9. [Troubleshooting](#troubleshooting)

---

## O'rnatish

### Maven

`pom.xml` faylingizga quyidagi dependency ni qo'shing:

```xml
<dependency>
    <groupId>com.excelexporter</groupId>
    <artifactId>excel-exporter</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Gradle

```gradle
implementation 'com.excelexporter:excel-exporter:1.0.0'
```

---

## Tezkor Boshlash

### 1. Template Tayyorlash

Excel template faylini yarating (masalan: `invoice-template.xlsx`):
- Kerakli formatlash va dizaynni qo'shing
- Ma'lumot yoziladigan qatorlarni bo'sh qoldiring
- Template ni `src/main/resources/templates/` papkasiga joylashtiring

### 2. Oddiy Eksport

```java
import com.excelexporter.ExcelExporter;
import java.util.List;

// Ma'lumotlaringiz
List<InvoiceDto> invoices = invoiceService.getInvoices();

// Eksport qilish - faqat 3 parametr!
byte[] excelFile = ExcelExporter.export(
    "templates/invoice-template.xlsx",  // Template yo'li
    invoices,                            // Ma'lumotlar
    6                                    // Boshlanish qatori (1-based)
);

// HTTP response sifatida qaytarish
return ResponseEntity.ok()
    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=invoices.xlsx")
    .contentType(MediaType.APPLICATION_OCTET_STREAM)
    .body(excelFile);
```

---

## Asosiy Kontseptsiyalar

### Template

Template - bu oldindan tayyorlangan Excel fayl bo'lib, unda:
- Dizayn va formatlash mavjud
- Statik ma'lumotlar (logo, sarlavha, va h.k.)
- Bo'sh qatorlar (ma'lumot yoziladigan joy)

### Data Structure

Kutubxona 3 xil ma'lumot strukturasini qo'llab-quvvatlaydi:

#### 1. POJO (Plain Old Java Object)

```java
public class InvoiceDto {
    private Long id;
    private String customerName;
    private BigDecimal amount;
    private LocalDate date;
    
    // Getters...
}

List<InvoiceDto> data = ...;
ExcelExporter.export("template.xlsx", data, 6);
```

#### 2. Map

```java
List<Map<String, Object>> data = List.of(
    Map.of("id", 1, "name", "John", "amount", 1000.0),
    Map.of("id", 2, "name", "Jane", "amount", 2000.0)
);

ExcelExporter.export("template.xlsx", data, 6);
```

#### 3. Object Array

```java
List<Object[]> data = List.of(
    new Object[]{1, "John", 1000.0, LocalDate.now()},
    new Object[]{2, "Jane", 2000.0, LocalDate.now()}
);

ExcelExporter.export("template.xlsx", data, 6);
```

### Row Numbering

**Muhim:** Qator raqamlari 1-based (Excel kabi):
- `startRow = 1` → Excel dagi 1-qator
- `startRow = 6` → Excel dagi 6-qator

---

## Minimal API

Eng oddiy ishlatish - faqat 3 parametr:

```java
byte[] excel = ExcelExporter.export(
    String templatePath,  // Template fayl yo'li
    List<?> data,         // Ma'lumotlar ro'yxati
    int startRow          // Boshlanish qatori (1-based)
);
```

**Misol:**

```java
byte[] excel = ExcelExporter.export(
    "templates/report.xlsx",
    reportData,
    8  // 8-qatordan boshlab yozish
);
```

---

## Kengaytirilgan Funksiyalar

### 1. Placeholder (Maxsus Kataklar)

Template ichidagi maxsus katakchalarga qiymat yozish:

```java
ExportOptions options = ExportOptions.builder()
    .placeholder("B2", "Toshkent viloyati")
    .placeholder("B3", LocalDate.now())
    .placeholder("B4", "ABC Korxonasi")
    .placeholder("E2", 12345)
    .build();

byte[] excel = ExcelExporter.export(
    "templates/report-template.xlsx",
    reportData,
    8,
    options
);
```

**Natija:** Template dagi B2, B3, B4, E2 katakchalarga mos qiymatlar yoziladi.

### 2. Custom Headers

Jadval headerlarini dinamik o'zgartirish:

```java
ExportOptions options = ExportOptions.builder()
    .headers("ID", "Mijoz Nomi", "Summa", "Sana")
    .build();

byte[] excel = ExcelExporter.export(
    "templates/invoice-template.xlsx",
    invoices,
    6,
    options
);
```

**Eslatma:** Agar headers berilmasa, template dagi headerlar saqlanadi.

### 3. Footer Formulas (Jami Hisoblash)

Jadval oxirida avtomatik jami hisoblash:

```java
FooterConfig footer = FooterConfig.builder()
    .formula(2, FormulaType.SUM)      // 2-ustun: JAMI
    .formula(3, FormulaType.AVERAGE)  // 3-ustun: O'RTACHA
    .formula(4, FormulaType.COUNT)    // 4-ustun: SONI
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

**Qo'llab-quvvatlanadigan formulalar:**
- `SUM` - Jami
- `AVERAGE` - O'rtacha
- `COUNT` - Soni
- `MIN` - Minimal
- `MAX` - Maksimal

### 4. Column Styling

Ustunlarga custom stil berish:

```java
// Font konfiguratsiyasi
FontConfig boldFont = FontConfig.builder()
    .bold(true)
    .size((short) 12)
    .color("FF0000")  // Qizil rang
    .build();

// Ustun stili
ColumnStyle headerStyle = ColumnStyle.builder()
    .font(boldFont)
    .backgroundColor("FFFF00")  // Sariq fon
    .alignment(HorizontalAlignment.CENTER)
    .build();

ExportOptions options = ExportOptions.builder()
    .columnStyle(0, headerStyle)  // 0-ustun (A)
    .build();

byte[] excel = ExcelExporter.export(
    "templates/report.xlsx",
    data,
    6,
    options
);
```

### 5. Conditional Styling

Qiymatga qarab avtomatik stil berish:

```java
// Manfiy sonlar uchun qizil stil
ColumnStyle redStyle = ColumnStyle.builder()
    .font(FontConfig.builder().color("FF0000").bold(true).build())
    .build();

// Katta qiymatlar uchun yashil stil
ColumnStyle greenStyle = ColumnStyle.builder()
    .font(FontConfig.builder().color("00FF00").build())
    .build();

ExportOptions options = ExportOptions.builder()
    .conditionalStyle(3, ConditionalStyle.negative(redStyle))
    .conditionalStyle(3, ConditionalStyle.greaterThan(1000, greenStyle))
    .build();

byte[] excel = ExcelExporter.export(
    "templates/financial-template.xlsx",
    financialData,
    7,
    options
);
```

**Tayyor conditional metodlar:**
- `negative(style)` - Manfiy sonlar
- `positive(style)` - Musbat sonlar
- `zero(style)` - Nol qiymatlar
- `greaterThan(threshold, style)` - Katta qiymatlar
- `lessThan(threshold, style)` - Kichik qiymatlar
- `contains(substring, style)` - Matn ichida qidirish
- `equals(target, style)` - Teng qiymatlar

**Custom condition:**

```java
ConditionalStyle customStyle = ConditionalStyle.when(
    value -> value instanceof String && ((String) value).startsWith("A"),
    style
);
```

### 6. Start Column

Boshlanish ustunini belgilash:

```java
ExportOptions options = ExportOptions.builder()
    .startColumn(2)      // Yoki
    .startColumn("C")    // C ustunidan boshlash
    .build();

byte[] excel = ExcelExporter.export(
    "templates/report.xlsx",
    data,
    6,
    options
);
```

### 7. Builder Pattern

Murakkab konfiguratsiyalar uchun:

```java
byte[] excel = ExcelExporter.builder()
    .templatePath("templates/complex-report.xlsx")
    .data(reportData)
    .startRow(10)
    .startColumn("B")
    .placeholder("A1", "Hisobot Nomi")
    .placeholder("A2", LocalDate.now())
    .headers("ID", "Nomi", "Summa", "Sana")
    .execute();
```

---

## Spring Boot Integratsiyasi

### Auto-Configuration

Kutubxona Spring Boot da avtomatik konfiguratsiya qilinadi:

```java
@Service
public class ReportService {
    
    public byte[] generateInvoiceReport(List<Invoice> invoices) {
        return ExcelExporter.export(
            "templates/invoice-template.xlsx",
            invoices,
            6
        );
    }
    
    public byte[] generateSalesReport(List<Sale> sales) {
        FooterConfig footer = FooterConfig.builder()
            .formula(3, FormulaType.SUM)
            .build();
        
        ExportOptions options = ExportOptions.builder()
            .placeholder("B2", LocalDate.now())
            .footerConfig(footer)
            .build();
        
        return ExcelExporter.export(
            "templates/sales-template.xlsx",
            sales,
            8,
            options
        );
    }
}
```

### Configuration Properties

`application.yml` orqali sozlash:

```yaml
excel:
  exporter:
    enable-cache: true
    max-cache-size: 100
    default-date-format: "dd/MM/yyyy"
    default-date-time-format: "dd/MM/yyyy HH:mm:ss"
    large-dataset-by-default: false
    row-access-window-size: 100
```

### REST Controller Misoli

```java
@RestController
@RequestMapping("/api/reports")
public class ReportController {
    
    @Autowired
    private ReportService reportService;
    
    @GetMapping("/invoices")
    public ResponseEntity<byte[]> downloadInvoices() {
        List<Invoice> invoices = reportService.getInvoices();
        
        byte[] excel = ExcelExporter.export(
            "templates/invoice-template.xlsx",
            invoices,
            6
        );
        
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, 
                    "attachment; filename=invoices.xlsx")
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(excel);
    }
    
    @PostMapping("/custom")
    public ResponseEntity<byte[]> generateCustomReport(
            @RequestBody ReportRequest request) {
        
        ExportOptions options = ExportOptions.builder()
            .placeholder("B2", request.getRegion())
            .placeholder("B3", request.getDate())
            .headers(request.getHeaders())
            .build();
        
        byte[] excel = ExcelExporter.export(
            request.getTemplatePath(),
            request.getData(),
            request.getStartRow(),
            options
        );
        
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, 
                    "attachment; filename=" + request.getFileName())
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(excel);
    }
}
```

---

## Misollar

### Misol 1: Oddiy Invoice Hisoboti

```java
public class InvoiceDto {
    private Long invoiceNumber;
    private String customerName;
    private BigDecimal amount;
    private LocalDate invoiceDate;
    // Getters...
}

List<InvoiceDto> invoices = invoiceRepository.findAll();

byte[] excel = ExcelExporter.export(
    "templates/invoice-template.xlsx",
    invoices,
    6
);
```

### Misol 2: Viloyat Hisoboti (Placeholder bilan)

```java
ExportOptions options = ExportOptions.builder()
    .placeholder("B2", "Toshkent viloyati")
    .placeholder("B3", LocalDate.now())
    .placeholder("B4", "2024-yil")
    .build();

byte[] excel = ExcelExporter.export(
    "templates/region-report.xlsx",
    regionData,
    10,
    options
);
```

### Misol 3: Moliyaviy Hisobot (Footer va Styling)

```java
// Manfiy sonlar uchun qizil stil
ColumnStyle redStyle = ColumnStyle.builder()
    .font(FontConfig.builder().color("FF0000").bold(true).build())
    .build();

// Footer konfiguratsiyasi
FooterConfig footer = FooterConfig.builder()
    .formula(2, FormulaType.SUM)
    .formula(3, FormulaType.AVERAGE)
    .build();

ExportOptions options = ExportOptions.builder()
    .placeholder("B2", "Moliyaviy Hisobot")
    .placeholder("B3", LocalDate.now())
    .conditionalStyle(2, ConditionalStyle.negative(redStyle))
    .footerConfig(footer)
    .build();

byte[] excel = ExcelExporter.export(
    "templates/financial-report.xlsx",
    financialData,
    8,
    options
);
```

### Misol 4: Sotuv Hisoboti (To'liq Konfiguratsiya)

```java
// Headerlar
List<String> headers = List.of(
    "№", "Mahsulot", "Miqdor", "Narx", "Jami"
);

// Styling
ColumnStyle priceStyle = ColumnStyle.builder()
    .numberFormat("#,##0.00")
    .alignment(HorizontalAlignment.RIGHT)
    .build();

ColumnStyle dateStyle = ColumnStyle.builder()
    .dateFormat("dd/MM/yyyy")
    .build();

// Footer
FooterConfig footer = FooterConfig.builder()
    .formula(2, FormulaType.SUM)
    .formula(4, FormulaType.SUM)
    .build();

// To'liq konfiguratsiya
ExportOptions options = ExportOptions.builder()
    .placeholder("B2", "Sotuv Hisoboti")
    .placeholder("B3", LocalDate.now())
    .placeholder("B4", "ABC Korxonasi")
    .headers(headers)
    .columnStyle(3, priceStyle)
    .columnStyle(4, priceStyle)
    .columnStyle(5, dateStyle)
    .footerConfig(footer)
    .build();

byte[] excel = ExcelExporter.export(
    "templates/sales-report.xlsx",
    salesData,
    7,
    options
);
```

### Misol 5: Map Ma'lumotlar bilan

```java
List<Map<String, Object>> data = new ArrayList<>();

for (Employee emp : employees) {
    Map<String, Object> row = new HashMap<>();
    row.put("id", emp.getId());
    row.put("name", emp.getFullName());
    row.put("department", emp.getDepartment());
    row.put("salary", emp.getSalary());
    row.put("hireDate", emp.getHireDate());
    data.add(row);
}

byte[] excel = ExcelExporter.export(
    "templates/employee-list.xlsx",
    data,
    5
);
```

---

## Best Practices

### 1. Template Dizayni

✅ **Yaxshi:**
- Template da barcha kerakli formatlash va dizayn mavjud
- Ma'lumot qatorlari bo'sh
- Placeholder kataklar aniq belgilangan

❌ **Yomon:**
- Template da test ma'lumotlar qoldirilgan
- Formatlash yo'q
- Noaniq struktura

### 2. Performance

✅ **Katta ma'lumotlar uchun:**

```java
ExportOptions options = ExportOptions.builder()
    .largeDataset(true)
    .rowAccessWindowSize(100)
    .build();

byte[] excel = ExcelExporter.export(
    "templates/big-report.xlsx",
    largeDataList,  // 10,000+ qatorlar
    5,
    options
);
```

### 3. Error Handling

```java
try {
    byte[] excel = ExcelExporter.export(
        "templates/report.xlsx",
        data,
        6
    );
    return ResponseEntity.ok()
        .contentType(MediaType.APPLICATION_OCTET_STREAM)
        .body(excel);
        
} catch (ExcelExportException e) {
    log.error("Excel export failed: {}", e.getMessage(), e);
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body("Hisobot yaratishda xatolik yuz berdi");
}
```

### 4. Template Yo'llari

✅ **Yaxshi:**
```java
// Classpath dan
"templates/invoice-template.xlsx"

// Absolute path
"/opt/app/templates/report.xlsx"
```

❌ **Yomon:**
```java
// Relative path (ishlamasligi mumkin)
"../templates/report.xlsx"
```

### 5. Reusable Configuration

```java
@Configuration
public class ExcelConfig {
    
    @Bean
    public ExportOptions defaultReportOptions() {
        return ExportOptions.builder()
            .placeholder("B2", LocalDate.now())
            .build();
    }
    
    @Bean
    public FooterConfig salesFooterConfig() {
        return FooterConfig.builder()
            .formula(3, FormulaType.SUM)
            .formula(4, FormulaType.AVERAGE)
            .build();
    }
}
```

---

## Troubleshooting

### Muammo 1: Template topilmadi

**Xato:**
```
ExcelExportException: Template file not found: templates/report.xlsx
```

**Yechim:**
- Template fayl `src/main/resources/templates/` da borligini tekshiring
- Fayl nomini to'g'ri yozganingizni tekshiring
- Classpath da template mavjudligini tekshiring

### Muammo 2: Ma'lumotlar yozilmadi

**Sabab:** Start row noto'g'ri belgilangan

**Yechim:**
```java
// Noto'g'ri: 0-based
ExcelExporter.export("template.xlsx", data, 0);  // ❌

// To'g'ri: 1-based
ExcelExporter.export("template.xlsx", data, 6);  // ✅
```

### Muammo 3: Styling ishlamayapti

**Sabab:** Column index noto'g'ri

**Yechim:**
```java
// Column index 0-based
ExportOptions options = ExportOptions.builder()
    .columnStyle(0, style)  // A ustun
    .columnStyle(1, style)  // B ustun
    .build();
```

### Muammo 4: OutOfMemoryError

**Sabab:** Katta ma'lumotlar

**Yechim:**
```java
ExportOptions options = ExportOptions.builder()
    .largeDataset(true)
    .rowAccessWindowSize(100)
    .build();
```

### Muammo 5: Formula noto'g'ri

**Sabab:** Column index data start column ga nisbatan

**Yechim:**
```java
// Agar data A ustundan boshlansa:
FooterConfig footer = FooterConfig.builder()
    .formula(0, FormulaType.SUM)  // A ustun
    .formula(1, FormulaType.SUM)  // B ustun
    .build();

// Agar data C ustundan boshlansa:
ExportOptions options = ExportOptions.builder()
    .startColumn("C")
    .footerConfig(FooterConfig.builder()
        .formula(0, FormulaType.SUM)  // C ustun (0 = birinchi data ustun)
        .build())
    .build();
```

---

## Qo'shimcha Resurslar

- **Javadoc:** `target/apidocs/index.html`
- **Source Code:** `target/excel-exporter-1.0.0-sources.jar`
- **README:** `README.md`

---

## Yordam va Qo'llab-quvvatlash

Savollar yoki muammolar bo'lsa:
1. Javadoc dokumentatsiyasini ko'ring
2. Misollarni tekshiring
3. GitHub Issues da muammo yarating

---

**Versiya:** 1.0.0  
**Oxirgi yangilanish:** 2025-11-12
