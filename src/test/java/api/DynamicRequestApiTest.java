package api;

import api.utils.JsonFileReader;
import api.utils.JsonModifier;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Random;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * 📁 DynamicRequestApiTest - JSON dosyalarından dinamik request okuma
 *
 * Bu sınıf, request body'leri resources/requests/ klasöründen okur.
 * Hard-coded string yerine, JSON dosyalarını kullanır.
 *
 * AVANTAJLAR:
 * ✅ Request body'ler ayrı dosyalarda - kod daha temiz
 * ✅ JSON dosyalarını değiştirmek kolay
 * ✅ Aynı JSON'u birden fazla testte kullanabilirsiniz
 * ✅ Test datası ile test kodunu ayırdık (Data-Driven Testing)
 * ✅ Non-technical kişiler JSON'ları güncelleyebilir
 * ✅ Background yapısı - Karate DSL benzeri değişken paylaşımı
 *
 * KULLANIM:
 * 1. src/test/resources/requests/ klasörüne JSON dosyası ekle
 * 2. JsonFileReader.read("requests/dosya_adi.json") ile oku
 * 3. Rest Assured'da .body() ile kullan
 *
 * KARATE DSL BACKGROUND KARŞILAŞTIRMASI:
 * Karate:
 *   Background:
 *     * def createUserBody = read('PostcreateUserBody.json')
 *     * def generateRandomNumber = readJavaClass.randomNumber(3)
 *
 * Java (REST Assured):
 *   @BeforeEach
 *   void background() {
 *     createUserBody = new JsonModifier("requests/PostcreateUserBody.json");
 *     generateRandomNumber = new Random().nextInt(1000);
 *   }
 */
@Epic("API Test Otomasyonu - Data Driven")
@Feature("Dinamik Request Yönetimi")
public class DynamicRequestApiTest extends BaseApiTest {

    // Karate: * def createUserBody = read('PostcreateUserBody.json')
    protected JsonModifier createUserBody;

    // Karate: * def userBody = read('CreateUserBody.json')
    protected JsonModifier userBody;

    // Karate: * def postBody = read('CreatePostBody.json')
    protected JsonModifier postBody;

    // Karate: * def generateRandomNumber = readJavaClass.randomNumber(3)
    protected int generateRandomNumber;


    @BeforeEach
    void background() {
        System.out.println("\n🎬 Background çalışıyor - Request body'ler hazırlanıyor...");

        // Karate: * def createUserBody = read('PostCreateUserBody.json')
        createUserBody = new JsonModifier("requests/create_post.json");

        // Karate: * def userBody = read('CreateUserBody.json')
        userBody = new JsonModifier("requests/create_user.json");

        // Karate: * def postBody = read('CreatePostBody.json')
        postBody = new JsonModifier("requests/create_post.json");

        // Karate: * def generateRandomNumber = readJavaClass.randomNumber(3)
        generateRandomNumber = new Random().nextInt(1000);

        System.out.println("✅ Background hazır - Değişkenler kullanıma hazır!");
        System.out.println("   generateRandomNumber = " + generateRandomNumber);
        System.out.println();
    }

    // ========================================
    // 📁 Basit JSON Okuma Örnekleri
    // ========================================

    @Test
    @Story("User Oluşturma - JSON Dosyasından")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("JSON dosyasından kullanıcı oluştur")
    @Description("Request body'yi JSON dosyasından okuyup yeni kullanıcı oluşturur")
    void should_create_user_from_json_file() {
        System.out.println("\n📁 JSON dosyasından kullanıcı oluşturuluyor...\n");

        // Background'dan gelen userBody'yi String'e çevir
        String requestBody = userBody
                .set("name", "Ahmet Yılmaz")
                .set("username", "ahmetyilmaz")
                .set("email", "ahmet@example.com")
                .toJsonString();

        // Pretty JSON'u console'a yazdır
        System.out.println("📄 Request Body (Pretty):");
        userBody.print();

        // API isteği gönder
        Response response = given()
                .spec(requestSpec)
                .body(requestBody)  // ✅ String gönder, JsonModifier objesi değil!
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .body("name", equalTo("Ahmet Yılmaz"))
                .body("username", equalTo("ahmetyilmaz"))
                .body("email", equalTo("ahmet@example.com"))
                .body("id", notNullValue())
                .extract()
                .response();

        int userId = response.path("id");
        System.out.println("\n✅ Kullanıcı başarıyla oluşturuldu! ID: " + userId);
        System.out.println("💡 Request body JSON dosyasından okundu: requests/create_user.json\n");
    }

