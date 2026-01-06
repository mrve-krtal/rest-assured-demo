# 🎓 REST Assured 101 - Başlangıç Rehberi

## 📘 RestAssured101Test.java Nedir?

Bu test sınıfı, REST Assured framework'ünü **hiçbir şey bilmiyormuş gibi** sıfırdan öğretmek için tasarlanmış kapsamlı bir eğitim senaryosudur.

Tek bir test metodu içinde **12 bölüm** halinde tüm temel konuları kapsayan, her satırı açıklamalı, konsol çıktılı bir öğrenme kaynağıdır.

---

## 🎯 Kimler İçin?

- ✅ REST Assured'a yeni başlayanlar
- ✅ API test otomasyonunu öğrenmek isteyenler
- ✅ Given-When-Then pattern'ini anlamak isteyenler
- ✅ Hızlı referans arayan deneyimli geliştiriciler

---

## 📚 İçerik (12 Bölüm)

### 🟢 Temel HTTP İstekleri (Bölüm 1-4)

#### BÖLÜM 1: Basit GET İsteği
```java
Response response = given()
        .log().all()  // Request'in tüm detaylarını logla
        .when()
        .get("/users/1")
        .then()
        .log().all()  // Response'un tüm detaylarını logla
        .statusCode(200)
        .extract().response();
```
**Öğrendikleriniz:**
- `given-when-then` pattern nedir?
- Log nasıl alınır?
- Status code nasıl kontrol edilir?
- Response nasıl extract edilir?

---

#### BÖLÜM 2: Query Parameter
```java
given()
        .queryParam("_limit", 3)  // ?_limit=3
        .when()
        .get("/users")
        .then()
        .body("size()", equalTo(3));
```
**Öğrendikleriniz:**
- Query parameter nasıl eklenir?
- Array boyutu nasıl kontrol edilir?
- Body doğrulaması nasıl yapılır?

---

#### BÖLÜM 3: Path Parameter
```java
given()
        .pathParam("userId", 5)
        .when()
        .get("/users/{userId}")  // /users/5
        .then()
        .statusCode(200);
```
**Öğrendikleriniz:**
- Dinamik URL nasıl oluşturulur?
- Path parameter nedir?

---

#### BÖLÜM 4: Header Kullanımı
```java
given()
        .header("Accept", "application/json")
        .header("User-Agent", "RestAssured-Tutorial")
        .when()
        .get("/users/1")
        .then()
        .header("Content-Type", containsString("json"));
```
**Öğrendikleriniz:**
- Request header nasıl eklenir?
- Response header nasıl doğrulanır?

---

### 🔵 CRUD İşlemleri (Bölüm 5-7)

#### BÖLÜM 5: POST İsteği (Create)
```java
String requestBody = """
        {
            "name": "Test Kullanıcısı",
            "email": "test@example.com"
        }
        """;

Response response = given()
        .header("Content-Type", "application/json")
        .body(requestBody)
        .when()
        .post("/users")
        .then()
        .statusCode(201)
        .body("name", equalTo("Test Kullanıcısı"))
        .extract().response();
```
**Öğrendikleriniz:**
- POST isteği nasıl gönderilir?
- JSON body nasıl eklenir?
- 201 Created status code
- Response'dan ID çekme

---

#### BÖLÜM 6: PUT İsteği (Full Update)
```java
String updateBody = """
        {
            "id": 1,
            "name": "Güncellenmiş Kullanıcı",
            "email": "updated@example.com"
        }
        """;

given()
        .header("Content-Type", "application/json")
        .body(updateBody)
        .when()
        .put("/users/1")
        .then()
        .statusCode(200);
```
**Öğrendikleriniz:**
- PUT ile tam güncelleme
- POST vs PUT farkı

---

#### BÖLÜM 7: PATCH İsteği (Partial Update)
```java
String patchBody = """
        {
            "email": "patched@example.com"
        }
        """;

given()
        .body(patchBody)
        .when()
        .patch("/users/1")
        .then()
        .body("email", equalTo("patched@example.com"));
```
**Öğrendikleriniz:**
- PATCH ile kısmi güncelleme
- PUT vs PATCH farkı

---

### 🟡 Doğrulama ve Veri Çekme (Bölüm 8-9)

#### BÖLÜM 8: Hamcrest Matchers
```java
given()
        .when()
        .get("/users")
        .then()
        .body("size()", greaterThan(5))
        .body("size()", lessThan(20))
        .body("[0].id", instanceOf(Integer.class))
        .body("[0].name", not(emptyString()))
        .body("[0].email", matchesRegex(".*@.*\\..*"))
        .body("id", everyItem(notNullValue()))
        .body("username", hasItem("Bret"));
```
**Öğrendikleriniz:**
- `greaterThan`, `lessThan` - Karşılaştırma
- `instanceOf` - Tip kontrolü
- `not`, `emptyString` - Negatif kontrol
- `matchesRegex` - Regex doğrulama
- `everyItem` - Liste elemanları kontrolü
- `hasItem` - Liste içinde arama

---

#### BÖLÜM 9: JsonPath ile Veri Çekme
```java
Response response = given()
        .when()
        .get("/users")
        .then()
        .extract().response();

// Tek değer çekme
int firstUserId = response.jsonPath().getInt("[0].id");
String firstUserName = response.jsonPath().getString("[0].name");
String city = response.jsonPath().getString("[0].address.city");

// Liste olarak çekme
var allNames = response.jsonPath().getList("name", String.class);
var allIds = response.jsonPath().getList("id", Integer.class);
```
**Öğrendikleriniz:**
- JsonPath syntax
- İç içe nesne erişimi (address.city)
- Liste çekme
- Tip dönüşümü

