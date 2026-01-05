# 📊 Rest Assured Test Raporlama Kılavuzu

## 🎯 Eklenen Raporlama Araçları

Projenize **3 farklı raporlama aracı** eklendi:

1. ✅ **Allure Report** - En popüler ve görsel rapor aracı
2. ✅ **Surefire Reports** - Maven'in yerleşik HTML raporları
3. ✅ **Console Logging** - Rest Assured'ın detaylı request/response logları

---

## 📊 1. Allure Report (ÖNERİLEN)

### 🎨 Özellikler
- ✅ Görsel ve interaktif raporlar
- ✅ Request/Response detayları otomatik eklenir
- ✅ Test adımları (steps) görünür
- ✅ Grafik ve istatistikler
- ✅ Screenshot ve attachment desteği
- ✅ Test geçmişi (history)
- ✅ Trend analizi

### 🚀 Kurulum (TAMAMLANDI!)

**pom.xml'e eklendi:**
```xml
<dependency>
    <groupId>io.qameta.allure</groupId>
    <artifactId>allure-junit5</artifactId>
    <version>2.25.0</version>
</dependency>

<dependency>
    <groupId>io.qameta.allure</groupId>
    <artifactId>allure-rest-assured</artifactId>
    <version>2.25.0</version>
</dependency>
```

**BaseApiTest'e eklendi:**
```java
.filter(new AllureRestAssured()) // Request/Response otomatik loglanır
```

---

## 🎭 Allure Annotations Kullanımı

### @Epic, @Feature, @Story
Test organizasyonu için:

```java
@Epic("API Test Otomasyonu")
@Feature("Kullanıcı Yönetimi")
@Story("Kullanıcı Sorgulama")
@Test
void should_get_user() {
    // Test kodu
}
```

**Allure Report'ta:**
- Epic → En üst seviye kategori (örn: "E-Commerce Projesi")
- Feature → Özellik grubu (örn: "Kullanıcı Yönetimi")
- Story → Spesifik senaryo (örn: "Kullanıcı Sorgulama")

### @Severity
Test önceliği belirler:

```java
@Severity(SeverityLevel.BLOCKER)  // En kritik
@Severity(SeverityLevel.CRITICAL) // Kritik
@Severity(SeverityLevel.NORMAL)   // Normal
@Severity(SeverityLevel.MINOR)    // Küçük
@Severity(SeverityLevel.TRIVIAL)  // Önemsiz
```

### @Description
Test açıklaması ekler:

```java
@Description("Bu test, ID'si verilen bir kullanıcının tüm bilgilerini API'den çeker ve doğrular.")
@Test
void should_get_user() {
    // Test kodu
}
```

### @Step
Test adımlarını gösterir:

```java
@Step("User ID {userId} için GET isteği gönder")
private Response getSingleUser(int userId) {
    return given()
        .spec(requestSpec)
        .get("/users/" + userId);
}
```

**Allure Report'ta:** Her adım ayrı olarak görünür! 🎯

### @Link, @Issue, @TmsLink
Test yönetim sistemleri ile entegrasyon:

```java
@Link(name = "API Docs", url = "https://api.example.com/docs")
@Issue("JIRA-123")
@TmsLink("TC-456")
@Test
void should_test_api() {
    // Test kodu
}
```

### @DisplayName
Test ismini özelleştirir:

```java
@DisplayName("Tek bir kullanıcının bilgilerini getir")
@Test
void should_get_single_user() {
    // Test kodu
}
```

---

## 🎬 Allure Report Nasıl Görüntülenir?

### Yöntem 1: Canlı Sunucu (ÖNERİLEN)
```bash
# 1. Testleri çalıştır
mvn clean test

# 2. Allure sunucusunu başlat (otomatik tarayıcıda açar)
mvn allure:serve
```

### Yöntem 2: Statik HTML Raporu
```bash
# 1. Testleri çalıştır
mvn clean test

# 2. Raporu oluştur
mvn allure:report

# 3. Rapor lokasyonu:
# target/site/allure-maven-plugin/index.html
```

### Yöntem 3: Allure CLI (Opsiyonel)
```bash
# Allure CLI kur (bir kez)
brew install allure  # macOS
# veya
npm install -g allure-commandline  # npm ile

# Testleri çalıştır
mvn clean test

# Raporu oluştur ve aç
allure serve target/allure-results
```

---

## 📸 Allure Report Nasıl Görünür?

### Ana Sayfa (Overview)
```
┌─────────────────────────────────────────┐
│  Allure Report                          │
├─────────────────────────────────────────┤
│  Total: 10 tests                        │
│  ✅ Passed: 9                           │
│  ❌ Failed: 1                           │
│  ⏸️  Skipped: 0                         │
│  Duration: 3.5s                         │
│                                         │
│  [Grafik: Test Durumu Pasta Grafiği]   │
│  [Grafik: Severity Dağılımı]           │
│  [Grafik: Test Süresi]                 │
└─────────────────────────────────────────┘
```

