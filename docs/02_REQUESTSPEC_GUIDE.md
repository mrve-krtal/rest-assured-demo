# 🎯 RequestSpecification ve BaseApiTest Kullanımı

## 📚 Güncel Proje Yapısı

```
src/test/java/api/
├── BaseApiTest.java           # 🏗️ Base class - Ortak ayarlar burada
├── UserApiTest.java           # 👤 30+ user CRUD testi (extends BaseApiTest)
├── PostApiTest.java           # 📝 10+ post CRUD testi (extends BaseApiTest)
├── DynamicRequestApiTest.java # 📁 JSON dosyalarından testler (extends BaseApiTest)
├── AllureReportTest.java     # 📊 Allure raporlama (extends BaseApiTest)
├── TestDataStore.java        # 💾 Test verilerini paylaşmak için
└── utils/
    ├── JsonFileReader.java   # 📖 JSON dosyalarını okuma
    └── JsonModifier.java     # ✏️ JSON modifikasyonu (set/remove)
```

## 🎯 RequestSpecification Nedir?

**RequestSpecification**, API request'lerinin sabit ayarlarını tek yerde toplamaya yarar:
- Base URI
- Headers (Content-Type, Accept, vb.)
- Logging ayarları
- Authentication bilgileri

### ❌ ÖNCE (Her testte tekrar)
```java
public class UserApiTest {
    @Test
    @DisplayName("Kullanıcı bilgisi getir")
    void should_get_user() {
        given()
            .baseUri("https://jsonplaceholder.typicode.com")
            .contentType("application/json")
            .header("Accept", "application/json")
            .log().ifValidationFails()
            .when()
            .get("/users/1")
            .then()
            .statusCode(200);
    }
}
```

### ✅ SONRA (Tek satır!)
```java
@Epic("JSONPlaceholder API Test Otomasyonu")
@Feature("Kullanıcı Yönetimi")
public class UserApiTest extends BaseApiTest {
    @Test
    @DisplayName("Kullanıcı bilgisi getir")
    @Story("Kullanıcı Sorgulama")
    @Severity(SeverityLevel.CRITICAL)
    void should_get_user() {
        given()
            .spec(requestSpec) // Tüm ayarlar burada!
            .when()
            .get("/users/1")
            .then()
            .statusCode(200);
    }
}
```

## 🏗️ BaseApiTest - Ortak Yapı

**BaseApiTest** sınıfı, tüm test class'larının extend edeceği base class'tır.

### Özellikler:
✅ **Merkezi yapılandırma**: Base URI, headers gibi ayarlar tek yerde  
✅ **Kod tekrarını önler**: Her test class'ında setup yazmaya gerek yok  
✅ **Kolay bakım**: Base URI değişirse sadece bir yerde güncellersiniz  
✅ **Tutarlılık**: Tüm testler aynı ayarları kullanır  
✅ **Helper metodlar**: Özel spec'ler için hazır metodlar  

### BaseApiTest İçeriği:
```java
public class BaseApiTest {
    protected static RequestSpecification requestSpec;
    
    @BeforeAll
    static void baseSetup() {
        RestAssured.baseURI = "https://jsonplaceholder.typicode.com";
        
        requestSpec = given()
                .baseUri("https://jsonplaceholder.typicode.com")
                .contentType("application/json")
                .header("Accept", "application/json")
                .log().ifValidationFails();
    }
    
    // Helper metodlar
    protected static RequestSpecification createAuthenticatedRequestSpec(String token) { ... }
    protected static RequestSpecification createRequestSpecWithHeaders(Map<String, String> headers) { ... }
}
```

## 🚀 Yeni Test Class'ı Oluşturma

### Adım 1: BaseApiTest'i Extend Et
```java
public class CommentApiTest extends BaseApiTest {
    // BaseApiTest.baseSetup() otomatik çalışır
    // requestSpec otomatik kullanılabilir
}
```

### Adım 2: İhtiyacınız Varsa Özel Setup Ekleyin
```java
@BeforeAll
static void commentApiTestSetup() {
    System.out.println("📄 CommentApiTest başlatılıyor...");
    clear(); // TestDataStore'u temizle
}
```

### Adım 3: Test Metodlarını Yazın
```java
@Test
void should_get_comments() {
    given()
        .spec(requestSpec) // BaseApiTest'ten gelen spec!
        .when()
        .get("/comments")
        .then()
        .statusCode(200);
}
```

## 💡 Avantajlar