    @Test
    @Story("User Güncelleme - JSON Dosyasından")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("JSON dosyasından kullanıcı güncelle (PUT)")
    void should_update_user_from_json_file() {

        String requestBody = JsonFileReader.read("requests/update_user.json");

        given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .put("/users/1")
                .then()
                .statusCode(200)
                .body("name", equalTo("Ayşe Demir"))
                .body("email", equalTo("ayse@example.com"));

        System.out.println("✅ Kullanıcı güncellendi!");
        System.out.println("💡 Request: requests/update_user.json\n");
    }

    @Test
    @Story("User Kısmi Güncelleme - JSON Dosyasından")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("JSON dosyasından kullanıcı kısmi güncelle (PATCH)")
    void should_patch_user_from_json_file() {
        System.out.println("\n📁 JSON dosyasından kısmi güncelleme yapılıyor...\n");

        String requestBody = JsonFileReader.read("requests/patch_user.json");

        given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .patch("/users/1")
                .then()
                .statusCode(200)
                .body("email", equalTo("yeni@example.com"));

        System.out.println("✅ Kullanıcı email'i güncellendi!");
        System.out.println("💡 Request: requests/patch_user.json\n");
    }

    @Test
    @Story("Post Oluşturma - JSON Dosyasından")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("JSON dosyasından post oluştur")
    void should_create_post_from_json_file() {

        String requestBody = createUserBody
                .print()  // ✅ Pretty JSON yazdır
                .toJsonString();

        Response response = given()
                .log().all()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .post("/posts")
                .then()
                .statusCode(201)
                .log().all()
                .body("title", equalTo("Test Başlığı"))
                .body("body", equalTo("Test içeriği burada"))
                .body("userId", equalTo(1))
                .extract()
                .response();

        int postId = response.path("id");
        System.out.println("✅ Post oluşturuldu! ID: " + postId);
        System.out.println("💡 Request: requests/create_post.json\n");
    }

    // ========================================
    // 🔄 Placeholder ile Dinamik JSON
    // ========================================

    @Test
    @Story("Placeholder ile Dinamik Request")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Placeholder kullanarak dinamik JSON oluştur")
    @Description("JSON dosyasındaki placeholder'ları runtime'da değiştirir")
    void should_create_user_with_placeholders() {
        String jsonTemplate = """
                {
                    "name": "{{name}}",
                    "username": "{{username}}",
                    "email": "{{email}}"
                }
                """;

        // Placeholder'ları değiştir
        String requestBody = jsonTemplate
                .replace("{{name}}", "Dinamik Kullanıcı")
                .replace("{{username}}", "dinamikuser")
                .replace("{{email}}", "dinamik@example.com");

        System.out.println("📄 Oluşturulan Request:");
        System.out.println(requestBody);

        given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .body("name", equalTo("Dinamik Kullanıcı"))
                .body("email", equalTo("dinamik@example.com"));

        System.out.println("\n✅ Dinamik request başarılı!");
        System.out.println("💡 Placeholder'lar runtime'da değiştirildi!\n");
    }

    @Test
    @DisplayName("userBody JSON'ı üzerinden placeholder replace ile dinamik değer oluştur")
    @Story("Placeholder ile Dinamik Request")
    @Severity(SeverityLevel.NORMAL)
    void should_create_user_with_placeholders02() {
        String requestBody = new JsonModifier("requests/create_user.json")
                .set("name", "Ahmet Yılmaz-" + generateRandomNumber)
                .set("email", "ahmet" + generateRandomNumber + "@test.com")
                .set("username", "ahmetyilmaz" + generateRandomNumber)
                .print()  // Console'a yazdır
                .toJsonString();

        Response response = given()
                .spec(requestSpec)
                .body(requestBody)
                .log().body()  // Sadece body'yi logla
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .log().body()  // Response body'yi logla
                .body("name", equalTo("Ahmet Yılmaz-" + generateRandomNumber))
                .body("email", equalTo("ahmet" + generateRandomNumber + "@test.com"))
                .body("username", equalTo("ahmetyilmaz" + generateRandomNumber))
                .extract()
                .response();
    }


