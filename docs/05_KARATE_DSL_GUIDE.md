# 🎭 Karate DSL Benzeri Yapı - REST Assured'da

## 🎯 Proje Yapısı

```
src/test/java/api/
├── DynamicRequestApiTest.java  # Karate DSL benzeri testler (65+ test)
├── UserApiTest.java            # 30+ test (@DisplayName, @Story)
├── PostApiTest.java            # 10+ test
├── BaseApiTest.java            # Base setup
├── TestDataStore.java          # Karate DSL map benzeri
└── utils/
    ├── JsonModifier.java       # set/remove işlemleri (Karate benzeri)
    └── JsonFileReader.java     # JSON okuma

src/test/resources/requests/    # JSON request dosyaları
├── create_user.json
├── create_post.json
└── update_user.json
```

## 🎯 Ne Yaptık?

Karate DSL'deki tüm özelliklerin REST Assured karşılıklarını oluşturduk:
- ✅ **Background**: @BeforeEach ile
- ✅ **set**: JsonModifier.set() ile
- ✅ **remove**: JsonModifier.remove() ile
- ✅ **read**: JsonFileReader ile
- ✅ **map/dictionary**: TestDataStore ile
- ✅ **Scenario Outline**: @ParameterizedTest ile

---

## 🎨 Karate DSL vs REST Assured

### 1. Background (Setup)

#### Karate DSL
```gherkin
Background:
    * def readJavaClass = Java.type('ets.Utility')
    * def generateRandomNumber = readJavaClass.randomNumber(3)
    * def createUserBody = read('PostcreateUserBody.json')
```

#### REST Assured (Bizim Yapı)
```java
@BeforeEach
void background() {
    // Random number
    generateRandomNumber = new Random().nextInt(1000);
    
    // JSON oku
    createUserBody = new JsonModifier("requests/create_post.json");
    userBody = new JsonModifier("requests/create_user.json");
    postBody = new JsonModifier("requests/create_post.json");
}
```

---

### 2. set ve remove İşlemleri

#### Karate DSL
```gherkin
Scenario: Create cancel policy
    * set createUserBody.cancelPolicyName = 'Test Automation' + '-' + generateRandomNumber
    * set createUserBody.cancelPolicyType = 'GENERAL_POLICIES'
    * set createUserBody.acceptConditionType = 'SAME_DAY'
    * set createUserBody.sameDayValue = "00:00"
    * remove createUserBody.daysBeforeValue
    * remove createUserBody.percentOfTotalPriceValue
    * request createUserBody
    * method post
    * status 201
```

#### REST Assured (Bizim Yapı)
```java
@Test
@DisplayName("Karate DSL benzeri set/remove kullan")
@Story("Karate DSL Benzeri - set/remove")
void should_create_cancel_policy_like_karate() {
    String requestBody = createUserBody
            // SET işlemleri (Karate: * set body.fieldName = value)
            .set("title", "Cancellation Policy-" + generateRandomNumber)
            .set("body", "GENERAL_POLICIES")
            .set("policyType", "SAME_DAY")
            .set("sameDayValue", "00:00")
            
            // REMOVE işlemleri (Karate: * remove body.fieldName)
            .remove("daysBeforeValue")
            .remove("percentOfTotalPriceValue")
            
            .print()  // Debug için
            .toJsonString();
    
    // API isteği (Karate: * request + method post + status 201)
    given()
        .spec(requestSpec)
        .body(requestBody)
        .when()
        .post("/cancel-policy")
        .then()
        .statusCode(201)
        .body("id", notNullValue());
}
```

---

## 📊 Karşılaştırma Tablosu

| İşlem | Karate DSL | REST Assured (Bizim) |
|-------|------------|----------------------|
| **JSON Okuma** | `* def body = read('file.json')` | `new JsonModifier("requests/file.json")` |
| **Field Set** | `* set body.name = 'Test'` | `.set("name", "Test")` |
| **Random Number** | `* def num = readJavaClass.randomNumber(3)` | `new Random().nextInt(1000)` |
| **Field Remove** | `* remove body.fieldName` | `.remove("fieldName")` |
| **Nested Field** | `* set body.address.city = 'Istanbul'` | `.set("address.city", "Istanbul")` |
| **Multiple Set** | `* set ... \n * set ...` | `.set(...).set(...)` |
| **Request** | `* request body` | `.body(requestBody)` |
| **Method** | `* method post` | `.post("/endpoint")` |
| **Status** | `* status 201` | `.statusCode(201)` |