---

### 🔴 İleri Seviye (Bölüm 10-12)

#### BÖLÜM 10: DELETE İsteği
```java
given()
        .when()
        .delete("/users/1")
        .then()
        .statusCode(200);
```
**Öğrendikleriniz:**
- DELETE isteği
- CRUD döngüsü tamamlandı!

---

#### BÖLÜM 11: RequestSpecification
```java
// Ortak özellikleri tanımla
RequestSpecification commonSpec = given()
        .header("Content-Type", "application/json")
        .header("Accept", "application/json")
        .log().all();

// Tekrar kullan
commonSpec.when().get("/users/1").then().statusCode(200);
commonSpec.when().get("/users/2").then().statusCode(200);
```
**Öğrendikleriniz:**
- Kod tekrarını önleme
- Reusable request spec
- DRY prensibi

---

#### BÖLÜM 12: Response Time Kontrolü
```java
long responseTime = given()
        .when()
        .get("/users")
        .then()
        .time(lessThan(5000L))  // 5 saniyeden hızlı olmalı
        .extract()
        .time();

System.out.println("⏱️ Response süresi: " + responseTime + " ms");
```
**Öğrendikleriniz:**
- Performans testi
- Response time kontrolü
- Time assertion

---

## 🚀 Nasıl Çalıştırılır?

### 1️⃣ Sadece Bu Testi Çalıştır
```bash
mvn test -Dtest=RestAssured101Test
```

### 2️⃣ Tüm Çıktıları Gör
```bash
mvn test -Dtest=RestAssured101Test | less
```

### 3️⃣ Allure Raporu Oluştur
```bash
mvn clean test -Dtest=RestAssured101Test
allure serve target/allure-results
```

---

## 📊 Test Çıktısı Örneği

Test çalıştığında konsolda şöyle bir çıktı görürsünüz:

```
========== BÖLÜM 1: BASIT GET İSTEĞİ ==========
Request method: GET
Request URI:    https://jsonplaceholder.typicode.com/users/1
...
📌 Kullanıcı ID: 1
📌 Kullanıcı Adı: Leanne Graham
📌 Email: Sincere@april.biz

========== BÖLÜM 2: QUERY PARAMETER KULLANIMI ==========
Request URI:    https://jsonplaceholder.typicode.com/users?_limit=3
...
✅ Query parameter ile 3 kullanıcı başarıyla getirildi

========== BÖLÜM 3: PATH PARAMETER KULLANIMI ==========
...
✅ Kullanıcı 5 için isim: Chelsey Dietrich

...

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

## 🎯 Sıradaki Adımlar

Bu testi tamamladıktan sonra:

1. ✅ **UserApiTest.java** - 30+ gerçek test örneği
2. ✅ **PostApiTest.java** - Post API testleri
3. ✅ **DynamicRequestApiTest.java** - JSON dosyalarından test
4. ✅ **AllureReportTest.java** - Raporlama örnekleri

---

## 💡 İpuçları

### Test Kodu Nasıl Okunur?

1. **Yukarıdan aşağıya** okuyun - sıralı öğrenme
2. **Yorumları atlayın** - koda odaklanın
3. **Konsol çıktılarına bakın** - ne olduğunu görün
4. **Kendi değerlerinizle deneyin** - öğrenmenin en iyi yolu

### Hata Çözümleme

```java
// ❌ YANLIŞ
given()
    .get("/users/1")  // given() sonra get() yanlış!
    
// ✅ DOĞRU
given()
    .when()
    .get("/users/1")  // when() mutlaka olmalı!
```

### Best Practices

```java
// ✅ İyi: Ayrı satırlarda
given()
    .log().all()
    .when()
    .get("/users/1")
    .then()
    .statusCode(200);

// ❌ Kötü: Tek satırda
given().log().all().when().get("/users/1").then().statusCode(200);
```

---

## 📚 Ek Kaynaklar

- 📖 [REST Assured Resmi Dökümantasyonu](https://rest-assured.io/)
- 📖 [Hamcrest Matchers](http://hamcrest.org/JavaHamcrest/)
- 📖 [JSONPlaceholder API](https://jsonplaceholder.typicode.com/)
- 📖 [JUnit 5 Guide](https://junit.org/junit5/docs/current/user-guide/)

---

## 🎓 Sertifika

Bu testi başarıyla çalıştırdıysanız ve anladıysanız:

```
🎉 TEBRİKLER! 🎉

REST Assured temellerini başarıyla öğrendiniz!

Şunları yapabiliyorsunuz:
✅ GET, POST, PUT, PATCH, DELETE istekleri gönderme
✅ Request/Response doğrulama
✅ JSON path ile veri çekme
✅ Hamcrest matchers kullanma
✅ Profesyonel test yazma

🚀 Sıradaki seviye: UserApiTest.java
```

---

## 🤝 Katkıda Bulunun

Bu rehberde eksik/hatalı bir şey bulduysanız:

1. Issue açın
2. Pull request gönderin
3. Geri bildirim verin

---

**⭐ Faydalı buldunuz mu? Star vermeyi unutmayın!**

**📧 Sorularınız için:** GitHub Issues

---

**Son Güncelleme:** 6 Ocak 2026
**Versiyon:** 1.0
**Yazar:** Merve Kartal

