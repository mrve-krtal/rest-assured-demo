package api;

import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * 📊 AllureReportTest - Allure Raporlama Örnekleri
 *
 * Bu sınıf Allure annotation'larının kullanımını gösterir:
 * - @Epic, @Feature, @Story ile test organizasyonu
 * - @Severity ile test önceliği
 * - @Description ile detaylı açıklama
 * - @Step ile test adımları
 *
 * Raporları görmek için:
 * 1. mvn clean test
 * 2. mvn allure:serve
 */
@Epic("API Test Otomasyonu")
@Feature("Kullanıcı Yönetimi")
public class AllureReportTest extends BaseApiTest {

    @Test
    @Story("Kullanıcı Sorgulama")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("Tek bir kullanıcının bilgilerini getir")
    @Description("Bu test, ID'si verilen bir kullanıcının tüm bilgilerini API'den çeker ve doğrular.")
    @Link(name = "User API Docs", url = "https://jsonplaceholder.typicode.com/users")
    void should_get_single_user_with_allure_report() {
        int userId = 1;

        Response response = getSingleUser(userId);

        validateUserResponse(response, userId);

        printUserDetails(response);
    }

    @Test
    @Story("Kullanıcı Listesi")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Tüm kullanıcıları listele")
    @Description("Bu test, sistemdeki tüm kullanıcıları listeler ve liste boyutunu kontrol eder.")
    void should_get_all_users_with_allure_report() {
        Response response = getAllUsers();

        validateUserListResponse(response);
    }

    @Test
    @Story("Kullanıcı Oluşturma")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Yeni kullanıcı oluştur")
    @Description("Bu test, yeni bir kullanıcı kaydı oluşturur ve response'u doğrular.")
    @Issue("JIRA-123")
    @TmsLink("TC-456")
    void should_create_new_user_with_allure_report() {
        String name = "Allure Test User";
        String username = "allureuser";
        String email = "allure@example.com";

        Response response = createUser(name, username, email);

        validateCreatedUser(response, name, username, email);

        logCreatedUserId(response);
    }

    @Test
    @Story("Post Yönetimi")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Kullanıcıya ait postları getir")
    @Description("Belirli bir kullanıcıya ait tüm postları çeker ve doğrular.")
    void should_get_posts_by_user_with_allure_report() {
        int userId = 1;

        Response response = getPostsByUser(userId);

        validatePostsResponse(response, userId);
    }

    @Test
    @Story("Parametre Testi")
    @Severity(SeverityLevel.MINOR)
    @DisplayName("Query parametreleri ile filtreleme")
    @Description("Query parametreleri kullanarak sonuç setini filtreler.")
    void should_filter_with_query_params_with_allure_report() {
        int userId = 1;
        int limit = 5;

        Response response = getPostsWithQueryParams(userId, limit);

        validateFilteredResponse(response, limit);
    }

    // ========================================
    // 🔧 Step Metodları (Allure Report'ta adım adım görünür)
    // ========================================

    @Step("User ID {userId} için GET isteği gönder")
    private Response getSingleUser(int userId) {
        Allure.parameter("userId", userId);

        return given()
                .spec(requestSpec)
                .pathParam("id", userId)
                .when()
                .get("/users/{id}")
                .then()
                .statusCode(200)
                .extract()
                .response();
    }

    @Step("User response'unu doğrula: User ID = {expectedUserId}")
    private void validateUserResponse(Response response, int expectedUserId) {
        response.then()
                .body("id", equalTo(expectedUserId))
                .body("name", notNullValue())
                .body("username", notNullValue())
                .body("email", containsString("@"));

        Allure.addAttachment("Response Body", "application/json", response.getBody().asString());
    }

    @Step("Kullanıcı detaylarını logla")
    private void printUserDetails(Response response) {
        String name = response.path("name");
        String username = response.path("username");
        String email = response.path("email");

        String details = String.format("Name: %s, Username: %s, Email: %s", name, username, email);
        Allure.addAttachment("User Details", "text/plain", details);

        System.out.println("✅ Kullanıcı bilgileri: " + details);
    }

    @Step("Tüm kullanıcıları getir")
    private Response getAllUsers() {
        return given()
                .spec(requestSpec)
                .when()
                .get("/users")
                .then()
                .statusCode(200)
                .extract()
                .response();
    }

    @Step("Kullanıcı listesi response'unu doğrula")
    private void validateUserListResponse(Response response) {
        int userCount = response.jsonPath().getList("$").size();

        response.then()
                .body("size()", equalTo(10))
                .body("email", everyItem(containsString("@")));

        Allure.addAttachment("User Count", String.valueOf(userCount));
        System.out.println("✅ Toplam kullanıcı sayısı: " + userCount);
    }

    @Step("Yeni kullanıcı oluştur: {name}")
    private Response createUser(String name, String username, String email) {
        Allure.parameter("name", name);
        Allure.parameter("username", username);
        Allure.parameter("email", email);

        String requestBody = String.format("""
                {
                    "name": "%s",
                    "username": "%s",
                    "email": "%s"
                }
                """, name, username, email);

        Allure.addAttachment("Request Body", "application/json", requestBody);

        return given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .extract()
                .response();
    }

    @Step("Oluşturulan kullanıcıyı doğrula")
    private void validateCreatedUser(Response response, String name, String username, String email) {
        response.then()
                .body("name", equalTo(name))
                .body("username", equalTo(username))
                .body("email", equalTo(email))
                .body("id", notNullValue());
    }

    @Step("Oluşturulan kullanıcının ID'sini logla")
    private void logCreatedUserId(Response response) {
        int userId = response.path("id");
        Allure.addAttachment("Created User ID", String.valueOf(userId));
        System.out.println("✅ Yeni kullanıcı oluşturuldu! ID: " + userId);
    }

    @Step("User ID {userId} için postları getir")
    private Response getPostsByUser(int userId) {
        Allure.parameter("userId", userId);

        return given()
                .spec(requestSpec)
                .queryParam("userId", userId)
                .when()
                .get("/posts")
                .then()
                .statusCode(200)
                .extract()
                .response();
    }

    @Step("Posts response'unu doğrula: User ID = {expectedUserId}")
    private void validatePostsResponse(Response response, int expectedUserId) {
        int postCount = response.jsonPath().getList("$").size();

        response.then()
                .body("size()", greaterThan(0))
                .body("[0].userId", equalTo(expectedUserId));

        Allure.addAttachment("Post Count", String.valueOf(postCount));
        System.out.println("✅ User ID " + expectedUserId + " için " + postCount + " post bulundu");
    }

    @Step("Query parametreleri ile postları getir: userId={userId}, limit={limit}")
    private Response getPostsWithQueryParams(int userId, int limit) {
        Allure.parameter("userId", userId);
        Allure.parameter("limit", limit);

        return given()
                .spec(requestSpec)
                .queryParam("userId", userId)
                .queryParam("_limit", limit)
                .when()
                .get("/posts")
                .then()
                .statusCode(200)
                .extract()
                .response();
    }

    @Step("Filtrelenmiş response'u doğrula: beklenen limit = {expectedLimit}")
    private void validateFilteredResponse(Response response, int expectedLimit) {
        int actualSize = response.jsonPath().getList("$").size();

        response.then()
                .body("size()", equalTo(expectedLimit));

        Allure.addAttachment("Actual Result Size", String.valueOf(actualSize));
        System.out.println("✅ Filtreleme başarılı! Dönen sonuç: " + actualSize + " (beklenen: " + expectedLimit + ")");
    }
}