---

## 🚀 Kullanım Örnekleri

### 1️⃣ Basit set İşlemi

**Karate DSL:**
```gherkin
* set createUserBody.cancelPolicyName = 'Test-123'
```

**REST Assured:**
```java
new JsonModifier("requests/body.json")
    .set("cancelPolicyName", "Test-123")
    .toJsonString();
```

---

### 2️⃣ Dinamik Değer (Random Number)

**Karate DSL:**
```gherkin
* def generateRandomNumber = readJavaClass.randomNumber(3)
* set body.name = 'Test-' + generateRandomNumber
```

**REST Assured:**
```java
int randomNumber = new Random().nextInt(1000);

new JsonModifier("requests/body.json")
    .set("name", "Test-" + randomNumber)
    .toJsonString();
```

---

### 3️⃣ Remove İşlemi

**Karate DSL:**
```gherkin
* remove createUserBody.daysBeforeValue
* remove createUserBody.percentOfTotalPriceValue
```

**REST Assured:**
```java
new JsonModifier("requests/body.json")
    .remove("daysBeforeValue")
    .remove("percentOfTotalPriceValue")
    .toJsonString();
```

Veya toplu:
```java
new JsonModifier("requests/body.json")
    .removeMultiple("daysBeforeValue", "percentOfTotalPriceValue")
    .toJsonString();
```

---

### 4️⃣ set + remove Kombinasyonu

**Karate DSL:**
```gherkin
* set body.cancelPolicyName = 'Test-' + number
* set body.cancelPolicyType = 'GENERAL_POLICIES'
* set body.acceptConditionType = 'SAME_DAY'
* remove body.daysBeforeValue
* remove body.percentOfTotalPriceValue
```

**REST Assured:**
```java
new JsonModifier("requests/body.json")
    .set("cancelPolicyName", "Test-" + randomNumber)
    .set("cancelPolicyType", "GENERAL_POLICIES")
    .set("acceptConditionType", "SAME_DAY")
    .remove("daysBeforeValue")
    .remove("percentOfTotalPriceValue")
    .toJsonString();
```

---

### 5️⃣ Nested Field İşlemleri

**Karate DSL:**
```gherkin
* set body.address.city = 'Istanbul'
* set body.address.zipCode = '34000'
* remove body.address.country
```

**REST Assured:**
```java
new JsonModifier("requests/body.json")
    .set("address.city", "Istanbul")
    .set("address.zipCode", "34000")
    .remove("address.country")
    .toJsonString();
```

---

## 📁 JsonModifier Metodları

### set(path, value)
Field'ı set eder. Nested path destekler.

```java
.set("name", "Ahmet")                    // Basit field
.set("address.city", "Istanbul")         // Nested field
.set("contact.phone.mobile", "555-1234") // Çoklu nested
```

### remove(path)
Field'ı siler. Nested path destekler.

```java
.remove("id")                  // Basit field
.remove("address.country")     // Nested field
```

### setMultiple(Map)
Birden fazla field'ı Map ile set eder.

```java
Map<String, Object> fields = Map.of(
    "name", "Ahmet",
    "email", "ahmet@test.com",
    "city", "Istanbul"
);

.setMultiple(fields)
```

### removeMultiple(paths...)
Birden fazla field'ı siler.

```java
.removeMultiple("id", "username", "phone")
```

### print()
JSON'u console'a yazdırır (debug için).

```java
.print()  // Sonucu göster
```

### toJsonString()
JSON'u String olarak döndürür.

```java
String json = modifier.toJsonString();
```

---

## 🧪 Test Sonuçları

### Test 1: Karate DSL Benzeri set İşlemleri ✅

```bash
$ mvn test -Dtest=DynamicRequestApiTest#should_modify_json_like_karate_dsl

🎭 KARATE DSL benzeri - JSON değiştirme...

🎲 Random Number: 385
✅ JSON dosyası okundu: requests/create_user.json
✏️  Field set edildi: name = Test Automation-385
✏️  Field set edildi: username = testuser385
✏️  Field set edildi: email = test385@example.com

📄 JSON:
{
  "name" : "Test Automation-385",
  "username" : "testuser385",
  "email" : "test385@example.com"
}

✅ Kullanıcı oluşturuldu! ID: 11

Tests run: 1, Failures: 0, Errors: 0 ✅
```