### 🔴 BaseApiTest OLMADAN (Eski Yöntem)
```java
// UserApiTest.java
@BeforeAll
static void setup() {
    RestAssured.baseURI = "https://...";
    requestSpec = given()
        .baseUri("https://...")
        .contentType("application/json")
        .header("Accept", "application/json");
}

// PostApiTest.java
@BeforeAll
static void setup() {
    RestAssured.baseURI = "https://...";  // TEKRAR!
    requestSpec = given()
        .baseUri("https://...")            // TEKRAR!
        .contentType("application/json")   // TEKRAR!
        .header("Accept", "application/json"); // TEKRAR!
}

// CommentApiTest.java
@BeforeAll
static void setup() {
    RestAssured.baseURI = "https://...";  // YİNE TEKRAR!
    requestSpec = given()
        .baseUri("https://...")            // YİNE TEKRAR!
        .contentType("application/json")   // YİNE TEKRAR!
        .header("Accept", "application/json"); // YİNE TEKRAR!
}

// ❌ Sorunlar:
// - Her class'ta aynı kodu yazdık (20+ satır x 3 = 60+ satır)
// - Base URI değişirse 3 yerde güncellemek gerekir
// - Hata riski yüksek
// - Bakım maliyeti yüksek
```

### 🟢 BaseApiTest İLE (Yeni Yöntem)
```java
// BaseApiTest.java (Tek bir kez yazıldı!)
@BeforeAll
static void baseSetup() {
    RestAssured.baseURI = "https://...";
    requestSpec = given()
        .baseUri("https://...")
        .contentType("application/json")
        .header("Accept", "application/json");
}

// UserApiTest.java
public class UserApiTest extends BaseApiTest {
    // Setup yok! BaseApiTest halletti! 🎉
}

// PostApiTest.java
public class PostApiTest extends BaseApiTest {
    // Setup yok! BaseApiTest halletti! 🎉
}

// CommentApiTest.java
public class CommentApiTest extends BaseApiTest {
    // Setup yok! BaseApiTest halletti! 🎉
}

// ✅ Avantajlar:
// - Setup kodu sadece 1 yerde (BaseApiTest)
// - Base URI değişirse sadece BaseApiTest'i güncellersiniz
// - Hata riski düşük
// - Bakım maliyeti çok düşük
// - Yeni test class'ı açmak 2 dakika!
```

## 📊 Karşılaştırma Tablosu

| Özellik | Eski Yöntem (BaseApiTest YOK) | Yeni Yöntem (BaseApiTest VAR) |
|---------|-------------------------------|-------------------------------|
| Setup Kodu | Her class'ta 15-20 satır | Sadece BaseApiTest'te |
| Kod Tekrarı | ❌ Çok fazla | ✅ Yok |
| Bakım Maliyeti | ❌ Yüksek | ✅ Düşük |
| Base URI Değişimi | ❌ Tüm class'ları güncelle | ✅ Sadece BaseApiTest'i güncelle |
| Yeni Test Class'ı | ❌ 10-15 dakika | ✅ 2 dakika |
| Tutarlılık | ❌ Her class farklı olabilir | ✅ Tümü aynı |
| Hata Riski | ❌ Yüksek | ✅ Düşük |

## 🎨 requestSpec Kullanım Örnekleri

### 1️⃣ Basit GET İsteği
```java
given()
    .spec(requestSpec)
    .when()
    .get("/users/1")
    .then()
    .statusCode(200);
```

### 2️⃣ POST İsteği (Content-Type spec'te!)
```java
String body = """
    { "name": "Ahmet", "email": "ahmet@example.com" }
    """;

given()
    .spec(requestSpec)  // Content-Type: application/json zaten var!
    .body(body)
    .when()
    .post("/users")
    .then()
    .statusCode(201);
```

### 3️⃣ Spec'i Override Etme
```java
given()
    .spec(requestSpec)                        // Base ayarları kullan
    .header("X-Custom-Header", "value")       // Ekstra header ekle
    .queryParam("limit", 10)                  // Query param ekle
    .when()
    .get("/users")
    .then()
    .statusCode(200);
```

### 4️⃣ Auth Spec Kullanma (BaseApiTest'ten)
```java
var authSpec = createAuthenticatedRequestSpec("Bearer token123");

given()
    .spec(authSpec)  // Authorization header dahil!
    .when()
    .get("/users/1")
    .then()
    .statusCode(200);
```

## 🎯 BaseApiTest Helper Metodları

### 1. createAuthenticatedRequestSpec()
Authentication gerektiren API'ler için:
```java
var authSpec = createAuthenticatedRequestSpec("Bearer your-token");
given().spec(authSpec).when().get("/protected/resource");
```

### 2. createRequestSpecWithHeaders()
Özel header'lı istekler için:
```java
var customSpec = createRequestSpecWithHeaders(
    Map.of(
        "X-API-Key", "key123",
        "X-Client-ID", "client456"
    )
);
given().spec(customSpec).when().get("/users");
```

### 3. createRequestSpec()
Farklı base URI için:
```java
var devSpec = createRequestSpec("https://dev-api.example.com");
given().spec(devSpec).when().get("/users");
```

## 📝 Best Practices

### ✅ DO (Yapın)
- Tüm test class'larını BaseApiTest'ten extend edin
- requestSpec'i her istek için kullanın
- Ortak ayarları BaseApiTest'e ekleyin
- Özel ayarlar için BaseApiTest'e helper metodlar ekleyin

