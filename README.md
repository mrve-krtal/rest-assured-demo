# 🚀 REST Assured API Test Automation Framework

> Profesyonel API test otomasyonu projesi - Karate DSL benzeri özelliklerle, Allure raporlama ile entegre

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Maven](https://img.shields.io/badge/Maven-3.8+-blue.svg)](https://maven.apache.org/)
[![REST Assured](https://img.shields.io/badge/REST_Assured-5.3.2-green.svg)](https://rest-assured.io/)
[![JUnit 5](https://img.shields.io/badge/JUnit-5.10.1-red.svg)](https://junit.org/junit5/)
[![Allure](https://img.shields.io/badge/Allure-2.25.0-yellow.svg)](https://docs.qameta.io/allure/)

---

## 📋 İçindekiler

- [Proje Özeti](#-proje-özeti)
- [Özellikler](#-özellikler)
- [Hızlı Başlangıç](#-hızlı-başlangıç)
- [Proje Yapısı](#-proje-yapısı)
- [Test Örnekleri](#-test-örnekleri)
- [Dokümantasyon](#-dokümantasyon)
- [Allure Raporu](#-allure-raporu)

---

## 🎯 Proje Özeti

Bu proje, **REST Assured** framework'ü kullanarak JSONPlaceholder API'yi test eder. Karate DSL benzeri özellikler, Allure raporlama ve clean code prensipleri ile geliştirilmiştir.

### 📊 İstatistikler
- **65+ Test Metodu**
- **5 Test Dosyası**
- **%100 Allure Coverage**
- **Clean Code** ✅
- **JavaDoc-Free** (Sadece annotations)

---

## ✨ Özellikler

### 1. 🏗️ **BaseApiTest Pattern**
- Merkezi yapılandırma
- Kod tekrarı YOK
- Kolay bakım

### 2. 🎨 **Allure Annotations**
- `@Epic`, `@Feature`, `@Story`
- `@DisplayName`, `@Severity`
- Profesyonel raporlar

### 3. 🎭 **Karate DSL Benzeri**
- Background (`@BeforeEach`)
- `set` / `remove` (JsonModifier)
- TestDataStore (map/dictionary)
- Scenario Outline (`@ParameterizedTest`)

### 4. 📁 **JSON Dosyalarından Test**
- Dinamik request yönetimi
- Karate DSL `read()` benzeri
- Placeholder desteği

### 5. ⚡ **RequestSpecification**
- Ortak ayarlar tek yerde
- Her testte tekrar YOK
- Override desteği

---

## 🚀 Hızlı Başlangıç

### Gereksinimler
- Java 17+
- Maven 3.8+

### Kurulum ve Çalıştırma

```bash
# Projeyi klonla
git clone <repo-url>
cd rest-assured-demo

# Tüm testleri çalıştır
mvn clean test

# Allure raporu oluştur ve aç
mvn allure:serve

# Sadece belirli bir test class'ı çalıştır
mvn test -Dtest=UserApiTest

# Sadece belirli bir test metodu
mvn test -Dtest=UserApiTest#should_get_single_user
```

---

## 📁 Proje Yapısı

```
rest-assured-demo/
├── docs/                                 # 📚 Dokümantasyon (öncelik sırasına göre)
│   ├── 01_SUMMARY.md
│   ├── 02_REQUESTSPEC_GUIDE.md
│   ├── 03_ALLURE_REPORT_SUMMARY.md
│   ├── 04_ALLURE_RESULT_MANAGEMENT.md
│   ├── 05_KARATE_DSL_GUIDE.md
│   ├── 06_BACKGROUND_GUIDE.md
│   ├── 07_DYNAMIC_REQUEST_GUIDE.md
│   ├── 08_PARAMETERIZED_TEST_GUIDE.md
│   └── 09_REPORTING_GUIDE.md
├── src/
│   └── test/
│       ├── java/api/
│       │   ├── BaseApiTest.java           # 🏗️ Base sınıf
│       │   ├── RestAssured101Test.java    # 🎓 REST Assured 101 (Başlangıç Rehberi)
│       │   ├── UserApiTest.java           # 👤 30+ user testleri
│       │   ├── PostApiTest.java           # 📝 10+ post testleri
│       │   ├── DynamicRequestApiTest.java # 📁 20+ JSON testleri
│       │   ├── AllureReportTest.java     # 📊 5+ Allure örnekleri
│       │   ├── TestDataStore.java        # 💾 Veri paylaşımı
│       │   └── utils/
│       │       ├── JsonFileReader.java   # 📖 JSON okuma
│       │       └── JsonModifier.java     # ✏️ JSON modifikasyon
│       └── resources/
│           └── requests/                  # JSON request dosyaları
│               ├── create_user.json
│               ├── create_post.json
│               └── update_user.json
├── target/
│   └── allure-results/                   # Allure test sonuçları
├── README.md                             # 📖 Ana dokümantasyon
└── pom.xml                               # Maven yapılandırması
```

---

## 🧪 Test Örnekleri

### Basit GET Testi
```java
@Test
@DisplayName("Tek bir kullanıcının bilgilerini getir")
@Story("Kullanıcı Bilgisi Sorgulama")
@Severity(SeverityLevel.CRITICAL)
void should_get_single_user() {
    given()
            .log().all()
            .when()
            .get("/users/1")
            .then()
            .statusCode(200)
            .body("id", equalTo(1))
            .body("name", equalTo("Leanne Graham"));
}
```

### Parametreli Test (Karate DSL Scenario Outline Benzeri)
```java
@ParameterizedTest(name = "Kullanıcı Oluştur: {0}")
@DisplayName("Farklı verilerle kullanıcı oluştur")
@Story("Parametreli Test - CsvSource")
@Severity(SeverityLevel.CRITICAL)
@CsvSource({
        "Ahmet Yılmaz, ahmetyilmaz, ahmet@example.com",
        "Ayşe Demir, aysedemir, ayse@example.com"
})
void should_create_users(String name, String username, String email) {
    // Test kodu...
}
```

### JSON Dosyasından Test (Karate DSL Benzeri)
```java
@Test
@DisplayName("JSON dosyasından kullanıcı oluştur")
@Story("User Oluşturma - JSON Dosyasından")
void should_create_user_from_json_file() {
    String requestBody = userBody
            .set("name", "Ahmet-" + generateRandomNumber)
            .set("email", "ahmet@test.com")
            .remove("userId")
            .toJsonString();

    given()
            .spec(requestSpec)
            .body(requestBody)
            .when()
            .post("/users")
            .then()
            .statusCode(201);
}
```

---

## 📚 Dokümantasyon

| # | Dosya | Açıklama |
|---|-------|----------|
| 01 | [SUMMARY.md](docs/01_SUMMARY.md) | Proje özeti ve genel bakış |
| 02 | [REQUESTSPEC_GUIDE.md](docs/02_REQUESTSPEC_GUIDE.md) | RequestSpecification kullanım kılavuzu |
| 03 | [ALLURE_REPORT_SUMMARY.md](docs/03_ALLURE_REPORT_SUMMARY.md) | Allure raporlama kılavuzu |
| 04 | [ALLURE_RESULT_MANAGEMENT.md](docs/04_ALLURE_RESULT_MANAGEMENT.md) | Allure sonuç yönetimi |
| 05 | [KARATE_DSL_GUIDE.md](docs/05_KARATE_DSL_GUIDE.md) | Karate DSL benzerlikleri |
| 06 | [BACKGROUND_GUIDE.md](docs/06_BACKGROUND_GUIDE.md) | Background kullanım kılavuzu |
| 07 | [DYNAMIC_REQUEST_GUIDE.md](docs/07_DYNAMIC_REQUEST_GUIDE.md) | JSON dosyaları kılavuzu |
| 08 | [PARAMETERIZED_TEST_GUIDE.md](docs/08_PARAMETERIZED_TEST_GUIDE.md) | Parametreli test kılavuzu |
| 09 | [REPORTING_GUIDE.md](docs/09_REPORTING_GUIDE.md) | Raporlama stratejileri |

---

## 📊 Allure Raporu

### Rapor Oluşturma
```bash
# Testleri çalıştır
mvn clean test

# Raporu tarayıcıda aç (otomatik)
mvn allure:serve

# Veya raporu generate et
mvn allure:report
# Sonra target/site/allure-maven-plugin/index.html aç
```

### Rapor Özellikleri
- ✅ Epic ve Feature organizasyonu
- ✅ Story kategorileri
- ✅ Severity seviyeleri
- ✅ Test açıklamaları (Türkçe)
- ✅ Otomatik request/response logging
- ✅ Parametreli testler görünür
- ✅ Timeline ve grafikler

---

## 🎯 Best Practices

### ✅ YAPIN
- Test sınıflarını `BaseApiTest`'ten extend edin
- Her teste `@DisplayName` ve `@Story` ekleyin
- `requestSpec` kullanın
- JSON dosyalarını kullanın (karmaşık requestler için)
- `TestDataStore` ile veri paylaşın
- Parametreli testler yazın

### ❌ YAPMAYIN
- Setup kodunu test sınıflarına yazmayın
- JavaDoc blokları eklemeyin (annotations yeterli)
- Hard-coded değerler kullanmayın
- Kod tekrarı yapmayın

---

## 🎓 REST Assured 101 - Başlangıç Rehberi

**`RestAssured101Test.java`** - REST Assured'ı sıfırdan öğrenmek isteyenler için!

Bu test sınıfı, REST Assured kullanımını tek bir kapsamlı test case'i içinde öğretir. Hiçbir şey bilmiyormuş gibi baştan başlar ve tüm temel konuları kapsayan 12 bölümlük bir eğitim senaryosudur.

### 📚 Kapsanan Konular

#### 🔹 BÖLÜM 1-4: Temel HTTP İstekleri
- ✅ **Basit GET İsteği** - `given-when-then` pattern
- ✅ **Query Parameter** - URL'e parametre ekleme (`?_limit=3`)
- ✅ **Path Parameter** - Dinamik URL kullanımı (`/users/{id}`)
- ✅ **Header Kullanımı** - Request/Response header yönetimi

#### 🔹 BÖLÜM 5-7: CRUD İşlemleri
- ✅ **POST İsteği** - Yeni kayıt oluşturma (JSON body)
- ✅ **PUT İsteği** - Tam güncelleme
- ✅ **PATCH İsteği** - Kısmi güncelleme
- ✅ **DELETE İsteği** - Kayıt silme

#### 🔹 BÖLÜM 8-9: Doğrulama ve Veri Çekme
- ✅ **Hamcrest Matchers** - `greaterThan`, `lessThan`, `hasItem`, `notNullValue`
- ✅ **JsonPath** - Response'dan veri extraction

#### 🔹 BÖLÜM 10-12: İleri Seviye
- ✅ **RequestSpecification** - Tekrar kullanılabilir istekler
- ✅ **Response Time** - Performans kontrolü
- ✅ **Logging** - `.log().all()`, `.log().body()`, `.log().headers()`

### 🚀 Nasıl Çalıştırılır?

```bash
# Sadece REST Assured 101 testini çalıştır
mvn test -Dtest=RestAssured101Test

# Tüm çıktıları görmek için
mvn test -Dtest=RestAssured101Test | less
```

### 📖 Kod Örneği

```java
@Test
@DisplayName("REST Assured 101 - Kapsamlı Öğrenme Rehberi")
void restAssured101_KapsamliOgrenmeSenaryosu() {
    
    // BÖLÜM 1: Basit GET İsteği
    Response response = given()
            .log().all()  // Tüm request detaylarını logla
            .when()
            .get("/users/1")
            .then()
            .log().all()  // Tüm response detaylarını logla
            .statusCode(200)
            .extract().response();
    
    // Response'dan veri çekme
    int userId = response.jsonPath().getInt("id");
    String userName = response.jsonPath().getString("name");
    
    // ... 11 bölüm daha!
}
```

### 💡 Neden Bu Test?

- 🎯 **Tek bir testte her şey** - 65+ satır yorum ile açıklamalı
- 📝 **Konsol çıktıları** - Her bölümde ne olduğunu gösterir
- 🔥 **Gerçek API** - JSONPlaceholder ile canlı testler
- ✨ **Allure entegrasyonu** - Her bölüm ayrı step olarak raporlanır

### 📊 Test Çıktısı

```
========== 🎉 REST ASSURED 101 TAMAMLANDI! 🎉 ==========
✅ BÖLÜM 1: Basit GET İsteği
✅ BÖLÜM 2: Query Parameter
✅ BÖLÜM 3: Path Parameter
✅ BÖLÜM 4: Header Kullanımı
✅ BÖLÜM 5: POST İsteği (Create)
✅ BÖLÜM 6: PUT İsteği (Full Update)
✅ BÖLÜM 7: PATCH İsteği (Partial Update)
✅ BÖLÜM 8: Hamcrest Matchers
✅ BÖLÜM 9: JsonPath ile Veri Çekme
✅ BÖLÜM 10: DELETE İsteği
✅ BÖLÜM 11: RequestSpecification
✅ BÖLÜM 12: Response Time Kontrolü

🚀 Artık REST Assured kullanmaya hazırsınız!
```

---

## 🤝 Katkıda Bulunma

1. Fork yapın
2. Feature branch oluşturun (`git checkout -b feature/amazing-feature`)
3. Commit yapın (`git commit -m 'feat: Add amazing feature'`)
4. Push yapın (`git push origin feature/amazing-feature`)
5. Pull Request açın

---

## 📝 Lisans

Bu proje eğitim amaçlıdır.

---

## 👤 İletişim

Proje Sahibi: **[İsminiz]**

---

## 🎉 Teşekkürler

- [REST Assured](https://rest-assured.io/)
- [JUnit 5](https://junit.org/junit5/)
- [Allure Framework](https://docs.qameta.io/allure/)
- [JSONPlaceholder](https://jsonplaceholder.typicode.com/)

---

**⭐ Projeyi beğendiyseniz star vermeyi unutmayın!**