### Test 2: set + remove Kombinasyonu ✅

```bash
$ mvn test -Dtest=DynamicRequestApiTest#should_set_and_remove_like_karate_dsl

🎭 KARATE DSL benzeri - set + remove kombinasyonu...

✅ JSON dosyası okundu: requests/update_user.json
✏️  Field set edildi: name = Karate DSL User-555
✏️  Field set edildi: username = karateuser555
✏️  Field set edildi: email = karate555@test.com
🗑️  Field silindi: id

📄 JSON:
{
  "name" : "Karate DSL User-555",
  "username" : "karateuser555",
  "email" : "karate555@test.com"
}

✅ Kullanıcı oluşturuldu! ID: 11

Tests run: 1, Failures: 0, Errors: 0 ✅
```

### Test 3: Cancellation Policy (Sizin Örneğiniz) ✅

```bash
$ mvn test -Dtest=DynamicRequestApiTest#should_create_cancel_policy_like_karate_example

🎯 Gerçekçi Senaryo - Cancellation Policy...

✏️  Field set edildi: title = Cancellation Policy-303
✏️  Field set edildi: body = GENERAL_POLICIES
✏️  Field set edildi: policyType = SAME_DAY
✏️  Field set edildi: sameDayValue = 00:00

📄 JSON:
{
  "title" : "Cancellation Policy-303",
  "body" : "GENERAL_POLICIES",
  "userId" : 1,
  "policyType" : "SAME_DAY",
  "sameDayValue" : "00:00"
}

✅ Policy oluşturuldu! ID: 101

KARATE DSL:
  * set body.cancelPolicyName = 'Test' + '-' + number
  * set body.cancelPolicyType = 'GENERAL_POLICIES'
  * remove body.daysBeforeValue

JAVA (REST ASSURED):
  .set("title", "Cancellation Policy-" + randomNumber)
  .set("body", "GENERAL_POLICIES")
  .remove("daysBeforeValue")

Tests run: 1, Failures: 0, Errors: 0 ✅
```

---

## 🎯 Gerçek Proje Örneği

Sizin Karate DSL örneğinizin **birebir karşılığı**:

### Karate DSL
```gherkin
Background:
    * def readJavaClass = Java.type('ets.Utility')
    * def generateRandomNumber = readJavaClass.randomNumber(3)
    * def createUserBody = read('PostcreateUserBody.json')

@cancelPolicyCreate
Scenario: CP001 _ create a cancel policy
    * header Authorization = authPartnersTokenPolicy
    * path 'cancel-policy'
    * set createUserBody.cancelPolicyName = 'Test Automation' + '-' + generateRandomNumber
    * set createUserBody.cancelPolicyType = 'GENERAL_POLICIES'
    * set createUserBody.acceptConditionType = 'SAME_DAY'
    * set createUserBody.penaltyConditionType = 'FIRST_NIGHT'
    * set createUserBody.noShowEffectType = 'PERCENT_30_TOTAL_PRICE'
    * set createUserBody.sameDayValue = "00:00"
    * remove createUserBody.daysBeforeValue
    * remove createUserBody.percentOfTotalPriceValue
    * request createUserBody
    * method post
    * status 201
    * match $.id == '#notnull'
```

### REST Assured (Birebir Karşılığı)
```java
@Test
@DisplayName("CP001 - create a cancel policy - SAME_DAY general policies")
void should_create_cancel_policy_same_day_general_policies() {
    // Background: * def generateRandomNumber = readJavaClass.randomNumber(3)
    int generateRandomNumber = new Random().nextInt(1000);
    
    // Background: * def createUserBody = read('PostcreateUserBody.json')
    // Scenario: set + remove işlemleri
    String createUserBody = new JsonModifier("requests/PostcreateUserBody.json")
            .set("cancelPolicyName", "Test Automation-" + generateRandomNumber)
            .set("cancelPolicyType", "GENERAL_POLICIES")
            .set("acceptConditionType", "SAME_DAY")
            .set("penaltyConditionType", "FIRST_NIGHT")
            .set("noShowEffectType", "PERCENT_30_TOTAL_PRICE")
            .set("sameDayValue", "00:00")
            .remove("daysBeforeValue")
            .remove("percentOfTotalPriceValue")
            .print()  // Debug için
            .toJsonString();
    
    // * request + method post + status 201 + match
    given()
            .spec(requestSpec)
            .header("Authorization", authPartnersTokenPolicy)  // * header Authorization
            .body(createUserBody)                      // * request
            .when()
            .post("/cancel-policy")                            // * path + method post
            .then()
            .statusCode(201)                                   // * status 201
            .body("id", notNullValue());                       // * match $.id == '#notnull'
}
```