    @Test
    @DisplayName("userBody ile placeholder pattern kullanarak dinamik değer oluştur")
    @Story("Placeholder ile Dinamik Request")
    @Severity(SeverityLevel.NORMAL)
    void should_create_user_with_placeholder_pattern() {
        // Yöntem 2: Önce placeholder'lı JSON oluştur, sonra replace yap
        String jsonTemplate = """
                {
                    "name": "{{name}}",
                    "username": "{{username}}",
                    "email": "{{email}}"
                }
                """;

        // Placeholder'ları değiştir
        String requestBody = jsonTemplate
                .replace("{{name}}", "Dinamik Kullanıcı-" + generateRandomNumber)
                .replace("{{username}}", "dinamikuser" + generateRandomNumber)
                .replace("{{email}}", "dinamik" + generateRandomNumber + "@example.com");

        System.out.println("📄 Placeholder ile Oluşturulan Request:");
        System.out.println(requestBody);

        given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .body("name", containsString("Dinamik Kullanıcı"))
                .body("email", containsString("dinamik"));
    }


    @Test
    @Story("Placeholder ile Dinamik Request")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Placeholder kullanarak dinamik JSON oluştur")
    @Description("JSON dosyasındaki placeholder'ları runtime'da değiştirir")
    void should_create_user_with_placeholders01() {
        System.out.println("\n🔄 Placeholder'lı JSON dosyası kullanılıyor...\n");

        // ÇÖZÜM 1: user_template.json kullan (placeholder'lı dosya)
        String requestBody = JsonFileReader.read("requests/user_template.json")
                .replace("{{name}}", "Dinamik Kullanıcı")
                .replace("{{username}}", "testAutomation")
                .replace("{{email}}", "dinamik@example.com");

        System.out.println("📄 Oluşturulan Request:");
        System.out.println(requestBody);

        given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .body("name", equalTo("Dinamik Kullanıcı"))
                .body("email", equalTo("dinamik@example.com"))
                .body("username", equalTo("testAutomation"));

        System.out.println("\n✅ Dinamik request başarılı!");
        System.out.println("💡 Placeholder'lar runtime'da değiştirildi!\n");
    }

