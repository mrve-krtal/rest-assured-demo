package api;

import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;
import static api.TestDataStore.*;
import static org.testng.AssertJUnit.assertEquals;

@Epic("JSONPlaceholder API Test Otomasyonu")
@Feature("Post Yönetimi")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PostApiTest extends BaseApiTest {

    
    @BeforeAll
    static void postApiTestSetup() {
        clear();
    }

    // BaseApiTest'ten gelen requestSpec'i kullanarak GET isteği
    @Test
    @DisplayName("Tüm postları getir (RequestSpec kullanarak)")
    @Story("Post Listeleme")
    @Severity(SeverityLevel.CRITICAL)
    void should_get_all_posts_using_request_spec() {
        Response response = given()
                .spec(requestSpec)
                .queryParam("_limit", 10)
                .log().all() // Request'i logla (URL, headers, body)
                .when()
                .get("/posts")
                .then()
                .log().all() // Response'u logla (status, headers, body)
                .statusCode(200)
                .body("size()", equalTo(10))
                .body("size()", not(equalTo(11))) // Size 11 olmadığını doğrula
                .extract()
                .response();

        // Response'u güzel formatlı yazdır
        System.out.println("\n📄 Response Body:");
        System.out.println(response.asPrettyString());
    }

    // requestSpec ile POST isteği
    @Test
    @DisplayName("Yeni post oluştur (RequestSpec kullanarak)")
    @Story("Post Oluşturma")
    @Severity(SeverityLevel.CRITICAL)
    void should_create_post_using_request_spec() {
        String newPost = """
                {
                    "title": "BaseApiTest Sayesinde Kolay Test",
                    "body": "Artık her test class'ında setup yazmıyoruz!",
                    "userId": 1
                }
                """;

        Response response = given()
                .spec(requestSpec)
                .body(newPost)
                .log().all() // Request'i logla
                .when()
                .post("/posts")
                .then()
                .log().all() // Response'u logla
                .statusCode(201)
                .body("title", equalTo("BaseApiTest Sayesinde Kolay Test"))
                .body("userId", equalTo(1))
                .extract()
                .response();

        System.out.println("\n📄 Response Body:");
        System.out.println(response.asPrettyString());
    }

    // Belirli bir post'u getirme
    @Test
    @DisplayName("Tek bir post'u getir")
    @Story("Post Sorgulama")
    @Severity(SeverityLevel.NORMAL)
    void should_get_single_post() {
        int postId = 1;

        Response response = given()
                .spec(requestSpec)
                .pathParam("id", postId)
                .log().all() // Request'i logla
                .when()
                .get("/posts/{id}")
                .then()
                .log().all() // Response'u logla
                .statusCode(200)
                .body("id", equalTo(postId), "id", instanceOf(Integer.class))
                .body("title", notNullValue())
                .body("body", notNullValue())
                .body("userId", notNullValue())
                .extract()
                .response();

        assertEquals(response.statusCode(), 200);

        System.out.println("\n📄 Response Body:");
        System.out.println(response.asPrettyString());
    }

    // Post güncelleme (PUT)
    @Test
    @DisplayName("Post'u güncelle (PUT)")
    @Story("Post Güncelleme")
    @Severity(SeverityLevel.CRITICAL)
    void should_update_post_using_request_spec() {
        String updatedPost = """
                {
                    "id": 1,
                    "title": "Güncellenmiş Başlık - BaseApiTest Kullanımı",
                    "body": "Bu post BaseApiTest sayesinde kolay güncellendi",
                    "userId": 1
                }
                """;

        Response response = given()
                .spec(requestSpec)
                .body(updatedPost)
                .log().all() // Request'i logla
                .when()
                .put("/posts/1")
                .then()
                .log().all() // Response'u logla
                .statusCode(200)
                .body("title", equalTo("Güncellenmiş Başlık - BaseApiTest Kullanımı"))
                .body("id", equalTo(1))
                .extract()
                .response();

        System.out.println("\n📄 Response Body:");
        System.out.println(response.asPrettyString());
    }

    // Post silme (DELETE)
    @Test
    @DisplayName("Post'u sil (DELETE)")
    @Story("Post Silme")
    @Severity(SeverityLevel.CRITICAL)
    void should_delete_post() {
        int postId = 1;

        Response response = given()
                .spec(requestSpec)
                .log().all() // Request'i logla
                .when()
                .delete("/posts/" + postId)
                .then()
                .log().all() // Response'u logla
                .statusCode(200)
                .body("isEmpty()", is(true)) // Response body boş olmalı
                .body("id", not(equalTo(1))) // id:1 içermemeli
                .extract()
                .response();

        // Response body'nin gerçekten boş olduğunu kontrol et
        String responseBody = response.asString();
        System.out.println("\n📄 Response Body: " + (responseBody.isEmpty() || responseBody.equals("{}") ? "BOŞ ✅" : responseBody));

        // Response'ta id:1 olmadığını doğrula
        assert !responseBody.contains("\"id\":1") : "Response'ta id:1 olmamalı!";
        assert !responseBody.contains("\"id\": 1") : "Response'ta id:1 olmamalı!";
    }

    // Kullanıcıya ait postları çekme
    @Test
    @DisplayName("Kullanıcıya ait postları getir")
    @Story("Post Filtreleme")
    @Severity(SeverityLevel.NORMAL)
    void should_get_posts_by_user_id() {
        int userId = 1;

        Response response = given()
                .spec(requestSpec)
                .queryParam("userId", userId)
                .log().all() // Request'i logla
                .when()
                .get("/posts")
                .then()
                .log().all() // Response'u logla
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("[0].userId", equalTo(userId))
                .extract()
                .response();

        System.out.println("\n📄 Response Body:");
        System.out.println(response.asPrettyString());
    }

    // requestSpec'i override etme örneği
    @Test
    @DisplayName("RequestSpec'i custom header ile override et")
    @Story("RequestSpec Override")
    @Severity(SeverityLevel.MINOR)
    void should_override_request_spec_with_custom_header() {
        Response response = given()
                .spec(requestSpec)
                .header("X-Custom-Post-Header", "PostApiTest")
                .queryParam("_limit", 3)
                .log().all() // Request'i logla
                .when()
                .get("/posts")
                .then()
                .log().all() // Response'u logla
                .statusCode(200)
                .body("size()", equalTo(3))
                .extract()
                .response();

        System.out.println("\n📄 Response Body:");
        System.out.println(response.asPrettyString());
    }

    // TestDataStore ile veri paylaşımı
    @Test
    @DisplayName("Post oluştur ve ID'yi TestDataStore'a kaydet")
    @Story("Test Data Management")
    @Severity(SeverityLevel.NORMAL)
    void should_create_post_and_store_id() {
        String newPost = """
                {
                    "title": "TestDataStore Demo",
                    "body": "Bu post ID'si kaydedilecek",
                    "userId": 2
                }
                """;

        Response response = given()
                .spec(requestSpec)
                .body(newPost)
                .log().all() // Request'i logla
                .when()
                .post("/posts")
                .then()
                .log().all() // Response'u logla
                .statusCode(201)
                .extract()
                .response();

        System.out.println("\n📄 Response Body:");
        System.out.println(response.asPrettyString());

        int postId = response.path("id");
        setValue("createdPostId", postId);
        setValue("createdPostTitle", response.path("title"));

        // Doğrulama
        Object storedId = getValue("createdPostId");
        Object storedTitle = getValue("createdPostTitle");

        assert storedId.equals(postId) : "Kaydedilen ID eşleşmeli";
        assert storedTitle.equals(response.path("title")) : "Kaydedilen title eşleşmeli";

        assert getValue("createdPostId").equals(postId) : "Kaydedilen ID eşleşmeli";

    }

    // BaseApiTest'teki helper metodları kullanma
    @Test
    @DisplayName("BaseApiTest'teki authenticated spec'i kullan")
    @Story("Authentication")
    @Severity(SeverityLevel.NORMAL)
    void should_use_authenticated_spec_from_base() {
        var authSpec = createAuthenticatedRequestSpec("Bearer demo-token-123");

        Response response = given()
                .spec(authSpec)
                .log().all() // Request'i logla
                .when()
                .get("/posts/1")
                .then()
                .log().all() // Response'u logla
                .statusCode(200)
                .body("id", equalTo(1))
                .extract()
                .response();

        System.out.println("\n📄 Response Body:");
        System.out.println(response.asPrettyString());
    }

    // Post yorumlarını çekme
    @Test
    @DisplayName("Post yorumlarını getir")
    @Story("Yorum Yönetimi")
    @Severity(SeverityLevel.NORMAL)
    void should_get_post_comments() {
        int postId = 1;

        Response response = given()
                .spec(requestSpec)
                .queryParam("postId", postId)
                .log().all() // Request'i logla
                .when()
                .get("/comments")
                .then()
                .log().all() // Response'u logla
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("[0].postId", equalTo(postId))
                .body("[0].email", containsString("@"))
                .extract()
                .response();

        System.out.println("\n📄 Response Body:");
        System.out.println(response.asPrettyString());
    }
}

