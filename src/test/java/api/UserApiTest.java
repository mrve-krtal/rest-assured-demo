package api;

import io.qameta.allure.*;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;
import static api.TestDataStore.*;
import static org.junit.jupiter.api.Assertions.*;

@Epic("JSONPlaceholder API Test Otomasyonu")
@Feature("Kullanıcı Yönetimi ve CRUD İşlemleri")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserApiTest extends BaseApiTest {

    @BeforeAll
    static void userApiTestSetup() {
        clear();
    }

    @Test
    @DisplayName("Tek bir kullanıcının bilgilerini getir ve doğrula")
    @Story("Kullanıcı Bilgisi Sorgulama")
    @Severity(SeverityLevel.CRITICAL)
    void should_get_single_user() {
        Response response = given()
                .log().all()
                .when()
                .get("/users/1")
                .then()
                .log().all()
                .statusCode(200)
                .body("id", equalTo(1))
                .body("name", equalTo("Leanne Graham"))
                .body("username", equalTo("Bret"))
                .body("email", equalTo("Sincere@april.biz"))
                .extract()
                .response();

        int userId = response.path("id");
        String email = response.path("email");
        String name = response.path("name");
        String username = response.path("username");

        setValue("userId01", userId);

        System.out.println("\n=== ÇIKARILAN VERİLER ===");
        System.out.println("User ID: " + userId);
        System.out.println("Email: " + email);
        System.out.println("Name: " + name);
        System.out.println("Username: " + username);
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("Response Time: " + response.getTime() + "ms");
        System.out.println("==========================\n");
    }

    @Test
    @DisplayName("Response detaylarını logla ve doğrula")
    @Story("Response Loglama")
    @Severity(SeverityLevel.NORMAL)
    void should_log_response_details() {
        should_get_single_user();

        Integer userId = getIntValue("userId01");

        System.out.println("🔍 Kullanılacak User ID: " + userId);

        given()
                .log().all()
                .pathParam("userId", userId)
                .when()
                .get("/users/{userId}")
                .then()
                .log().all()
                .statusCode(200)
                .body("id", equalTo(userId));

        System.out.println("✅ User ID " + userId + " başarıyla kullanıldı!\n");
    }

    @Test
    @DisplayName("Query parametreleri ile post listesi getir")
    @Story("Query Parametreleri ile Filtreleme")
    @Severity(SeverityLevel.NORMAL)
    void should_get_users_with_query_params() {
        should_get_single_user();

        Integer userId01 = getIntValue("userId01");

        given()
                .queryParam("userId", userId01)
                .when()
                .get("/posts")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("[0].userId", equalTo(userId01));
    }

    @Test
    @DisplayName("Yeni kullanıcı oluştur (POST)")
    @Story("Kullanıcı Oluşturma")
    @Severity(SeverityLevel.CRITICAL)
    void should_create_new_user() {
        String requestBody = """
                {
                    "name": "Ahmet Yılmaz",
                    "username": "ahmetyilmaz",
                    "email": "ahmet@example.com"
                }
                """;

        given()
                .log().all()
                .header("Content-Type", "application/json")
                .body(requestBody)
                .when()
                .post("/users")
                .then()
                .log().all()
                .statusCode(201)
                .body("name", equalTo("Ahmet Yılmaz"))
                .body("id", notNullValue());
    }

    @Test
    @DisplayName("Kullanıcı bilgilerini güncelle (PUT)")
    @Story("Kullanıcı Güncelleme")
    @Severity(SeverityLevel.CRITICAL)
    void should_update_user_with_put() {
        String updateBody = """
                {
                    "id": 1,
                    "name": "Ayşe Demir",
                    "username": "aysedemir",
                    "email": "ayse@example.com"
                }
                """;

        given()
                .log().all()
                .contentType("application/json")
                .body(updateBody)
                .when()
                .put("/users/1")
                .then()
                .log().all()
                .statusCode(200)
                .body("name", equalTo("Ayşe Demir"))
                .body("email", equalTo("ayse@example.com"));
    }

    @Test
    @DisplayName("Kullanıcı bilgilerini kısmi güncelle (PATCH)")
    @Story("Kullanıcı Kısmi Güncelleme")
    @Severity(SeverityLevel.NORMAL)
    void should_update_user_with_patch() {
        String patchBody = """
                {
                    "email": "yeni@example.com"
                }
                """;

        given()
                .log().all()
                .contentType("application/json")
                .body(patchBody)
                .when()
                .patch("/users/1")
                .then()
                .log().all()
                .statusCode(200)
                .body("email", equalTo("yeni@example.com"));
    }
    @Test
    @DisplayName("Kullanıcıyı sil (DELETE)")
    @Story("Kullanıcı Silme")
    @Severity(SeverityLevel.CRITICAL)
    void should_delete_user() {
        should_get_single_user();

        Object userIdToDelete = getValue("userId01");

        given()
                .log().all()
                .when()
                .delete("/users/" + userIdToDelete)
                .then()
                .log().all()
                .statusCode(200)
                .body(equalTo("{}"))
                .body("isEmpty()", equalTo(true));

        System.out.println("✅ User ID " + userIdToDelete + " başarıyla silindi!\n");
    }

    @Test
    @DisplayName("Kullanıcı listesini doğrula")
    @Story("Liste Doğrulama")
    @Severity(SeverityLevel.NORMAL)
    void should_verify_user_list() {
        given()
                .log().all()
                .when()
                .get("/users")
                .then()
                .log().all()
                .statusCode(200)
                .body("size()", equalTo(10))
                .body("id", hasItems(1, 2, 3))
                .body("email", everyItem(containsString("@")))
                .body("[0].name", notNullValue());
    }

    @Test
    @DisplayName("Response header'larını doğrula")
    @Story("Header Doğrulama")
    @Severity(SeverityLevel.MINOR)
    void should_verify_response_headers() {
        given()
                .log().all()
                .when()
                .get("/users/1")
                .then()
                .statusCode(200)
                .log().all()
                .header("Content-Type", containsString("application/json"));
    }

    @Test
    @DisplayName("Response süresini doğrula (performans testi)")
    @Story("Performans Testi")
    @Severity(SeverityLevel.NORMAL)
    void should_verify_response_time() {
        given()
                .when()
                .get("/users/1")
                .then()
                .log().all()
                .statusCode(200)
                .time(lessThan(3000L));
    }

    @Test
    @DisplayName("Response'u extract et ve çoklu doğrulama yap")
    @Story("Response Extraction")
    @Severity(SeverityLevel.NORMAL)
    void should_extract_and_verify_response() {
        Response response = given()
                .when()
                .log().all()
                .get("/users/1")
                .then()
                .statusCode(200)
                .log().all()
                .extract()
                .response();

        int userId = response.path("id");
        String email = response.path("email");
        String name = response.path("name");
        String username = response.path("username");

        System.out.println("User ID: " + userId);
        System.out.println("Email: " + email);
        System.out.println("Name: " + name);
        System.out.println("Username: " + username);
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("Response Time: " + response.getTime() + "ms");

        assert userId == 1;
        assert email != null;
        assert name != null;
        assert username != null;
        assert response.getStatusCode() == 200;
    }

    
    
    @Test
    @DisplayName("Path parametreleri ile kullanıcı bilgisi getir")
    @Story("Path Parametreleri")
    @Severity(SeverityLevel.NORMAL)
    void should_work_with_path_parameters() {
        int userId = 5;

        Response response = given()
                .log().all()
                .pathParam("id", userId)
                .when()
                .get("/users/{id}")
                .then()
                .log().all()
                .statusCode(200)
                .body("id", equalTo(userId))
                .body("name", notNullValue())
                .extract()
                .response();

        // String karşılaştırması için equals() kullanılmalı, == değil!
        String companyName = response.path("company.name");
        assert companyName.equals("Keebler LLC") : "Company name beklenen değerle eşleşmiyor: " + companyName;

        System.out.println("✅ Path parameter ile user bilgisi çekildi: " + companyName + "\n");
    }

    
    @Test
    @DisplayName("Response body'nin boş olmadığını doğrula")
    @Story("Response Validation")
    @Severity(SeverityLevel.MINOR)
    void should_verify_response_body_not_empty() {
        given()
                .when()
                .get("/users")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0));
    }

    
    @Test
    @DisplayName("Tek bir post bilgisini getir")
    @Story("Post Yönetimi")
    @Severity(SeverityLevel.NORMAL)
    void should_get_single_post() {
        given()
                .when()
                .log().all()
                .get("/posts/1")
                .then()
                .log().all()
                .statusCode(200)
                .body("id", equalTo(1))
                .body("userId", equalTo(1))
                .body("title", notNullValue())
                .body("body", notNullValue());
    }

    
    @Test
    @DisplayName("Yeni post oluştur")
    @Story("Post Oluşturma")
    @Severity(SeverityLevel.CRITICAL)
    void should_create_new_post() {
        String postBody = """
                {
                    "title": "Test Başlığı",
                    "body": "Test içeriği burada",
                    "userId": 1
                }
                """;

        given()
                .contentType("application/json")
                .body(postBody)
                .when()
                .post("/posts")
                .then()
                .statusCode(201)
                .body("title", equalTo("Test Başlığı"))
                .body("body", equalTo("Test içeriği burada"))
                .body("userId", equalTo(1))
                .body("id", notNullValue());
    }

    
    @Test
    @DisplayName("Post yorumlarını getir")
    @Story("Yorum Yönetimi")
    @Severity(SeverityLevel.NORMAL)
    void should_get_post_comments() {
        given()
                .log().all()
                .queryParam("postId", 1)
                .when()
                .get("/comments")
                .then()
                .log().all()
                .statusCode(200)
                .body("size()", equalTo(5))
                .body("[0].postId", equalTo(1))
                .body("[0].email", containsString("@"));
    }

    
    @Test
    @DisplayName("Kullanıcıya ait albümleri listele")
    @Story("Albüm Yönetimi")
    @Severity(SeverityLevel.NORMAL)
    void should_get_user_albums() {
        given()
                .queryParam("userId", 1)
                .when()
                .get("/albums")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("[0].userId", equalTo(1))
                .body("[0].title", notNullValue());
    }

    
    @Test
    @DisplayName("Custom header'lar ile istek gönder")
    @Story("Custom Headers")
    @Severity(SeverityLevel.MINOR)
    void should_send_request_with_custom_headers() {
        given()
                .header("User-Agent", "Mozilla/5.0")
                .header("Accept-Language", "tr-TR")
                .header("Custom-Header", "Test-Value")
                .when()
                .get("/users/1")
                .then()
                .statusCode(200)
                .body("id", equalTo(1));
    }

    
    @Test
    @DisplayName("Kullanıcıya ait görevleri listele")
    @Story("Todo Yönetimi")
    @Severity(SeverityLevel.NORMAL)
    void should_get_user_todos() {
        given()
                .queryParam("userId", 1)
                .when()
                .get("/todos")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("[0].userId", equalTo(1))
                .body("[0].completed", notNullValue());
    }

    
    @Test
    @DisplayName("Albüm fotoğraflarını getir")
    @Story("Fotoğraf Yönetimi")
    @Severity(SeverityLevel.NORMAL)
    void should_get_album_photos() {
        given()
                .log().all()
                .queryParam("albumId", 1)
                .when()
                .get("/photos")
                .then()
                .statusCode(200)
                .log().all()
                .body("size()", equalTo(50))
                .body("[0].albumId", equalTo(1))
                .body("[0].title", notNullValue())
                .body("[0].url", notNullValue())
                .body("[0].thumbnailUrl", notNullValue());
    }

    
    @Test
    @DisplayName("Post oluştur ve ID'yi extract et")
    @Story("ID Extraction")
    @Severity(SeverityLevel.NORMAL)
    void should_create_post_and_extract_id() {
        String newPostBody = """
                {
                    "title": "Yeni Blog Post",
                    "body": "Bu post'un ID'sini sonraki testlerde kullanacağız",
                    "userId": 1
                }
                """;

        // Post oluştur ve ID'yi çıkar
        int createdPostId = given()
                .log().all()
                .contentType("application/json")
                .body(newPostBody)
                .when()
                .post("/posts")
                .then()
                .statusCode(201)
                .log().all()
                .body("title", equalTo("Yeni Blog Post"))
                .body("id", notNullValue())
                .extract()
                .path("id");

        // ID'yi konsola yazdır
        System.out.println("Oluşturulan Post ID: " + createdPostId);

        // ID'nin null olmadığını doğrula
        assert createdPostId > 0 : "Post ID pozitif bir değer olmalı";
    }

    
    @Test
    @DisplayName("Extract edilen ID'yi path ve query parametrelerinde kullan")
    @Story("ID Kullanımı - Path & Query Params")
    @Severity(SeverityLevel.NORMAL)
    void should_use_extracted_id_in_path() {
        // Adım 1: Tüm postları çek ve ilk post'un ID'sini al
        int firstPostId = given()
                .log().all()
                .when()
                .get("/posts")
                .then()
                .statusCode(200)
                .log().all()
                .body("size()", greaterThan(0))
                .extract()
                .path("[10].id");

        System.out.println("Çıkarılan Post ID: " + firstPostId);

        // Adım 2: Çıkardığımız ID'yi kullanarak o post'un yorumlarını getir
        // ID'yi QUERY parametresi olarak kullanıyoruz
        given()
                .log().all()
                .queryParam("postId", firstPostId)
                .when()
                .get("/comments")
                .then()
                .log().all()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("[0].postId", equalTo(firstPostId));

        System.out.println("Post ID " + firstPostId + " başarıyla query parametresinde kullanıldı!");

        // Adım 3: Aynı ID'yi PATH parametresinde de kullanalım
        given()
                .log().all()
                .pathParam("id", firstPostId)
                .when()
                .get("/posts/{id}")
                .then()
                .statusCode(200)
                .log().all()
                .body("id", equalTo(firstPostId));

        System.out.println("Post ID " + firstPostId + " başarıyla path parametresinde de kullanıldı!");
    }

    
    @Test
    @DisplayName("Extract edilen ID'yi request body'de kullan")
    @Story("ID Kullanımı - Request Body")
    @Severity(SeverityLevel.CRITICAL)
    void should_use_extracted_id_in_request_body() {
        // Adım 1: Yeni bir post oluştur
        String createPostBody = """
                {
                    "title": "Test Post - Request Body Örneği",
                    "body": "Bu post'a yorum ekleyeceğiz",
                    "userId": 3
                }
                """;

        Response postResponse = given()
                .log().all()
                .contentType("application/json")
                .body(createPostBody)
                .when()
                .post("/posts")
                .then()
                .statusCode(201)
                .log().all()
                .extract()
                .response();

        int postId = postResponse.path("id");
        System.out.println("Oluşturulan Post ID: " + postId);

        // Adım 2: Oluşturduğumuz post'un ID'sini kullanarak yorum ekle
        // ID'yi REQUEST BODY içinde kullanıyoruz
        String commentBody = String.format("""
                {
                    "postId": %d,
                    "name": "Ahmet Yılmaz",
                    "email": "ahmet@example.com",
                    "body": "Bu yorum, ID'si %d olan post için eklendi"
                }
                """, postId, postId);

        Response commentResponse = given()
                .log().all()
                .contentType("application/json")
                .body(commentBody)
                .when()
                .post("/comments")
                .then()
                .statusCode(201)
                .log().all()
                .body("postId", equalTo(postId))
                .body("email", equalTo("ahmet@example.com"))
                .extract()
                .response();

        // Response'tan dönen comment ID'yi kontrol et
        Integer commentId = commentResponse.path("id");

        // Yöntem 1: assert ile null kontrolü
        assert commentId != null : "Comment ID null olamaz";

        // Yöntem 2: JUnit assertion ile daha detaylı kontrol
        assertNotNull(commentId, "Response'tan dönen comment ID boş olmamalı");
        assertTrue(commentId > 0, "Comment ID pozitif bir değer olmalı");

        System.out.println("✅ Post ID " + postId + " için yorum oluşturuldu. Comment ID: " + commentId);
        System.out.println("✅ Response'tan dönen comment ID boş değil ve geçerli: " + commentId);
    }

    
    @Test
    @DisplayName("Zincirleme API çağrıları - User → Posts → Comments")
    @Story("Zincirleme API Çağrıları")
    @Severity(SeverityLevel.CRITICAL)
    void should_chain_multiple_api_calls_with_extracted_ids() {
        // Adım 1: Tüm kullanıcıları çek ve ilk kullanıcının ID'sini al
        Response userResponse = given()
                .when()
                .get("/users")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .extract()
                .response();

        int userId = userResponse.path("[0].id");
        String userName = userResponse.path("[0].name");
        System.out.println("Çıkarılan User ID: " + userId + " (İsim: " + userName + ")");

        // Adım 2: Bu kullanıcının postlarını çek
        Response postsResponse = given()
                .queryParam("userId", userId)
                .when()
                .get("/posts")
                .then()
                .statusCode(200)
                .log().all()
                .body("size()", greaterThan(0))
                .body("[0].userId", equalTo(userId))
                .extract()
                .response();

        int firstPostId = postsResponse.path("[0].id");
        String postTitle = postsResponse.path("[0].title");
        System.out.println("User ID " + userId + " kullanılarak " + postsResponse.path("size()") +
                           " adet post çekildi. İlk post ID: " + firstPostId);
        System.out.println("İlk Post Başlığı: " + postTitle);

        // Adım 3: İlk post'un yorumlarını çek
        Response commentsResponse = given()
                .queryParam("postId", firstPostId)
                .when()
                .get("/comments")
                .then()
                .statusCode(200)
                .log().all()
                .body("size()", greaterThan(0))
                .body("[0].postId", equalTo(firstPostId))
                .extract()
                .response();

        int commentCount = commentsResponse.path("size()");
        String firstCommentEmail = commentsResponse.path("[0].email");
        System.out.println("Post ID " + firstPostId + " için " + commentCount + " adet yorum çekildi");
        System.out.println("İlk yorumun email'i: " + firstCommentEmail);

        // Adım 4: Sonuçları doğrula
        assert userId > 0 : "User ID pozitif olmalı";
        assert firstPostId > 0 : "Post ID pozitif olmalı";
        assert commentCount > 0 : "En az bir yorum olmalı";

        System.out.println("✅ Zincirleme API çağrıları başarılı! User -> Posts -> Comments akışı tamamlandı.");
    }
    
    @Test
    @DisplayName("TestDataStore kullanımı - Veri saklama ve okuma")
    @Story("Test Data Management")
    @Severity(SeverityLevel.NORMAL)
    void should_demonstrate_test_data_store() {
        System.out.println("\n=== TestDataStore Demo Başlıyor ===");

        // 1. Veri kaydetme
        setValue("testName", "Demo Test");
        setValue("testId", 999);
        setValue("isActive", true);
        setValue("testScore", 95.5);

        // 2. Depoyu yazdırma
        printAll();

        // 3. Veri okuma
        String name = getStringValue("testName");
        Integer id = getIntValue("testId");
        Object isActive = getValue("isActive");
        Object score = getValue("testScore");

        System.out.println("\n=== Okunan Veriler ===");
        System.out.println("Test Name: " + name);
        System.out.println("Test ID: " + id);
        System.out.println("Is Active: " + isActive);
        System.out.println("Test Score: " + score);

        // 4. Anahtar kontrolü
        boolean hasTestName = hasKey("testName");
        boolean hasNonExistent = hasKey("nonExistent");

        System.out.println("\n=== Anahtar Kontrolü ===");
        System.out.println("'testName' var mı? " + hasTestName);
        System.out.println("'nonExistent' var mı? " + hasNonExistent);

        // 5. Doğrulamalar
        assert name.equals("Demo Test");
        assert id == 999;
        assert (Boolean) isActive == true;

        System.out.println("\n✅ TestDataStore başarıyla kullanıldı!");
        System.out.println("=================================\n");
    }

    // ========================================
    // 🎯 RequestSpecification Kullanım Örnekleri
    // ========================================

    
    @Test
    @DisplayName("RequestSpecification ile GET isteği")
    @Story("RequestSpecification Kullanımı")
    @Severity(SeverityLevel.NORMAL)
    void should_use_request_specification_for_get() {
        System.out.println("\n🎯 RequestSpecification ile GET isteği yapılıyor...\n");

        given()
                .spec(requestSpec) // 📦 Hazır spec'i kullan - Tüm ortak ayarlar dahil!
                .log().all() // Request detaylarını görmek için
                .when()
                .get("/users/1")
                .then()
                .statusCode(200)
                .body("id", equalTo(1))
                .body("name", equalTo("Leanne Graham"));

        System.out.println("✅ RequestSpecification başarıyla kullanıldı!");
        System.out.println("💡 Not: Base URI, headers ve content-type spec'ten geldi!\n");
    }

    @Test
    @DisplayName("RequestSpecification ile POST isteği")
    @Story("RequestSpecification Kullanımı")
    @Severity(SeverityLevel.NORMAL)
    void should_use_request_specification_for_post() {
        String newUser = """
                {
                    "name": "Mehmet Özkan",
                    "username": "mehmetozkan",
                    "email": "mehmet@example.com"
                }
                """;

        given()
                .spec(requestSpec) // 📦 Ortak ayarlar burada!
                // contentType("application/json") yazmaya gerek yok - spec'te var!
                .body(newUser)
                .log().all()
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .body("name", equalTo("Mehmet Özkan"))
                .body("email", equalTo("mehmet@example.com"));

        System.out.println("✅ POST isteği başarılı - Content-Type spec'ten geldi!\n");
    }

    
    @Test
    @DisplayName("RequestSpecification ile PUT isteği")
    @Story("RequestSpecification Kullanımı")
    @Severity(SeverityLevel.NORMAL)
    void should_use_request_specification_for_put() {
        String updateUser = """
                {
                    "id": 1,
                    "name": "Zeynep Kaya",
                    "username": "zeynepkaya",
                    "email": "zeynep@example.com"
                }
                """;

        given()
                .spec(requestSpec)
                .body(updateUser)
                .when()
                .put("/users/1")
                .then()
                .statusCode(200)
                .body("name", equalTo("Zeynep Kaya"));

        System.out.println("✅ PUT isteği başarılı!\n");
    }

    
    @Test
    @DisplayName("RequestSpecification'ı override et")
    @Story("RequestSpecification Override")
    @Severity(SeverityLevel.MINOR)
    void should_override_request_specification() {
        given()
                .spec(requestSpec) // Önce spec'i kullan
                .header("X-Custom-Header", "CustomValue") // Ekstra header ekle
                .queryParam("_limit", 5) // Query param ekle
                .log().all()
                .when()
                .get("/users")
                .then()
                .statusCode(200)
                .body("size()", equalTo(5));

        System.out.println("✅ Spec üzerine ekstra ayarlar eklendi!\n");
    }

    
    @Test
    @DisplayName("Özel RequestSpecification oluştur")
    @Story("Dinamik RequestSpecification")
    @Severity(SeverityLevel.NORMAL)
    void should_create_custom_request_specification() {
        System.out.println("\n🎯 Özel RequestSpecification oluşturuluyor...\n");

        // Özel bir spec oluştur - örneğin authenticated requests için
        RequestSpecification authSpec = given()
                .baseUri("https://jsonplaceholder.typicode.com")
                .contentType("application/json")
                .header("Authorization", "Bearer fake-token-for-demo")
                .header("X-API-Version", "v2")
                .log().all();

        System.out.println("📦 Özel spec oluşturuldu - Auth token ve API version eklendi!\n");

        // Bu spec'i kullan
        given()
                .spec(authSpec)
                .when()
                .get("/users/1")
                .then()
                .statusCode(200);

        System.out.println("✅ Özel spec başarıyla kullanıldı!\n");
        System.out.println("💡 Gerçek projelerde farklı ortamlar için farklı spec'ler olabilir:");
        System.out.println("   • devRequestSpec");
        System.out.println("   • testRequestSpec");
        System.out.println("   • prodRequestSpec\n");
    }

    // ========================================
    // 🎯 @ParameterizedTest - Karate DSL Scenario Outline Benzeri
    // ========================================

    
    @ParameterizedTest(name = "Kullanıcı Oluştur: {0} ({1})")
    @DisplayName("Farklı verilerle kullanıcı oluştur (@CsvSource)")
    @Story("Parametreli Test - CsvSource")
    @Severity(SeverityLevel.CRITICAL)
    @CsvSource({
            "Ahmet Yılmaz, ahmetyilmaz, ahmet@example.com",
            "Ayşe Demir, aysedemir, ayse@example.com",
            "Mehmet Kaya, mehmetkaya, mehmet@example.com",
            "Zeynep Özkan, zeynepozkan, zeynep@example.com",
            "Can Arslan, canarslan, can@example.com"
    })
    void should_create_users_with_different_data(String name, String username, String email) {
        System.out.println("\n🎯 Parametreli Test - Kullanıcı oluşturuluyor...");
        System.out.println("   Name: " + name);
        System.out.println("   Username: " + username);
        System.out.println("   Email: " + email + "\n");

        String requestBody = String.format("""
                {
                    "name": "%s",
                    "username": "%s",
                    "email": "%s"
                }
                """, name, username, email);

        Response response = given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .body("name", equalTo(name))
                .body("username", equalTo(username))
                .body("email", equalTo(email))
                .body("id", notNullValue())
                .extract()
                .response();

        int userId = response.path("id");
        System.out.println("✅ Kullanıcı başarıyla oluşturuldu! ID: " + userId);
        System.out.println("   " + name + " (" + username + ") - " + email + "\n");
    }

    
    @ParameterizedTest(name = "User ID {0} - {1} doğrulaması")
    @DisplayName("Kullanıcı verilerini doğrula (@MethodSource)")
    @Story("Parametreli Test - MethodSource")
    @Severity(SeverityLevel.CRITICAL)
    @MethodSource("provideUserData")
    void should_validate_users_with_method_source(int userId, String expectedName, String expectedUsername, String expectedEmail) {
        System.out.println("\n🎯 MethodSource Parametreli Test");
        System.out.println("   User ID: " + userId);
        System.out.println("   Beklenen Name: " + expectedName);
        System.out.println("   Beklenen Username: " + expectedUsername);
        System.out.println("   Beklenen Email: " + expectedEmail + "\n");

        Response response = given()
                .spec(requestSpec)
                .pathParam("userId", userId)
                .log().uri()
                .when()
                .get("/users/{userId}")
                .then()
                .statusCode(200)
                .body("id", equalTo(userId))
                .body("name", equalTo(expectedName))
                .body("username", equalTo(expectedUsername))
                .body("email", equalTo(expectedEmail))
                .extract()
                .response();

        // Response'tan veri çıkarma ve console'a yazdırma
        String actualName = response.path("name");
        String actualUsername = response.path("username");
        String actualEmail = response.path("email");

        System.out.println("✅ Doğrulama başarılı!");
        System.out.println("   Gerçek: " + actualName + " (" + actualUsername + ") - " + actualEmail);
        System.out.println("   Beklenen ile eşleşti! ✓\n");
    }

    
    static Stream<Arguments> provideUserData() {
        return Stream.of(
                Arguments.of(1, "Leanne Graham", "Bret", "Sincere@april.biz"),
                Arguments.of(2, "Ervin Howell", "Antonette", "Shanna@melissa.tv"),
                Arguments.of(3, "Clementine Bauch", "Samantha", "Nathan@yesenia.net"),
                Arguments.of(4, "Patricia Lebsack", "Karianne", "Julianne.OConner@kory.org"),
                Arguments.of(5, "Chelsey Dietrich", "Kamren", "Lucio_Hettinger@annie.ca")
        );
    }

    
    @ParameterizedTest(name = "Post Oluştur: {0} (User ID: {2})")
    @CsvSource({
            "Parametreli Test Başlığı 1, Bu parametreli testin body içeriği 1, 1",
            "Parametreli Test Başlığı 2, Bu parametreli testin body içeriği 2, 2",
            "Parametreli Test Başlığı 3, Bu parametreli testin body içeriği 3, 3",
            "BaseApiTest ile Kolay, RequestSpec sayesinde setup yok!, 1",
            "JUnit 5 Parameterized, Karate Scenario Outline gibi çalışıyor, 2"
    })
    void should_create_posts_with_different_data(String title, String body, int userId) {
        System.out.println("\n🎯 Post Oluşturma - Parametreli Test");
        System.out.println("   Title: " + title);
        System.out.println("   Body: " + body);
        System.out.println("   User ID: " + userId + "\n");

        String requestBody = String.format("""
                {
                    "title": "%s",
                    "body": "%s",
                    "userId": %d
                }
                """, title, body, userId);

        Response response = given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .post("/posts")
                .then()
                .statusCode(201)
                .body("title", equalTo(title))
                .body("body", equalTo(body))
                .body("userId", equalTo(userId))
                .body("id", notNullValue())
                .extract()
                .response();

        int postId = response.path("id");
        System.out.println("✅ Post başarıyla oluşturuldu! ID: " + postId);
        System.out.println("   \"" + title + "\" - User ID: " + userId + "\n");
    }

    
    @ParameterizedTest(name = "Posts Query: userId={0}, limit={1}")
    @MethodSource("provideQueryParams")
    void should_get_posts_with_query_params(int userId, int limit, int expectedSize) {
        System.out.println("\n🎯 Query Parameter Testi");
        System.out.println("   User ID: " + userId);
        System.out.println("   Limit: " + limit);
        System.out.println("   Beklenen Sonuç: " + expectedSize + " post\n");

        Response response = given()
                .spec(requestSpec)
                .queryParam("userId", userId)
                .queryParam("_limit", limit)
                .log().uri()
                .when()
                .get("/posts")
                .then()
                .statusCode(200)
                .body("size()", equalTo(expectedSize))
                .body("[0].userId", equalTo(userId))
                .extract()
                .response();

        int actualSize = response.path("size()");
        System.out.println("✅ Query test başarılı!");
        System.out.println("   " + actualSize + " post döndü (beklenen: " + expectedSize + ")");
        System.out.println("   User ID " + userId + " filtrelemesi çalışıyor ✓\n");
    }

    
    static Stream<Arguments> provideQueryParams() {
        return Stream.of(
                Arguments.of(1, 5, 5),  // userId=1, limit=5, beklenen=5
                Arguments.of(1, 3, 3),  // userId=1, limit=3, beklenen=3
                Arguments.of(2, 4, 4),  // userId=2, limit=4, beklenen=4
                Arguments.of(3, 2, 2),  // userId=3, limit=2, beklenen=2
                Arguments.of(1, 1, 1)   // userId=1, limit=1, beklenen=1
        );
    }

    
    @ParameterizedTest(name = "Kullanıcı Oluştur (Email: {0})")
    @CsvSource({
            "valid@example.com",
            "test.user@example.com",
            "user+tag@example.co.uk",
            "user_name@example-domain.com"
    })
    void should_accept_valid_email_formats(String email) {
        System.out.println("\n🎯 Email Format Testi: " + email);

        String requestBody = String.format("""
                {
                    "name": "Test User",
                    "username": "testuser",
                    "email": "%s"
                }
                """, email);

        Response response = given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .body("email", equalTo(email))
                .extract()
                .response();

        System.out.println("✅ Email formatı kabul edildi: " + email);
        System.out.println("   User ID: " + response.path("id") + "\n");
    }

}