    @Test
    @Story("Çoklu Kullanıcı Oluşturma - JSON Dosyasından")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("JSON dosyasından çoklu kullanıcı oluştur")
    @Description("Tek JSON dosyasından birden fazla kullanıcı oluşturur")
    void should_create_multiple_users_from_json_file() {
        // Array içeren JSON'u oku
        String jsonContent = JsonFileReader.read("requests/multiple_users.json");

        // Jackson ile parse et (array of users)
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            java.util.List<Map<String, String>> users = mapper.readValue(jsonContent,
                    new com.fasterxml.jackson.core.type.TypeReference<>() {});

            System.out.println("📄 " + users.size() + " kullanıcı bulundu JSON dosyasında\n");

            // Her kullanıcı için istek gönder
            int count = 1;
            for (Map<String, String> user : users) {
                System.out.println("👤 Kullanıcı " + count + " oluşturuluyor: " + user.get("name"));

                given()
                        .spec(requestSpec)
                        .body(user)
                        .when()
                        .post("/users")
                        .then()
                        .statusCode(201)
                        .body("name", equalTo(user.get("name")))
                        .body("email", equalTo(user.get("email")));

                System.out.println("   ✅ " + user.get("name") + " oluşturuldu!");
                count++;
            }

            System.out.println("\n✅ Toplam " + users.size() + " kullanıcı başarıyla oluşturuldu!");
            System.out.println("💡 Request: requests/multiple_users.json\n");

        } catch (Exception e) {
            throw new RuntimeException("❌ JSON parse hatası: " + e.getMessage());
        }
    }

    // ========================================
    // 🧪 JSON Dosyası Kontrolü
    // ========================================

    @Test
    @Story("JSON Dosya Validasyonu")
    @Severity(SeverityLevel.MINOR)
    @DisplayName("JSON dosyasının varlığını kontrol et")
    void should_verify_json_files_exist() {
        System.out.println("\n🧪 JSON dosyaları kontrol ediliyor...\n");

        String[] requiredFiles = {
            "requests/create_user.json",
            "requests/update_user.json",
            "requests/patch_user.json",
            "requests/create_post.json",
            "requests/multiple_users.json"
        };

        for (String file : requiredFiles) {
            boolean exists = JsonFileReader.exists(file);
            if (exists) {
                System.out.println("✅ " + file + " - MEVCUT");
            } else {
                System.out.println("❌ " + file + " - BULUNAMADI");
            }
            assert exists : "JSON dosyası bulunamadı: " + file;
        }

        System.out.println("\n✅ Tüm JSON dosyaları mevcut!\n");
    }

    @Test
    @Story("JSON Pretty Print")
    @Severity(SeverityLevel.TRIVIAL)
    @DisplayName("JSON dosyalarını formatlı şekilde yazdır")
    void should_pretty_print_json_files() {
        System.out.println("\n📄 JSON dosyaları yazdırılıyor...\n");

        JsonFileReader.prettyPrint("requests/create_user.json");
        JsonFileReader.prettyPrint("requests/update_user.json");
        JsonFileReader.prettyPrint("requests/create_post.json");

        System.out.println("\n✅ JSON dosyaları başarıyla yazdırıldı!\n");
    }

    // ========================================
    // 🎯 Gerçek Proje Senaryoları
    // ========================================

    @Test
    @Story("E2E Senaryo - JSON Dosyaları ile")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("End-to-End: Kullanıcı oluştur, güncelle, post ekle")
    @Description("Tüm işlemleri JSON dosyalarından okuyarak yapar")
    void should_execute_e2e_scenario_with_json_files() {
        // 1. Kullanıcı oluştur
        System.out.println("1️⃣ Kullanıcı oluşturuluyor...");
        String createUserBody = JsonFileReader.read("requests/create_user.json");
        Response createResponse = given()
                .spec(requestSpec)
                .body(createUserBody)
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .extract()
                .response();

        int userId = createResponse.path("id");
        System.out.println("   ✅ Kullanıcı oluşturuldu! ID: " + userId);

        // 2. Kullanıcıyı güncelle
        System.out.println("\n2️⃣ Kullanıcı güncelleniyor...");
        String updateUserBody = JsonFileReader.read("requests/update_user.json");
        given()
                .spec(requestSpec)
                .body(updateUserBody)
                .when()
                .put("/users/" + userId)
                .then()
                .statusCode(200);
        System.out.println("   ✅ Kullanıcı güncellendi!");

        // 3. Post oluştur
        System.out.println("\n3️⃣ Post oluşturuluyor...");
        String createPostBody = JsonFileReader.read("requests/create_post.json");
        Response postResponse = given()
                .spec(requestSpec)
                .body(createPostBody)
                .when()
                .post("/posts")
                .then()
                .statusCode(201)
                .extract()
                .response();

        int postId = postResponse.path("id");
        System.out.println("   ✅ Post oluşturuldu! ID: " + postId);

        System.out.println("\n🎉 E2E Senaryo tamamlandı!");
        System.out.println("💡 Tüm request'ler JSON dosyalarından okundu!\n");
    }

    @Test
    @Story("Data-Driven Testing")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Aynı JSON'u farklı testlerde kullan")
    @Description("Bir JSON dosyasının birden fazla testte kullanılabildiğini gösterir")
    void should_reuse_same_json_in_multiple_tests() {
        // Aynı JSON dosyasını 3 kez kullan
        String requestBody = JsonFileReader.read("requests/create_user.json");

        System.out.println("1️⃣ İlk istek...");
        given().spec(requestSpec).body(requestBody).when().post("/users")
                .then().statusCode(201);

        System.out.println("2️⃣ İkinci istek...");
        given().spec(requestSpec).body(requestBody).when().post("/users")
                .then().statusCode(201);

        System.out.println("3️⃣ Üçüncü istek...");
        given().spec(requestSpec).body(requestBody).when().post("/users")
                .then().statusCode(201);

        System.out.println("\n✅ Aynı JSON 3 kez kullanıldı!");
        System.out.println("💡 JSON dosyasını değiştirirseniz, tüm testler otomatik güncellenir!\n");
    }

    // ========================================
    // 🎭 KARATE DSL Benzeri - set/remove İşlemleri
    // ========================================

    @Test
    @Story("Karate DSL Benzeri - set/remove")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Karate DSL gibi JSON'u değiştir (set/remove)")
    @Description("JSON dosyasını okur, field'ları set/remove eder, API'ye gönderir")
    void should_modify_json_like_karate_dsl() {
        int randomNumber = new Random().nextInt(1000);
        System.out.println("🎲 Random Number: " + randomNumber);

        // JSON'u oku ve değiştir (Karate DSL benzeri!)
        String requestBody = new JsonModifier("requests/create_user.json")
                .set("name", "Test Automation-" + randomNumber)  // Karate: * set body.name = 'Test-' + number
                .set("username", "testuser" + randomNumber)       // Karate: * set body.username = 'user' + number
                .set("email", "test" + randomNumber + "@example.com")  // Dynamic email
                .print()  // JSON'u yazdır
                .toJsonString();

        // API'ye gönder
        Response response = given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .body("name", equalTo("Test Automation-" + randomNumber))
                .body("username", equalTo("testuser" + randomNumber))
                .extract()
                .response();

        System.out.println("\n✅ Kullanıcı oluşturuldu! ID: " + response.path("id"));
        System.out.println("💡 Karate DSL'deki gibi set işlemleri yapıldı!\n");
    }

    @Test
    @Story("Karate DSL Benzeri - remove Fields")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("JSON'dan field'ları sil (remove)")
    @Description("Gereksiz field'ları JSON'dan siler")
    void should_remove_fields_like_karate_dsl() {
        String requestBody = new JsonModifier("requests/update_user.json")
                .remove("id")          // Karate: * remove body.id
                .remove("username")    // Karate: * remove body.username
                .print()
                .toJsonString();

        // API'ye gönder
        given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .body("name", equalTo("Ayşe Demir"))
                .body("email", equalTo("ayse@example.com"));

        System.out.println("\n✅ Field'lar silindi ve kullanıcı oluşturuldu!");
        System.out.println("💡 Karate DSL'deki 'remove' işlemi yapıldı!\n");
    }

    @Test
    @Story("Karate DSL Benzeri - set + remove Kombinasyonu")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("Karate DSL gibi set + remove kombinasyonu")
    @Description("Bazı field'ları set et, bazılarını sil - Karate DSL gibi!")
    void should_set_and_remove_like_karate_dsl() {
        int randomNumber = new Random().nextInt(1000);

        String requestBody = new JsonModifier("requests/update_user.json")
                // SET işlemleri (Karate: * set body.fieldName = value)
                .set("name", "Karate DSL User-" + randomNumber)
                .set("username", "karateuser" + randomNumber)
                .set("email", "karate" + randomNumber + "@test.com")

                // REMOVE işlemleri (Karate: * remove body.fieldName)
                .remove("id")  // ID gönderme

                .print()  // Sonucu yazdır
                .toJsonString();

        // API'ye gönder
        Response response = given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .body("name", equalTo("Karate DSL User-" + randomNumber))
                .body("username", equalTo("karateuser" + randomNumber))
                .extract()
                .response();

        System.out.println("\n✅ Kullanıcı oluşturuldu! ID: " + response.path("id"));
        System.out.println("💡 Karate DSL benzeri set + remove işlemleri tamamlandı!\n");
    }

    @Test
    @Story("Karate DSL Benzeri - Method Chaining")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Fluent API ile method chaining (Karate benzeri)")
    @Description("Birden fazla set/remove işlemini zincirleme yapar")
    void should_use_method_chaining_like_karate() {
        int randomNumber = new Random().nextInt(1000);

        // Method chaining (Fluent API) - Karate DSL gibi zincirleme işlemler
        String requestBody = new JsonModifier("requests/create_user.json")
                .set("name", "Chained User-" + randomNumber)
                .set("username", "chaineduser" + randomNumber)
                .set("email", "chained" + randomNumber + "@test.com")
                .set("phone", "555-1234")           // Yeni field ekle
                .set("city", "Istanbul")            // Yeni field ekle
                .remove("phone")                     // Sonra sil (örnek için)
                .print()
                .toJsonString();

        given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .body("name", containsString("Chained User"))
                .body("city", equalTo("Istanbul"));

        System.out.println("\n✅ Method chaining başarılı!");
        System.out.println("💡 Karate DSL gibi zincirleme işlemler yapıldı!\n");
    }

    @Test
    @Story("Karate DSL Benzeri - Nested Fields")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Nested JSON field'larını değiştir")
    @Description("address.city gibi nested field'ları set/remove eder")
    void should_modify_nested_fields_like_karate() {
        // Nested field'lı JSON oluştur
        String jsonWithNested = """
                {
                    "name": "Test User",
                    "email": "test@example.com",
                    "address": {
                        "city": "Istanbul",
                        "country": "Turkey"
                    }
                }
                """;

        // Nested field'ları değiştir (Karate: * set body.address.city = 'Ankara')
        String requestBody = JsonModifier.fromString(jsonWithNested)
                .set("address.city", "Ankara")        // Nested field değiştir
                .set("address.zipCode", "06000")      // Yeni nested field ekle
                .remove("address.country")             // Nested field sil
                .print()
                .toJsonString();

        System.out.println("\n✅ Nested field işlemleri tamamlandı!");
    }

    @Test
    @Story("Karate DSL Benzeri - Realistic Scenario")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("Gerçekçi Senaryo: Cancellation Policy (Karate DSL gibi)")
    @Description("Sizin Karate örneğiniz gibi - cancel policy oluşturma")
    void should_create_cancel_policy_like_karate_example() {
        System.out.println("\n🎯 Gerçekçi Senaryo - Cancellation Policy (Karate DSL benzeri)...\n");

        int randomNumber = new Random().nextInt(1000);

        String requestBody = new JsonModifier("requests/create_post.json")
                // SET işlemleri
                .set("title", "Cancellation Policy-" + randomNumber)    // cancelPolicyName benzeri
                .set("body", "GENERAL_POLICIES")                        // cancelPolicyType benzeri
                .set("userId", 1)
                .set("policyType", "SAME_DAY")                          // Yeni field
                .set("sameDayValue", "00:00")                           // Yeni field


                .print()
                .toJsonString();

        // API'ye gönder
        given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .post("/posts")
                .then()
                .statusCode(201)
                .body("title", containsString("Cancellation Policy"))
                .body("policyType", equalTo("SAME_DAY"));
    }

    @Test
    @Story("Karate DSL Benzeri - Multiple Set with Map")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Map ile birden fazla field'ı set et")
    @Description("setMultiple() ile toplu field set etme")
    void should_set_multiple_fields_with_map() {
        System.out.println("\n📦 Multiple Set - Map ile...\n");

        int randomNumber = new Random().nextInt(1000);

        // Map ile toplu set işlemi
        Map<String, Object> fields = Map.of(
                "name", "Bulk User-" + randomNumber,
                "username", "bulkuser" + randomNumber,
                "email", "bulk" + randomNumber + "@test.com"
        );

        String requestBody = new JsonModifier("requests/create_user.json")
                .setMultiple(fields)  // Toplu set
                .print()
                .toJsonString();

        given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .body("name", containsString("Bulk User"));

        System.out.println("\n✅ Toplu set işlemi başarılı!");
        System.out.println("💡 Birden fazla field tek seferde set edildi!\n");
    }

    @Test
    @Story("Karate DSL Benzeri - Multiple Remove")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Birden fazla field'ı sil")
    @Description("removeMultiple() ile toplu field silme")
    void should_remove_multiple_fields() {
        System.out.println("\n🗑️  Multiple Remove - Toplu silme...\n");

        String requestBody = new JsonModifier("requests/update_user.json")
                .removeMultiple("id", "username")  // Birden fazla field sil
                .set("name", "Only Name User")
                .print()
                .toJsonString();

        given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .body("name", equalTo("Only Name User"));

        System.out.println("\n✅ Toplu remove işlemi başarılı!");
        System.out.println("💡 Birden fazla field tek seferde silindi!\n");
    }

    // ========================================
    // 🎬 BACKGROUND Kullanım Örnekleri - Karate DSL Benzeri
    // ========================================

    @Test
    @Story("Background - Değişken Kullanımı")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("Background'dan değişken kullan (Karate DSL gibi)")
    @Description("@BeforeEach'te tanımlanan değişkenleri test içinde kullanır")
    void should_use_background_variables_like_karate() {
        System.out.println("\n🎬 Background değişkenleri kullanılıyor (Karate DSL gibi)...\n");

        // KARATE DSL:
        // Background:
        //   * def userBody = read('CreateUserBody.json')
        //   * def generateRandomNumber = readJavaClass.randomNumber(3)
        //
        // Scenario: Create user
        //   * set userBody.name = 'Test-' + generateRandomNumber
        //   * request userBody

        // JAVA (REST ASSURED):
        // userBody ve generateRandomNumber Background'da (@BeforeEach) tanımlandı!
        // Artık doğrudan kullanabiliriz!

        String requestBody = userBody
                .set("name", "Background User-" + generateRandomNumber)
                .set("username", "bguser" + generateRandomNumber)
                .set("email", "bg" + generateRandomNumber + "@test.com")
                .print()
                .toJsonString();

        Response response = given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .body("name", equalTo("Background User-" + generateRandomNumber))
                .extract()
                .response();

        System.out.println("\n✅ Background değişkenleri başarıyla kullanıldı!");
        System.out.println("   User ID: " + response.path("id"));
        System.out.println("   Random Number (Background'dan): " + generateRandomNumber);
        System.out.println("💡 Karate DSL Background gibi çalışıyor!\n");
    }

    @Test
    @Story("Background - Birden Fazla Request Body")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Background'daki birden fazla değişkeni kullan")
    @Description("userBody, postBody, generateRandomNumber - hepsi Background'dan")
    void should_use_multiple_background_variables() {

        // Test 1: userBody kullan
        System.out.println("1️⃣ User oluştur (userBody değişkeni)...");
        String userRequestBody = userBody
                .set("name", "Multi User-" + generateRandomNumber)
                .set("username", "multiuser" + generateRandomNumber)
                .set("email", "multi" + generateRandomNumber + "@test.com")
                .toJsonString();

        Response userResponse = given()
                .spec(requestSpec)
                .body(userRequestBody)
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .extract()
                .response();

        int userId = userResponse.path("id");
        System.out.println("   ✅ User oluşturuldu! ID: " + userId);

        // Test 2: postBody kullan
        System.out.println("\n2️⃣ Post oluştur (postBody değişkeni)...");
        String postRequestBody = postBody
                .set("title", "Multi Post-" + generateRandomNumber)
                .set("body", "Post içeriği")
                .set("userId", userId)
                .toJsonString();

        Response postResponse = given()
                .spec(requestSpec)
                .body(postRequestBody)
                .when()
                .post("/posts")
                .then()
                .statusCode(201)
                .extract()
                .response();

        int postId = postResponse.path("id");
        System.out.println("   ✅ Post oluşturuldu! ID: " + postId);

        System.out.println("\n✅ Birden fazla Background değişkeni başarıyla kullanıldı!");
        System.out.println("   generateRandomNumber: " + generateRandomNumber);
        System.out.println("   userBody: Kullanıldı ✓");
        System.out.println("   postBody: Kullanıldı ✓");
        System.out.println("💡 Background'daki tüm değişkenler test içinde kullanılabilir!\n");
    }

    @Test
    @Story("Background - Farklı Senaryolarda Aynı Değişken")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Aynı Background değişkenini farklı testlerde kullan")
    @Description("Her test, Background değişkenlerini farklı şekilde kullanabilir")
    void should_reuse_background_variables_differently() {

        String requestBody = userBody
                .set("name", "Reuse Test-" + generateRandomNumber)
                .set("username", "reuseuser" + generateRandomNumber)
                .set("email", "reuse" + generateRandomNumber + "@test.com")
                .set("role", "ADMIN")  // Bu testte ADMIN
                .toJsonString();

        given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .body("name", containsString("Reuse Test"));

        System.out.println("✅ Background değişkeni bu testte farklı şekilde kullanıldı!");
        System.out.println("💡 Başka bir test, aynı userBody'yi farklı değerlerle kullanabilir!\n");
    }

}

