package api;

import io.qameta.allure.*;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * REST Assured 101 - Kapsamlı Öğrenme Rehberi
 *
 * Bu test sınıfı REST Assured kullanımını sıfırdan öğretir.
 * Tüm temel kavramları tek bir test içinde gösterir.
 *
 * Kapsadığı Konular:
 * - GET, POST, PUT, PATCH, DELETE metodları
 * - Request/Response logging
 * - Header, Query Parameter, Path Parameter
 * - Request Body gönderme (JSON)
 * - Response validation (status code, headers, body)
 * - JSON path ile veri çekme
 * - Hamcrest matchers kullanımı
 * - Response extraction
 * - RequestSpecification
 * - Response time kontrolü
 */
@Epic("REST Assured Eğitim")
@Feature("REST Assured 101 - Başlangıç Rehberi")
public class RestAssured101Test {

    // Base URL - JSONPlaceholder API
    private static final String BASE_URL = "https://jsonplaceholder.typicode.com";

    @Test
    @DisplayName("REST Assured 101 - Kapsamlı Öğrenme Rehberi")
    @Story("REST Assured Eğitim Senaryosu")
    @Severity(SeverityLevel.BLOCKER)
    @Description("""
            Bu test case REST Assured kullanımını sıfırdan öğretir.
            Tüm temel kavramları tek bir test içinde gösterir:
            - GET, POST, PUT, PATCH, DELETE metodları
            - Request/Response logging
            - Header, Query Parameter, Path Parameter
            - Request Body gönderme (JSON)
            - Response validation (status code, headers, body)
            - JSON path ile veri çekme
            - Hamcrest matchers kullanımı
            - Response extraction
            - Chain testing (bir testin sonucu diğerinde kullanma)
            """)
    void restAssured101_KapsamliOgrenmeSenaryosu() {

        // ===================================================================
        // BÖLÜM 1: TEMEL GET İSTEĞİ
        // ===================================================================
        Allure.step("BÖLÜM 1: Basit GET İsteği - Tek Kullanıcı Getirme", () -> {
            System.out.println("\n========== BÖLÜM 1: BASIT GET İSTEĞİ ==========");

            // REST Assured'ın en temel kullanımı: given-when-then pattern
            // given(): İstek hazırlığı (header, body, auth vs.)
            // when(): HTTP metodu ve endpoint
            // then(): Doğrulama (assertion)

            Response response = given()
                    .baseUri(BASE_URL)  // Base URL'i belirt
                    .log().all()  // Request'in tüm detaylarını logla
                    .when()
                    .get("/users/1")  // GET isteği gönder
                    .then()
                    .log().all()  // Response'un tüm detaylarını logla
                    .statusCode(200)  // Status code kontrolü
                    .extract().response();  // Response nesnesini al

            // Response'dan veri çekme
            int userId = response.jsonPath().getInt("id");
            String userName = response.jsonPath().getString("name");
            String userEmail = response.jsonPath().getString("email");

            System.out.println("📌 Kullanıcı ID: " + userId);
            System.out.println("📌 Kullanıcı Adı: " + userName);
            System.out.println("📌 Email: " + userEmail);

            // JUnit assertions ile doğrulama
            assertEquals(1, userId);
            assertNotNull(userName);
            assertTrue(userEmail.contains("@"));
        });

        // ===================================================================
        // BÖLÜM 2: QUERY PARAMETER KULLANIMI
        // ===================================================================
        Allure.step("BÖLÜM 2: Query Parameter ile GET İsteği", () -> {
            System.out.println("\n========== BÖLÜM 2: QUERY PARAMETER KULLANIMI ==========");

            // Query parameter: URL'e ?key=value şeklinde eklenir
            // Örnek: /users?_limit=3

            given()
                    .baseUri(BASE_URL)  // Base URL'i belirt
                    .log().uri()  // Sadece URI'yi logla
                    .queryParam("_limit", 3)  // Query parameter ekle
                    .when()
                    .get("/users")
                    .then()
                    .log().body()  // Sadece response body'yi logla
                    .statusCode(200)
                    .body("size()", equalTo(3))  // Array boyutunu kontrol et
                    .body("[0].id", notNullValue())  // İlk elemanın id'si null olmamalı
                    .body("[2].email", containsString("@"));  // 3. elemanın email'i @ içermeli

            System.out.println("✅ Query parameter ile 3 kullanıcı başarıyla getirildi");
        });

        // ===================================================================
        // BÖLÜM 3: PATH PARAMETER KULLANIMI
        // ===================================================================
        Allure.step("BÖLÜM 3: Path Parameter ile Dinamik URL", () -> {
            System.out.println("\n========== BÖLÜM 3: PATH PARAMETER KULLANIMI ==========");

            // Path parameter: URL içinde değişken kullanımı
            // /users/{userId} gibi

            int userId = 5;

            String userName = given()
                    .baseUri(BASE_URL)  // Base URL'i belirt
                    .pathParam("userId", userId)  // Path parametresi tanımla
                    .log().uri()
                    .when()
                    .get("/users/{userId}")  // {userId} yerine 5 kullanılacak
                    .then()
                    .log().body()
                    .statusCode(200)
                    .body("id", equalTo(userId))
                    .extract()
                    .jsonPath().getString("name");

            System.out.println("✅ Kullanıcı " + userId + " için isim: " + userName);
        });

        // ===================================================================
        // BÖLÜM 4: HEADER KULLANIMI
        // ===================================================================
        Allure.step("BÖLÜM 4: Header Ekleme ve Doğrulama", () -> {
            System.out.println("\n========== BÖLÜM 4: HEADER KULLANIMI ==========");

            // Header'lar request ve response'da metadata taşır
            // Content-Type, Authorization, Accept vs.

            given()
                    .baseUri(BASE_URL)  // Base URL'i belirt
                    .header("Accept", "application/json")  // Tek header ekle
                    .header("User-Agent", "RestAssured-Tutorial")
                    .log().headers()  // Sadece header'ları logla
                    .when()
                    .get("/users/1")
                    .then()
                    .log().headers()
                    .statusCode(200)
                    .header("Content-Type", containsString("application/json"))  // Response header kontrolü
                    .header("Server", notNullValue());

            System.out.println("✅ Header'lar başarıyla eklendi ve doğrulandı");
        });

        // ===================================================================
        // BÖLÜM 5: POST İSTEĞİ - YENİ KAYIT OLUŞTURMA
        // ===================================================================
        int createdUserId = Allure.step("BÖLÜM 5: POST İsteği ile Yeni Kullanıcı Oluşturma", () -> {
            System.out.println("\n========== BÖLÜM 5: POST İSTEĞİ ==========");

            // POST: Sunucuya yeni veri göndermek için kullanılır
            // JSON formatında body göndereceğiz

            String requestBody = """
                    {
                        "name": "Test Kullanıcısı",
                        "username": "testuser",
                        "email": "test@example.com",
                        "phone": "1-234-567-8900",
                        "website": "testuser.com"
                    }
                    """;

            Response response = given()
                    .baseUri(BASE_URL)  // Base URL'i belirt
                    .header("Content-Type", "application/json")  // JSON gönderiyoruz
                    .body(requestBody)  // Request body ekle
                    .log().all()
                    .when()
                    .post("/users")  // POST isteği
                    .then()
                    .log().all()
                    .statusCode(201)  // Created (201)
                    .body("name", equalTo("Test Kullanıcısı"))
                    .body("email", equalTo("test@example.com"))
                    .body("id", notNullValue())
                    .extract().response();

            int newUserId = response.jsonPath().getInt("id");
            System.out.println("✅ Yeni kullanıcı oluşturuldu! ID: " + newUserId);

            return newUserId;
        });

        // ===================================================================
        // BÖLÜM 6: PUT İSTEĞİ - TAM GÜNCELLEME
        // ===================================================================
        Allure.step("BÖLÜM 6: PUT İsteği ile Tam Güncelleme", () -> {
            System.out.println("\n========== BÖLÜM 6: PUT İSTEĞİ ==========");

            // PUT: Kaydın tamamını günceller (tüm alanlar gönderilmeli)
            // Var olan bir kullanıcıyı güncelleyelim

            String updateBody = """
                    {
                        "id": 1,
                        "name": "Güncellenmiş Kullanıcı",
                        "username": "updateduser",
                        "email": "updated@example.com"
                    }
                    """;

            given()
                    .baseUri(BASE_URL)  // Base URL'i belirt
                    .header("Content-Type", "application/json")
                    .body(updateBody)
                    .log().all()
                    .when()
                    .put("/users/1")  // PUT ile güncelleme (mevcut kullanıcı)
                    .then()
                    .log().all()
                    .statusCode(200)
                    .body("id", equalTo(1));

            System.out.println("✅ Kullanıcı 1 tam güncelleme yapıldı (PUT)");
        });

        // ===================================================================
        // BÖLÜM 7: PATCH İSTEĞİ - KISMİ GÜNCELLEME
        // ===================================================================
        Allure.step("BÖLÜM 7: PATCH İsteği ile Kısmi Güncelleme", () -> {
            System.out.println("\n========== BÖLÜM 7: PATCH İSTEĞİ ==========");

            // PATCH: Sadece belirtilen alanları günceller

            String patchBody = """
                    {
                        "email": "patched@example.com"
                    }
                    """;

            given()
                    .baseUri(BASE_URL)  // Base URL'i belirt
                    .header("Content-Type", "application/json")
                    .body(patchBody)
                    .log().all()
                    .when()
                    .patch("/users/1")  // PATCH ile kısmi güncelleme
                    .then()
                    .log().all()
                    .statusCode(200)
                    .body("email", equalTo("patched@example.com"));

            System.out.println("✅ Kullanıcı 1 kısmi güncelleme yapıldı (PATCH)");
        });

        // ===================================================================
        // BÖLÜM 8: HAMCREST MATCHERS - GELİŞMİŞ DOĞRULAMA
        // ===================================================================
        Allure.step("BÖLÜM 8: Hamcrest Matchers ile Gelişmiş Doğrulama", () -> {
            System.out.println("\n========== BÖLÜM 8: HAMCREST MATCHERS ==========");

            // Hamcrest: Güçlü doğrulama kütüphanesi

            given()
                    .baseUri(BASE_URL)  // Base URL'i belirt
                    .when()
                    .get("/users")
                    .then()
                    .statusCode(200)
                    // Çeşitli matcher örnekleri:
                    .body("size()", greaterThan(5))  // Array boyutu 5'ten büyük
                    .body("size()", lessThan(20))    // Array boyutu 20'den küçük
                    .body("[0].id", instanceOf(Integer.class))  // Tip kontrolü
                    .body("[0].name", not(emptyString()))  // Boş string değil
                    .body("[0].email", matchesRegex(".*@.*\\..*"))  // Regex ile kontrol
                    .body("id", everyItem(notNullValue()))  // Her eleman null değil
                    .body("username", hasItem("Bret"))  // Array'de "Bret" var
                    .body("[0].address", notNullValue())  // address objesi var
                    .body("[0].address.geo", notNullValue())  // İç içe nesne kontrolü
                    .body("[0].address.geo.lat", notNullValue());  // Geo koordinatları var

            System.out.println("✅ Hamcrest matchers ile gelişmiş doğrulamalar başarılı");
        });

        // ===================================================================
        // BÖLÜM 9: JSON PATH İLE VERİ ÇEKME
        // ===================================================================
        Allure.step("BÖLÜM 9: JsonPath ile Veri Extraction", () -> {
            System.out.println("\n========== BÖLÜM 9: JSON PATH KULLANIMI ==========");

            Response response = given()
                    .baseUri(BASE_URL)  // Base URL'i belirt
                    .when()
                    .get("/users")
                    .then()
                    .statusCode(200)
                    .extract().response();

            // JsonPath ile veri çekme
            int firstUserId = response.jsonPath().getInt("[0].id");
            String firstUserName = response.jsonPath().getString("[0].name");
            String firstUserCity = response.jsonPath().getString("[0].address.city");

            // Liste olarak çekme
            var allNames = response.jsonPath().getList("name", String.class);
            var allIds = response.jsonPath().getList("id", Integer.class);

            System.out.println("📌 İlk kullanıcı ID: " + firstUserId);
            System.out.println("📌 İlk kullanıcı adı: " + firstUserName);
            System.out.println("📌 İlk kullanıcı şehir: " + firstUserCity);
            System.out.println("📌 Toplam kullanıcı sayısı: " + allNames.size());
            System.out.println("📌 Tüm isimler: " + allNames);
            System.out.println("📌 Tüm ID'ler: " + allIds);

            // Doğrulama
            assertNotNull(firstUserName);
            assertFalse(allNames.isEmpty());
        });

        // ===================================================================
        // BÖLÜM 10: DELETE İSTEĞİ - KAYIT SİLME
        // ===================================================================
        Allure.step("BÖLÜM 10: DELETE İsteği ile Kayıt Silme", () -> {
            System.out.println("\n========== BÖLÜM 10: DELETE İSTEĞİ ==========");

            // DELETE: Kaydı siler

            given()
                    .baseUri(BASE_URL)  // Base URL'i belirt
                    .log().all()
                    .when()
                    .delete("/users/1")  // DELETE isteği
                    .then()
                    .log().all()
                    .statusCode(200);  // JSONPlaceholder 200 döner

            System.out.println("✅ Kullanıcı 1 silindi (DELETE)");
        });

        // ===================================================================
        // BÖLÜM 11: REQUEST SPECİFİCATİON - TEKRAR KULLANILABİLİR İSTEK
        // ===================================================================
        Allure.step("BÖLÜM 11: RequestSpecification ile Reusable Request", () -> {
            System.out.println("\n========== BÖLÜM 11: REQUEST SPECIFICATION ==========");

            // Ortak özellikleri bir kez tanımla, tekrar kullan
            RequestSpecification commonSpec = given()
                    .baseUri(BASE_URL)  // Base URL'i belirt
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .log().all();

            // Bu spec'i tekrar tekrar kullanabiliriz
            commonSpec.when().get("/users/1").then().statusCode(200);
            commonSpec.when().get("/users/2").then().statusCode(200);

            System.out.println("✅ RequestSpecification ile tekrar kullanılabilir istekler oluşturuldu");
        });

        // ===================================================================
        // BÖLÜM 12: RESPONSE TIME KONTROLÜ
        // ===================================================================
        Allure.step("BÖLÜM 12: Response Time Kontrolü", () -> {
            System.out.println("\n========== BÖLÜM 12: RESPONSE TIME ==========");

            long responseTime = given()
                    .baseUri(BASE_URL)  // Base URL'i belirt
                    .when()
                    .get("/users")
                    .then()
                    .statusCode(200)
                    .time(lessThan(5000L))  // 5 saniyeden hızlı olmalı
                    .extract()
                    .time();  // Response time'ı al

            System.out.println("⏱️ Response süresi: " + responseTime + " ms");

            assertTrue(responseTime < 5000, "Response süresi çok uzun!");
        });

        // ===================================================================
        // ÖZET
        // ===================================================================
        Allure.step("REST Assured 101 - Tamamlandı! 🎉", () -> {
            System.out.println("\n========== 🎉 REST ASSURED 101 TAMAMLANDI! 🎉 ==========");
            System.out.println("✅ BÖLÜM 1: Basit GET İsteği");
            System.out.println("✅ BÖLÜM 2: Query Parameter");
            System.out.println("✅ BÖLÜM 3: Path Parameter");
            System.out.println("✅ BÖLÜM 4: Header Kullanımı");
            System.out.println("✅ BÖLÜM 5: POST İsteği (Create)");
            System.out.println("✅ BÖLÜM 6: PUT İsteği (Full Update)");
            System.out.println("✅ BÖLÜM 7: PATCH İsteği (Partial Update)");
            System.out.println("✅ BÖLÜM 8: Hamcrest Matchers");
            System.out.println("✅ BÖLÜM 9: JsonPath ile Veri Çekme");
            System.out.println("✅ BÖLÜM 10: DELETE İsteği");
            System.out.println("✅ BÖLÜM 11: RequestSpecification");
            System.out.println("✅ BÖLÜM 12: Response Time Kontrolü");
            System.out.println("\n🚀 Artık REST Assured kullanmaya hazırsınız!");
            System.out.println("===============================================\n");
        });
    }
}

