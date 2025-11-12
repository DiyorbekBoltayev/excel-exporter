# Excel Exporter Library - Boshqa Loyihalarda Ishlatish Qo'llanmasi

## 📋 Mundarija

1. [Local Maven Repository ga O'rnatish](#1-local-maven-repository-ga-ornatish)
2. [Boshqa Loyihada Ishlatish](#2-boshqa-loyihada-ishlatish)
3. [Nexus/Artifactory ga Yuklash](#3-nexusartifactory-ga-yuklash)
4. [JAR Faylni To'g'ridan-to'g'ri Ishlatish](#4-jar-faylni-togridantogri-ishlatish)

---

## 1. Local Maven Repository ga O'rnatish

Bu eng oson va tez usul. Kutubxonani local Maven repository ga o'rnatib, barcha loyihalaringizda ishlatishingiz mumkin.

### Qadam 1: Kutubxonani Install Qilish

Excel Exporter loyihasida quyidagi buyruqni bajaring:

```bash
mvn clean install -DskipTests
```

**Natija:**
```
[INFO] Installing C:\...\excel-exporter-1.0.0.jar to 
       C:\Users\User\.m2\repository\com\excelexporter\excel-exporter\1.0.0\excel-exporter-1.0.0.jar
[INFO] BUILD SUCCESS
```

Bu kutubxonani local Maven repository ga o'rnatadi:
- **Joylashuv:** `~/.m2/repository/com/excelexporter/excel-exporter/1.0.0/`

### Qadam 2: Boshqa Loyihada Dependency Qo'shish

Boshqa Spring Boot loyihangizning `pom.xml` fayliga qo'shing:

```xml
<dependency>
    <groupId>com.excelexporter</groupId>
    <artifactId>excel-exporter</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Qadam 3: Maven Update

```bash
mvn clean compile
```

Yoki IDE da:
- **IntelliJ IDEA:** Right-click on project → Maven → Reload Project
- **Eclipse:** Right-click on project → Maven → Update Project

### Qadam 4: Ishlatish

```java
import com.excelexporter.ExcelExporter;

@Service
public class MyReportService {
    
    public byte[] generateReport(List<MyData> data) {
        return ExcelExporter.export(
            "templates/my-template.xlsx",
            data,
            6
        );
    }
}
```

---

## 2. Boshqa Loyihada Ishlatish

### A. Template Tayyorlash

Boshqa loyihangizda template papkasini yarating:

```
my-project/
└── src/
    └── main/
        └── resources/
            └── templates/
                ├── invoice-template.xlsx
                ├── report-template.xlsx
                └── sales-template.xlsx
```

### B. Service Class Yaratish

```java
package com.mycompany.service;

import com.excelexporter.ExcelExporter;
import com.excelexporter.model.ExportOptions;
import com.excelexporter.model.FooterConfig;
import com.excelexporter.model.FormulaType;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ExcelReportService {
    
    /**
     * Oddiy invoice hisoboti
     */
    public byte[] generateInvoiceReport(List<InvoiceDto> invoices) {
        return ExcelExporter.export(
            "templates/invoice-template.xlsx",
            invoices,
            6
        );
    }
    
    /**
     * Viloyat hisoboti (placeholder bilan)
     */
    public byte[] generateRegionReport(String region, List<ReportData> data) {
        ExportOptions options = ExportOptions.builder()
            .placeholder("B2", region)
            .placeholder("B3", LocalDate.now())
            .build();
        
        return ExcelExporter.export(
            "templates/region-report.xlsx",
            data,
            8,
            options
        );
    }
    
    /**
     * Sotuv hisoboti (footer bilan)
     */
    public byte[] generateSalesReport(List<SaleDto> sales) {
        FooterConfig footer = FooterConfig.builder()
            .formula(3, FormulaType.SUM)
            .formula(4, FormulaType.AVERAGE)
            .build();
        
        ExportOptions options = ExportOptions.builder()
            .placeholder("B2", "Sotuv Hisoboti")
            .placeholder("B3", LocalDate.now())
            .footerConfig(footer)
            .build();
        
        return ExcelExporter.export(
            "templates/sales-template.xlsx",
            sales,
            7,
            options
        );
    }
}
```

### C. Controller Yaratish

```java
package com.mycompany.controller;

import com.mycompany.service.ExcelReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    
    @Autowired
    private ExcelReportService excelReportService;
    
    @GetMapping("/invoices")
    public ResponseEntity<byte[]> downloadInvoices() {
        List<InvoiceDto> invoices = invoiceService.getAll();
        byte[] excel = excelReportService.generateInvoiceReport(invoices);
        
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, 
                    "attachment; filename=invoices.xlsx")
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(excel);
    }
    
    @GetMapping("/region/{regionName}")
    public ResponseEntity<byte[]> downloadRegionReport(
            @PathVariable String regionName) {
        
        List<ReportData> data = reportService.getByRegion(regionName);
        byte[] excel = excelReportService.generateRegionReport(regionName, data);
        
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, 
                    "attachment; filename=region-report.xlsx")
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(excel);
    }
}
```

---

## 3. Nexus/Artifactory ga Yuklash

Agar kompaniyangizda private Maven repository (Nexus, Artifactory) bo'lsa:

### Qadam 1: pom.xml ga Distribution Management Qo'shish

Excel Exporter loyihasining `pom.xml` ga qo'shing:

```xml
<distributionManagement>
    <repository>
        <id>nexus-releases</id>
        <name>Nexus Release Repository</name>
        <url>http://192.168.25.13:8881/repository/maven-releases/</url>
    </repository>
    <snapshotRepository>
        <id>nexus-snapshots</id>
        <name>Nexus Snapshot Repository</name>
        <url>http://192.168.25.13:8881/repository/maven-snapshots/</url>
    </snapshotRepository>
</distributionManagement>
```

### Qadam 2: Maven Settings.xml Sozlash

`~/.m2/settings.xml` faylida server credentials qo'shing:

```xml
<settings>
    <servers>
        <server>
            <id>nexus-releases</id>
            <username>your-username</username>
            <password>your-password</password>
        </server>
        <server>
            <id>nexus-snapshots</id>
            <username>your-username</username>
            <password>your-password</password>
        </server>
    </servers>
</settings>
```

### Qadam 3: Deploy Qilish

```bash
mvn clean deploy -DskipTests
```

### Qadam 4: Boshqa Loyihalarda Ishlatish

Endi barcha loyihalaringizda oddiy dependency qo'shish yetarli:

```xml
<dependency>
    <groupId>com.excelexporter</groupId>
    <artifactId>excel-exporter</artifactId>
    <version>1.0.0</version>
</dependency>
```

---

## 4. JAR Faylni To'g'ridan-to'g'ri Ishlatish

Agar Maven repository yo'q bo'lsa, JAR faylni to'g'ridan-to'g'ri ishlatishingiz mumkin.

### Usul A: Local Maven Install

```bash
mvn install:install-file \
  -Dfile=target/excel-exporter-1.0.0.jar \
  -DgroupId=com.excelexporter \
  -DartifactId=excel-exporter \
  -Dversion=1.0.0 \
  -Dpackaging=jar
```

Keyin boshqa loyihada:

```xml
<dependency>
    <groupId>com.excelexporter</groupId>
    <artifactId>excel-exporter</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Usul B: System Scope (Tavsiya etilmaydi)

JAR faylni loyihangizga nusxalang:

```
my-project/
└── libs/
    └── excel-exporter-1.0.0.jar
```

`pom.xml` da:

```xml
<dependency>
    <groupId>com.excelexporter</groupId>
    <artifactId>excel-exporter</artifactId>
    <version>1.0.0</version>
    <scope>system</scope>
    <systemPath>${project.basedir}/libs/excel-exporter-1.0.0.jar</systemPath>
</dependency>
```

**Eslatma:** Bu usul tavsiya etilmaydi, chunki:
- JAR faylni har bir loyihaga nusxalash kerak
- Version control muammolari
- Dependency management qiyin

---

## 5. To'liq Misol - Yangi Loyihada Ishlatish

### Qadam 1: Yangi Spring Boot Loyiha Yaratish

```bash
spring init --dependencies=web my-excel-project
cd my-excel-project
```

### Qadam 2: Excel Exporter Dependency Qo'shish

`pom.xml`:

```xml
<dependencies>
    <!-- Spring Boot Web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <!-- Excel Exporter Library -->
    <dependency>
        <groupId>com.excelexporter</groupId>
        <artifactId>excel-exporter</artifactId>
        <version>1.0.0</version>
    </dependency>
</dependencies>
```

### Qadam 3: Template Yaratish

`src/main/resources/templates/employee-report.xlsx` yarating:
- A1: "Xodimlar Hisoboti"
- A2: "Sana:"
- B2: (bo'sh - placeholder)
- A4: "ID" | B4: "Ism" | C4: "Lavozim" | D4: "Maosh"
- 5-qatordan boshlab bo'sh (ma'lumot yoziladi)

### Qadam 4: DTO Yaratish

```java
package com.mycompany.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class EmployeeDto {
    private Long id;
    private String fullName;
    private String position;
    private BigDecimal salary;
}
```

### Qadam 5: Service Yaratish

```java
package com.mycompany.service;

import com.excelexporter.ExcelExporter;
import com.excelexporter.model.ExportOptions;
import com.mycompany.dto.EmployeeDto;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class EmployeeReportService {
    
    public byte[] generateEmployeeReport(List<EmployeeDto> employees) {
        ExportOptions options = ExportOptions.builder()
            .placeholder("B2", LocalDate.now())
            .build();
        
        return ExcelExporter.export(
            "templates/employee-report.xlsx",
            employees,
            5  // 5-qatordan boshlab yozish
        );
    }
}
```

### Qadam 6: Controller Yaratish

```java
package com.mycompany.controller;

import com.mycompany.service.EmployeeReportService;
import com.mycompany.dto.EmployeeDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class EmployeeReportController {
    
    @Autowired
    private EmployeeReportService reportService;
    
    @Autowired
    private EmployeeService employeeService;
    
    @GetMapping("/employees")
    public ResponseEntity<byte[]> downloadEmployeeReport() {
        List<EmployeeDto> employees = employeeService.getAllEmployees();
        byte[] excel = reportService.generateEmployeeReport(employees);
        
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, 
                    "attachment; filename=employees.xlsx")
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(excel);
    }
}
```

### Qadam 7: Test Qilish

```bash
mvn spring-boot:run
```

Browser da:
```
http://localhost:8080/api/reports/employees
```

Excel fayl yuklab olinadi! ✅

---

## 6. Mavjud Loyihani Migratsiya Qilish

Agar sizda allaqachon Excel export kodi bo'lsa, uni Excel Exporter Library ga o'tkazish:

### Oldingi Kod (Takrorlanuvchi)

```java
@Service
public class OldReportService {
    
    public byte[] generateReport(List<Data> data) throws IOException {
        // Template ni o'qish
        InputStream template = getClass()
            .getResourceAsStream("/templates/report.xlsx");
        Workbook workbook = WorkbookFactory.create(template);
        Sheet sheet = workbook.getSheetAt(0);
        
        // Placeholder yozish
        Row row2 = sheet.getRow(1);
        Cell cellB2 = row2.getCell(1);
        cellB2.setCellValue("Toshkent");
        
        // Ma'lumotlarni yozish
        int rowNum = 5;
        for (Data item : data) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(item.getId());
            row.createCell(1).setCellValue(item.getName());
            row.createCell(2).setCellValue(item.getAmount());
        }
        
        // Footer formula
        Row footerRow = sheet.createRow(rowNum);
        Cell sumCell = footerRow.createCell(2);
        sumCell.setCellFormula("SUM(C6:C" + (rowNum) + ")");
        
        // Output
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();
        
        return outputStream.toByteArray();
    }
}
```

### Yangi Kod (Excel Exporter bilan)

```java
@Service
public class NewReportService {
    
    public byte[] generateReport(List<Data> data) {
        FooterConfig footer = FooterConfig.builder()
            .formula(2, FormulaType.SUM)
            .build();
        
        ExportOptions options = ExportOptions.builder()
            .placeholder("B2", "Toshkent")
            .footerConfig(footer)
            .build();
        
        return ExcelExporter.export(
            "templates/report.xlsx",
            data,
            6,
            options
        );
    }
}
```

**Farq:**
- ❌ 30+ qator kod → ✅ 10 qator kod
- ❌ Manual cell manipulation → ✅ Deklarativ konfiguratsiya
- ❌ Error-prone → ✅ Type-safe
- ❌ Har safar yozish kerak → ✅ Reusable

---

## 7. Ko'p Loyihalarda Ishlatish Strategiyasi

### Variant A: Har Bir Loyihada Install

```bash
# Excel Exporter loyihasida
mvn clean install -DskipTests

# Har bir loyihada
# pom.xml ga dependency qo'shing
```

**Afzalliklari:**
- Oddiy
- Tez
- Local development uchun yaxshi

**Kamchiliklari:**
- Har safar yangilanishda qayta install kerak
- Team members ham install qilishi kerak

### Variant B: Company Nexus/Artifactory

```bash
# Bir marta deploy qiling
mvn clean deploy -DskipTests

# Barcha loyihalarda avtomatik ishlaydi
```

**Afzalliklari:**
- Markazlashgan
- Version control
- Team uchun qulay
- CI/CD bilan integratsiya

**Kamchiliklari:**
- Nexus/Artifactory kerak
- Sozlash vaqt talab qiladi

### Variant C: Git Submodule

```bash
# Asosiy loyihada
git submodule add https://github.com/yourcompany/excel-exporter.git libs/excel-exporter

# Build qilish
cd libs/excel-exporter
mvn clean install -DskipTests
cd ../..
```

**Afzalliklari:**
- Source code bilan birga
- Version control
- Local changes mumkin

**Kamchiliklari:**
- Har bir loyihada build kerak
- Submodule management

---

## 8. Migratsiya Checklist

Mavjud loyihangizni Excel Exporter ga o'tkazish uchun:

### ✅ Tayyorgarlik

- [ ] Excel Exporter ni local Maven repository ga install qiling
- [ ] Mavjud Excel export kodini toping
- [ ] Template fayllarni aniqlang

### ✅ Dependency Qo'shish

- [ ] `pom.xml` ga Excel Exporter dependency qo'shing
- [ ] Maven update qiling
- [ ] Import xatolarini tekshiring

### ✅ Kod O'zgartirish

- [ ] Eski POI kodini olib tashlang
- [ ] ExcelExporter.export() chaqiruvini qo'shing
- [ ] Placeholder, header, footer konfiguratsiyalarini qo'shing
- [ ] Test qiling

### ✅ Template Tekshirish

- [ ] Template fayllar to'g'ri joyda ekanligini tekshiring
- [ ] Template strukturasi to'g'ri ekanligini tekshiring
- [ ] Placeholder kataklar to'g'ri belgilanganligini tekshiring

### ✅ Test va Deploy

- [ ] Unit testlar yozing
- [ ] Integration testlar yozing
- [ ] Manual test qiling
- [ ] Production ga deploy qiling

---

## 9. Tez-tez So'raladigan Savollar

### Q: Kutubxonani yangilash kerakmi?

**A:** Ha, agar yangi versiya chiqsa:

```bash
# Excel Exporter loyihasida
mvn clean install -DskipTests

# Boshqa loyihalarda
# pom.xml da versiyani yangilang
<version>1.1.0</version>

# Maven update
mvn clean compile
```

### Q: Bir nechta loyihada turli versiyalarni ishlatish mumkinmi?

**A:** Ha, har bir loyiha o'z versiyasini belgilaydi:

```xml
<!-- Loyiha A -->
<dependency>
    <artifactId>excel-exporter</artifactId>
    <version>1.0.0</version>
</dependency>

<!-- Loyiha B -->
<dependency>
    <artifactId>excel-exporter</artifactId>
    <version>1.1.0</version>
</dependency>
```

### Q: Template fayllarni qayerga joylashtirish kerak?

**A:** `src/main/resources/templates/` papkasiga:

```
my-project/
└── src/
    └── main/
        └── resources/
            └── templates/
                └── my-template.xlsx
```

Kod da:
```java
ExcelExporter.export("templates/my-template.xlsx", data, 6);
```

### Q: Dependency conflict bo'lsa nima qilish kerak?

**A:** Apache POI versiyasini tekshiring:

```xml
<!-- Agar boshqa library ham POI ishlatsa -->
<dependency>
    <groupId>com.excelexporter</groupId>
    <artifactId>excel-exporter</artifactId>
    <version>1.0.0</version>
    <exclusions>
        <exclusion>
            <groupId>org.apache.poi</groupId>
            <artifactId>poi-ooxml</artifactId>
        </exclusion>
    </exclusions>
</dependency>

<!-- O'z POI versiyangizni qo'shing -->
<dependency>
    <groupId>org.apache.poi</groupId>
    <artifactId>poi-ooxml</artifactId>
    <version>5.2.5</version>
</dependency>
```

---

## 10. Production Deployment

### application.yml Konfiguratsiyasi

```yaml
excel:
  exporter:
    enable-cache: true
    max-cache-size: 100
    default-date-format: "dd/MM/yyyy"
    default-date-time-format: "dd/MM/yyyy HH:mm:ss"
```

### Logging Konfiguratsiyasi

```yaml
logging:
  level:
    com.excelexporter: INFO
```

Debug uchun:
```yaml
logging:
  level:
    com.excelexporter: DEBUG
```

---

## 11. Xulosa

### Tavsiya Etiladigan Usul

**Development:** Local Maven install
```bash
mvn clean install -DskipTests
```

**Production/Team:** Nexus/Artifactory deploy
```bash
mvn clean deploy -DskipTests
```

### Keyingi Qadamlar

1. ✅ Excel Exporter ni install qiling
2. ✅ Boshqa loyihada dependency qo'shing
3. ✅ Template yarating
4. ✅ Service va Controller yozing
5. ✅ Test qiling
6. ✅ Deploy qiling

---

**Muvaffaqiyatli integratsiya!** 🚀

**Yordam kerakmi?** USAGE_GUIDE.md va Javadoc (`target/apidocs/index.html`) ga qarang.
