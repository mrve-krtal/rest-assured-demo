# 🎯 Parametreli Testler - Karate DSL Scenario Outline Benzeri
## 📁 Güncel Proje Yapısı
\`\`\`
src/test/java/api/
├── UserApiTest.java            # 30+ test (ParameterizedTest dahil) ✅
├── DynamicRequestApiTest.java  # 20+ test (Data-driven) ✅
├── PostApiTest.java            # 10+ test ✅
├── BaseApiTest.java            # Base setup (requestSpec)
└── TestDataStore.java          # Veri paylaşımı
\`\`\`
## 🎯 Ne Var?
**UserApiTest.java** dosyasında **2 adet ParameterizedTest** örneği:
1. ✅ **@CsvSource**: Basit data-driven testler (5 kullanıcı)
2. ✅ **@MethodSource**: Karmaşık objelerle testler (5 kullanıcı)
**Toplam**: 10 parametreli test case + Allure annotations!
---
## 🎭 Karate DSL vs REST Assured
### Karate DSL (Scenario Outline)
\`\`\`gherkin
Scenario Outline: Create user with different data
  Given url baseUrl
  And request { name: '<name>', username: '<username>', email: '<email>' }
  When method post
  Then status 201
Examples:
  | name     | name     | name     | name     | name     | name     | nalmaz  | ahmetyilmaz   | ahmet@example.com    |
  | Ayşe Demir    | aysedemir     | ayse@example.com     |
\`\`\`
### REST Assured (@CsvSource)
\`\`\`java
@ParameterizedTest(name = "Kullanıcı Oluştur: {0} ({1})")
@DisplayName("Farklı verilerle kullanıcı @DisplayName("Farklı verilerle kullanıcı @DisplayName("Farkl@Severity(SeverityLevel.CRITICAL)
@CsvSource({
        "Ahmet Yılmaz, ahmetyilmaz, ahmet@example.com",
        "Ayşe Demir, aysedemir, ayse@example.com",        "Ayşe Demir, aysedemir, ayse@example.com",        "Ay should_create_users_with_different_data(String name, String username, Str        "Ayşe Demir, aysedemir, ayse@example.com",                 {
                "name": "%s",
                "username": "%s",
                "email": "%s"
            }
            """, name, username, email);
    given()
            .spec(requestSpec)
            .body(requestBody)
            .when()
            .post("/users")
            .then()
            .statusCode(201)
            .body("name", equalTo(name));
}
\`\`\`
---
## 📊 Özellikler
### 1. @CsvSource - Basit Veriler
- ✅ String, int, boolean gibi basit tipler
- ✅ CSV formatında veri
- ✅ Kolay okunabilir
- ✅ Hızlı yazım
### 2. @MethodSource - Karmaşık Veriler
- ✅ Complex objeler
- ✅ Stream<Arguments> döndürür
- ✅ Daha fazla esneklik
- ✅ Kod tekrarını önler
### 3. Allure Entegrasyonu
- ✅ Her parametreli test Allure'da ayrı görünür
- ✅ @DisplayName ile Türkçe açıklama
- ✅ @Story ile kategorizasyon
- ✅ @Severity ile önceliklendirme
---
## 🚀 Kullanım
\`\`\`bash
# Tüm testleri çalıştır
mvn clean test
# Sadece UserApiTest
mvn test -Dtest=UserApiTest
# Allure raporu aç
mvn allure:serve
\`\`\`
---
## 🎉 Sonuç
✅ **Karate DSL Scenario Outline** = **JUnit 5 @ParameterizedTest**  
✅ **Allure Annotations** ile p✅ **Allure Annotatio✅ **Bas✅ **Allure Annotations** ✅ **65+ test** - Hepsi bakımı kolay!
