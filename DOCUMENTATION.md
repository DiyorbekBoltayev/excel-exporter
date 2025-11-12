# Excel Exporter Library - Dokumentatsiya

## 📚 Mavjud Hujjatlar

### 1. README.md
**Maqsad:** Kutubxona haqida umumiy ma'lumot va tezkor boshlash

**Mavzular:**
- Kutubxona xususiyatlari
- O'rnatish yo'riqnomasi
- Tezkor misollar
- Maven dependency
- Spring Boot integratsiyasi

**Kimga mo'ljallangan:** Yangi foydalanuvchilar

---

### 2. USAGE_GUIDE.md
**Maqsad:** To'liq foydalanish qo'llanmasi

**Mavzular:**
- Tezkor boshlash
- Asosiy kontseptsiyalar
- Minimal API (3 parametr)
- Kengaytirilgan funksiyalar:
  - Placeholder (maxsus kataklar)
  - Custom headers
  - Footer formulas (jami hisoblash)
  - Column styling
  - Conditional styling
- Spring Boot integratsiyasi
- 5+ to'liq misol
- Best practices
- Troubleshooting

**Kimga mo'ljallangan:** Barcha foydalanuvchilar

---

### 3. Javadoc (HTML)
**Joylashuv:** `target/apidocs/index.html`

**Maqsad:** API reference dokumentatsiyasi

**Mavzular:**
- Barcha public klasslar
- Barcha public metodlar
- Parametr va return type tavsifi
- Kod misollar

**Kimga mo'ljallangan:** Dasturchilar (API reference kerak bo'lganda)

**Ochish:**
```bash
# Windows
start target/apidocs/index.html

# Linux/Mac
open target/apidocs/index.html
```

---

## 🚀 Qayerdan Boshlash

### Yangi Foydalanuvchilar

1. **README.md** ni o'qing - umumiy tushuncha olish uchun
2. **USAGE_GUIDE.md** dagi "Tezkor Boshlash" bo'limini ko'ring
3. Oddiy misol bilan sinab ko'ring

### Tajribali Foydalanuvchilar

1. **USAGE_GUIDE.md** dagi "Kengaytirilgan Funksiyalar" bo'limiga o'ting
2. Kerakli funksiyani toping
3. Misollarni ko'ring va o'z loyihangizga moslang

### API Reference Kerak Bo'lsa

1. **Javadoc** ni oching: `target/apidocs/index.html`
2. Kerakli klassni toping
3. Metod signaturalari va parametrlarni ko'ring

---

## 📦 Yaratilgan Fayllar

### JAR Fayllar

```
target/
├── excel-exporter-1.0.0.jar           (55 KB)  - Asosiy library
├── excel-exporter-1.0.0-sources.jar   (25 KB)  - Source code
└── excel-exporter-1.0.0-javadoc.jar   (226 KB) - Javadoc HTML
```

### Javadoc HTML

```
target/apidocs/
├── index.html                    - Asosiy sahifa
├── allclasses-index.html         - Barcha klasslar
├── index-all.html                - To'liq index
└── com/excelexporter/            - Package strukturasi
    ├── ExcelExporter.html
    ├── model/
    ├── core/
    ├── config/
    └── exception/
```

---

## 🔍 Tezkor Qidiruv

### Minimal API
```java
byte[] excel = ExcelExporter.export(
    "templates/report.xlsx",
    data,
    6
);
```
**Batafsil:** USAGE_GUIDE.md → "Minimal API"

### Placeholder
```java
ExportOptions options = ExportOptions.builder()
    .placeholder("B2", "Toshkent")
    .build();
```
**Batafsil:** USAGE_GUIDE.md → "Placeholder"

### Footer Formulas
```java
FooterConfig footer = FooterConfig.builder()
    .formula(3, FormulaType.SUM)
    .build();
```
**Batafsil:** USAGE_GUIDE.md → "Footer Formulas"

### Conditional Styling
```java
ExportOptions options = ExportOptions.builder()
    .conditionalStyle(3, ConditionalStyle.negative(redStyle))
    .build();
```
**Batafsil:** USAGE_GUIDE.md → "Conditional Styling"

---

## 💡 Maslahatlar

### Birinchi Marta Ishlatayotganlar Uchun

1. ✅ Oddiy template yarating
2. ✅ Minimal API bilan sinab ko'ring (faqat 3 parametr)
3. ✅ Keyin qo'shimcha funksiyalarni qo'shing

### Murakkab Loyihalar Uchun

1. ✅ USAGE_GUIDE.md dagi "Misol 4" ni ko'ring (To'liq konfiguratsiya)
2. ✅ Reusable configuration yarating
3. ✅ Best practices bo'limini o'qing

### Muammolar Bo'lsa

1. ✅ USAGE_GUIDE.md dagi "Troubleshooting" bo'limiga qarang
2. ✅ Javadoc da metod signaturalarini tekshiring
3. ✅ Misollarni qayta ko'rib chiqing

---

## 📖 Hujjatlar Versiyasi

- **Kutubxona Versiyasi:** 1.0.0
- **Hujjatlar Sanasi:** 2025-11-12
- **Javadoc Warnings:** 56 (faqat warninglar, xatolar yo'q)

---

## 🎯 Keyingi Qadamlar

1. **README.md** ni o'qing
2. **USAGE_GUIDE.md** bilan ishlashni boshlang
3. **Javadoc** ni reference sifatida ishlating
4. Loyihangizda sinab ko'ring!

---

**Muvaffaqiyatli ishlatishlar!** 🚀