### Test Detayları
```
┌─────────────────────────────────────────┐
│  should_get_single_user_with_allure     │
├─────────────────────────────────────────┤
│  Status: ✅ Passed                      │
│  Duration: 1.2s                         │
│  Epic: API Test Otomasyonu             │
│  Feature: Kullanıcı Yönetimi           │
│  Story: Kullanıcı Sorgulama            │
│  Severity: BLOCKER                      │
│                                         │
│  Steps:                                 │
│  1. ✅ User ID 1 için GET isteği gönder│
│     Request: GET /users/1               │
│     Response: 200 OK                    │
│  2. ✅ User response'unu doğrula        │
│  3. ✅ Kullanıcı detaylarını logla      │
│                                         │
│  Attachments:                           │
│  📎 Request                             │
│  📎 Response Body                       │
│  📎 User Details                        │
└─────────────────────────────────────────┘
```

---

## 💡 Allure Report Örnek Test

**AllureReportTest.java** oluşturuldu! İçerik:

```java
@Epic("API Test Otomasyonu")
@Feature("Kullanıcı Yönetimi")
public class AllureReportTest extends BaseApiTest {

    @Test
    @Story("Kullanıcı Sorgulama")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("Tek bir kullanıcının bilgilerini getir")
    @Description("Bu test, ID'si verilen bir kullanıcının tüm bilgilerini API'den çeker ve doğrular.")
    void should_get_single_user_with_allure_report() {
        Response response = getSingleUser(1);
        validateUserResponse(response, 1);
        printUserDetails(response);
    }

    @Step("User ID {userId} için GET isteği gönder")
    private Response getSingleUser(int userId) {
        return given()
            .spec(requestSpec)
            .get("/users/" + userId);
    }
}
```

**Test edebilirsiniz:**
```bash
mvn test -Dtest=AllureReportTest#should_get_single_user_with_allure_report
mvn allure:serve
```

---

## 📋 2. Surefire Reports (Maven Yerleşik)

### 🎨 Özellikler
- ✅ Maven ile otomatik gelir
- ✅ Basit HTML raporları
- ✅ Test sonuçları XML formatında
- ✅ Herhangi bir ek kurulum gerekmez

### 📍 Rapor Lokasyonu
```
target/surefire-reports/
├── TEST-api.UserApiTest.xml      # XML rapor
├── api.UserApiTest.txt           # Text rapor
└── index.html                    # HTML rapor (oluşturulursa)
```

### 🚀 Nasıl Görüntülenir?
```bash
# Testleri çalıştır
mvn clean test

# Raporları görmek için:
open target/surefire-reports/TEST-api.UserApiTest.xml
# veya
cat target/surefire-reports/api.UserApiTest.txt
```

---

## 🖥️ 3. Console Logging (Rest Assured)

### 🎨 Özellikler
- ✅ Request/Response detayları console'da
- ✅ Real-time gösterim
- ✅ Debug için mükemmel

### 📝 Kullanım

**Tüm requesti logla:**
```java
given()
    .log().all()  // Request'in her şeyini göster
    .when()
    .get("/users/1");
```

**Sadece hatalı durumları logla:**
```java
given()
    .log().ifValidationFails()  // Sadece test fail olursa logla
    .when()
    .get("/users/1");
```

**Response'u logla:**
```java
given()
    .when()
    .get("/users/1")
    .then()
    .log().all()  // Response'un her şeyini göster
    .statusCode(200);
```

**BaseApiTest'te zaten var:**
```java
requestSpec = given()
    .filter(new AllureRestAssured())  // Allure için
    .log().ifValidationFails();       // Console için
```

---

## 📊 Raporlama Karşılaştırması

| Özellik | Allure | Surefire | Console |
|---------|--------|----------|---------|
| **Görsellik** | ⭐⭐⭐⭐⭐ | ⭐⭐ | ⭐ |
| **Detay Seviyesi** | ⭐⭐⭐⭐⭐ | ⭐⭐⭐ | ⭐⭐⭐⭐⭐ |
| **Kurulum Kolaylığı** | ⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ |
| **Test Adımları** | ✅ | ❌ | ❌ |
| **Request/Response** | ✅ | ❌ | ✅ |
| **Grafikler** | ✅ | ❌ | ❌ |
| **Trend Analizi** | ✅ | ❌ | ❌ |
| **Attachment** | ✅ | ❌ | ❌ |
| **Test History** | ✅ | ❌ | ❌ |
| **ÖNERİ** | ⭐ En İyi | Basit | Debug |

---

## 🎯 Hangi Raporlama Aracını Kullanmalıyım?

### Allure (ÖNERİLEN) 🏆
**Ne zaman:**
- ✅ Profesyonel raporlar gerektiğinde
- ✅ Stakeholder'lara sunum yapacaksanız
- ✅ Test geçmişini takip etmek istiyorsanız
- ✅ Grafik ve istatistiklere ihtiyacınız varsa