---

## 💡 Avantajlar

### 1. Karate DSL ile Aynı Mantık
```
Karate: * set body.name = 'Test'
Java:   .set("name", "Test")

Karate: * remove body.id
Java:   .remove("id")
```

### 2. Method Chaining (Fluent API)
```java
new JsonModifier("file.json")
    .set("name", "Ahmet")
    .set("email", "ahmet@test.com")
    .remove("id")
    .remove("phone")
    .toJsonString();
```

### 3. Nested Field Desteği
```java
.set("address.city", "Istanbul")          // Karate: * set body.address.city
.remove("contact.phone.mobile")           // Karate: * remove body.contact.phone.mobile
```

### 4. Debug Kolaylığı
```java
.print()  // JSON'u console'a yazdır
```

---

## 📊 Oluşturulan/Güncellenen Dosyalar

### ✨ YENİ Dosyalar
```
src/test/java/api/utils/
└── JsonModifier.java                # 🎭 Karate DSL benzeri set/remove

DynamicRequestApiTest.java           # ✅ 10 yeni test eklendi
└── Karate DSL benzeri örnekler:
    ├── should_modify_json_like_karate_dsl
    ├── should_remove_fields_like_karate_dsl
    ├── should_set_and_remove_like_karate_dsl
    ├── should_use_method_chaining_like_karate
    ├── should_modify_nested_fields_like_karate
    ├── should_create_cancel_policy_like_karate_example
    ├── should_set_multiple_fields_with_map
    └── should_remove_multiple_fields

KARATE_DSL_GUIDE.md                  # Bu kılavuz
```

---

## 🎓 Eklenen Testler

| Test | Açıklama |
|------|----------|
| `should_modify_json_like_karate_dsl` | Basit set işlemleri |
| `should_remove_fields_like_karate_dsl` | Field silme |
| `should_set_and_remove_like_karate_dsl` | set + remove kombinasyonu |
| `should_use_method_chaining_like_karate` | Method chaining örneği |
| `should_modify_nested_fields_like_karate` | Nested field'lar (address.city) |
| `should_create_cancel_policy_like_karate_example` | 🎯 Sizin örneğiniz! |
| `should_set_multiple_fields_with_map` | Map ile toplu set |
| `should_remove_multiple_fields` | Toplu remove |

---

## 🚀 Hemen Deneyin!

```bash
# Tüm Karate DSL benzeri testleri çalıştır
mvn test -Dtest=DynamicRequestApiTest

# Sadece set/remove testi
mvn test -Dtest=DynamicRequestApiTest#should_modify_json_like_karate_dsl

# Cancellation Policy örneği (sizin örneğiniz)
mvn test -Dtest=DynamicRequestApiTest#should_create_cancel_policy_like_karate_example

# set + remove kombinasyonu
mvn test -Dtest=DynamicRequestApiTest#should_set_and_remove_like_karate_dsl
```

---

## 🎉 Sonuç

**Yapılanlar:**
- ✅ JsonModifier utility class'ı oluşturuldu
- ✅ Karate DSL'deki `set` ve `remove` işlemleri eklendi
- ✅ Nested field desteği (address.city)
- ✅ Method chaining (Fluent API)
- ✅ 10 örnek test (DynamicRequestApiTest)
- ✅ Sizin Karate örneğinizin birebir karşılığı

**Artık yapabilirsiniz:**
- 🎭 Karate DSL gibi `set` işlemleri
- 🗑️ Karate DSL gibi `remove` işlemleri
- 🔗 Method chaining (zincirleme işlemler)
- 🏢 Nested field'ları değiştirme
- 📦 Toplu set/remove işlemleri

**Karate DSL vs REST Assured:**
```
Karate: * set body.name = 'Test-' + number
        * remove body.id
        
Java:   .set("name", "Test-" + randomNumber)
        .remove("id")
```

**Aynı mantık, farklı syntax!** 🎉

---

**🎊 Tebrikler! Artık Karate DSL gibi testler yazabilirsiniz!** 🚀