### ❌ DON'T (Yapmayın)
- Her test class'ında ayrı setup yazmayın
- Base URI'ı hard-code etmeyin
- requestSpec'i kullanmadan given() yazmayın
- Ortak ayarları test metodlarında tekrar yazmayın

## 🎓 Örnek Senaryo

### Senaryo: Yeni bir "CommentApiTest" class'ı açmak istiyorsunuz

#### Eski Yöntem (10-15 dakika):
1. ❌ CommentApiTest.java oluştur
2. ❌ @BeforeAll setup() metodunu yaz
3. ❌ RestAssured.baseURI'ı ayarla
4. ❌ requestSpec'i oluştur
5. ❌ Base URI'ı yaz
6. ❌ contentType ekle
7. ❌ Accept header ekle
8. ❌ Logging ayarlarını ekle
9. ✅ Test metodlarını yaz

#### Yeni Yöntem (2 dakika):
1. ✅ CommentApiTest.java oluştur
2. ✅ `extends BaseApiTest` ekle
3. ✅ Test metodlarını yaz
4. ✅ BİTTİ! 🎉

## 🚀 Sonuç

**RequestSpecification + BaseApiTest** kombinasyonu:
- ⚡ Hızlı test yazımı
- 🎯 Temiz kod
- 🔧 Kolay bakım
- 🛡️ Hata riskini azaltır
- 📦 Merkezi yönetim
- 🎨 Tutarlı test yapısı

**Bakım Maliyeti Karşılaştırması:**
- 3 test class'ı var
- Base URI değişti
- **Eski yöntem**: 3 dosyayı güncelle (15-20 dakika)
- **Yeni yöntem**: Sadece BaseApiTest'i güncelle (2 dakika)

**Kod Satırı Tasarrufu:**
- Her test class'ında ~20 satır setup kodu
- 10 test class'ı = 200 satır setup kodu
- BaseApiTest ile: Sadece 30 satır (bir kez!)
- **Tasarruf**: 170 satır kod! 🎉

---

**💡 Önemli Not**: Bu yapı profesyonel projelerde standart yaklaşımdır. Öğrenin, kullanın, takdir edin! 🚀

---

## 📊 Test Raporlama

Projeye **Allure Report** entegrasyonu eklendi!

### 🎯 Özellikler
- ✅ Görsel ve interaktif raporlar
- ✅ Request/Response detayları otomatik eklenir
- ✅ Test adımları (@Step) görünür
- ✅ Grafik ve istatistikler
- ✅ Test geçmişi ve trend analizi

### 🚀 Hızlı Kullanım

```bash
# 1. Testleri çalıştır
mvn clean test

# 2. Allure raporunu aç (otomatik tarayıcıda açılır)
mvn allure:serve
```

### 📝 Allure Annotations

```java
@Epic("API Test Otomasyonu")
@Feature("Kullanıcı Yönetimi")
@Story("Kullanıcı Sorgulama")
@Severity(SeverityLevel.BLOCKER)
@DisplayName("Kullanıcı bilgilerini getir")
@Test
void should_get_user() {
    Response response = getUser(1);
    validateUser(response);
}

@Step("User ID {userId} için GET isteği")
private Response getUser(int userId) {
    return given()
        .spec(requestSpec)  // BaseApiTest'ten gelen spec
        .get("/users/" + userId);
}
```

### 🎨 Allure Report Nasıl Görünür?

```
┌─────────────────────────────────────────┐
│  Allure Report - Dashboard              │
├─────────────────────────────────────────┤
│  Total: 10 tests                        │
│  ✅ Passed: 9                           │
│  ❌ Failed: 1                           │
│  Duration: 3.5s                         │
│                                         │
│  [📊 Test Durumu Grafiği]              │
│  [📈 Severity Dağılımı]                │
│  [⏱️  Test Süresi Analizi]             │
│                                         │
│  Epic: API Test Otomasyonu             │
│  ├── Feature: Kullanıcı Yönetimi       │
│  │   ├── Story: Kullanıcı Sorgulama ✅ │
│  │   └── Story: Kullanıcı Oluşturma ✅ │
│  └── Feature: Post Yönetimi            │
│      └── Story: Post Listesi ✅        │
└─────────────────────────────────────────┘
```

### 📚 Detaylı Raporlama Kılavuzu

Tüm detaylar için: **[REPORTING_GUIDE.md](REPORTING_GUIDE.md)**
- Allure annotation'ları (@Epic, @Feature, @Story, @Step, @Severity)
- Surefire Reports
- Console Logging
- Best practices
- Örnek testler (AllureReportTest.java)

### ✨ BaseApiTest'te Otomatik Aktif

```java
requestSpec = given()
    .filter(new AllureRestAssured())  // 📊 Request/Response otomatik loglanır
    .contentType("application/json")
    // ...diğer ayarlar
```

**Her test otomatik olarak Allure'a eklenir!** Ek kod yazmaya gerek yok! 🎉

---