**Komut:**
```bash
mvn clean test
mvn allure:serve
```

### Surefire
**Ne zaman:**
- ✅ Basit raporlara ihtiyacınız varsa
- ✅ CI/CD pipeline'da hızlı kontrol için
- ✅ XML formatında sonuçlar gerekiyorsa

**Komut:**
```bash
mvn clean test
# Raporlar otomatik target/surefire-reports/'ta
```

### Console Logging
**Ne zaman:**
- ✅ Debug yaparken
- ✅ Hızlı test yaparken
- ✅ Request/Response detaylarını görmek istiyorsanız

**Komut:**
```bash
mvn test -Dtest=UserApiTest#should_get_user
# Console'da tüm detaylar görünür
```

---

## 🚀 Hızlı Başlangıç

### 1. Testleri Çalıştır
```bash
mvn clean test
```

### 2. Allure Raporu Aç
```bash
mvn allure:serve
```

### 3. Tarayıcıda Otomatik Açılır! 🎉

**İlk defa çalıştırıyorsanız:**
```bash
# Allure CLI'yi kur (opsiyonel)
brew install allure  # macOS
```

---

## 📁 Proje Yapısı (Raporlama ile)

```
rest-assured-demo/
├── src/test/java/api/
│   ├── BaseApiTest.java          # ✅ AllureRestAssured filter eklendi
│   ├── UserApiTest.java          # Mevcut testler
│   ├── PostApiTest.java          # Mevcut testler
│   ├── AllureReportTest.java    # ✨ YENİ - Allure annotation örnekleri
│   └── TestDataStore.java        # Test data
│
├── src/test/resources/
│   └── allure.properties         # ✨ YENİ - Allure yapılandırması
│
├── target/
│   ├── allure-results/           # ✨ Allure test sonuçları
│   ├── surefire-reports/         # Maven Surefire raporları
│   └── site/allure-maven-plugin/ # ✨ Allure HTML raporu
│
└── pom.xml                       # ✅ Allure dependency'leri eklendi
```

---

## 🎓 Allure Annotation Özeti

| Annotation | Açıklama | Örnek |
|------------|----------|-------|
| `@Epic` | En üst kategori | "E-Commerce Projesi" |
| `@Feature` | Özellik grubu | "Kullanıcı Yönetimi" |
| `@Story` | Spesifik senaryo | "Kullanıcı Sorgulama" |
| `@Severity` | Test önceliği | BLOCKER, CRITICAL, NORMAL |
| `@Description` | Test açıklaması | "Bu test..." |
| `@DisplayName` | Test adı | "Kullanıcı getir" |
| `@Step` | Test adımı | "User ID {id} için istek" |
| `@Link` | Dokümantasyon linki | "API Docs" |
| `@Issue` | JIRA/Issue linki | "JIRA-123" |
| `@TmsLink` | Test yönetim linki | "TC-456" |

---

## 💡 İpuçları

### 1. Request/Response Otomatik Loglanır
```java
// BaseApiTest'te zaten ekli:
.filter(new AllureRestAssured())

// Her test otomatik olarak request/response'u Allure'a ekler!
```

### 2. Custom Attachment Ekle
```java
Allure.addAttachment("Custom Data", "text/plain", "Important info");
Allure.addAttachment("Response Body", "application/json", response.asString());
```

### 3. Parametre Ekle
```java
@Step("User ID {userId} için istek gönder")
private Response getUser(int userId) {
    Allure.parameter("userId", userId);
    // Request kodu...
}
```

### 4. Test Durumunu Kontrol Et
```java
if (condition) {
    Allure.step("Koşul sağlandı", () -> {
        // Test adımı
    });
}
```

---

## 🎉 Sonuç

**Eklenen Özellikler:**
- ✅ Allure Report entegrasyonu
- ✅ AllureRestAssured filter (otomatik request/response logging)
- ✅ Allure annotation örnekleri (AllureReportTest)
- ✅ @Step, @Severity, @Epic, @Feature, @Story kullanımı
- ✅ Surefire Reports (zaten mevcut)
- ✅ Console Logging (zaten mevcut)

**Artık yapabilirsiniz:**
- 🎯 Profesyonel görsel raporlar oluşturabilirsiniz
- 📊 Test sonuçlarını grafiklerle görebilirsiniz
- 📝 Test adımlarını detaylı takip edebilirsiniz
- 🔗 JIRA/TestRail ile entegre edebilirsiniz
- 📈 Test geçmişini ve trendleri analiz edebilirsiniz

**Komutlar:**
```bash
# Testleri çalıştır ve rapor göster
mvn clean test
mvn allure:serve

# Sadece belirli testi çalıştır
mvn test -Dtest=AllureReportTest
mvn allure:serve
```

---

**🎊 Tebrikler! Artık profesyonel test raporlarınız var!** 🚀

Raporları görüntülemek için:
```bash
mvn clean test && mvn allure:serve
```

