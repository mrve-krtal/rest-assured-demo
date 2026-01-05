package api;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;

import static io.restassured.RestAssured.given;

/**
 * 🎯 BaseApiTest - Tüm API testleri için temel sınıf
 *
 * Bu sınıf tüm API test class'larının extend edeceği base class'tır.
 * Ortak ayarları ve RequestSpecification'ı burada tanımlayarak:
 * ✅ Kod tekrarını önleriz
 * ✅ Merkezi yapılandırma sağlarız
 * ✅ Bakım maliyetini düşürürüz
 * ✅ Tutarlılık sağlarız
 * ✅ Allure raporlama otomatik çalışır
 *
 * KULLANIM:
 * public class UserApiTest extends BaseApiTest {
 *     // Artık requestSpec ve setup otomatik gelir!
 * }
 *
 * AVANTAJLAR:
 * - Yeni test class'ı açtığınızda setup tekrar yazmaya gerek yok
 * - Base URI değişirse sadece burayı güncellersiniz
 * - RequestSpecification ayarları tek yerden yönetilir
 * - Test class'ları sadece test metodlarına odaklanır
 * - Allure raporlama otomatik eklenir
 */
public class BaseApiTest {

    // 📦 RequestSpecification: Tüm testler için ortak ayarlar
    // protected: Alt class'lar erişebilsin
    protected static RequestSpecification requestSpec;

    /**
     * Tüm testlerden önce base URI'ı ve RequestSpecification'ı ayarla
     *
     * RequestSpecification kullanmanın faydaları:
     * ✅ Base URI'ı her testte tekrar yazmaya gerek yok
     * ✅ Ortak header'ları tek yerden yönetiyoruz
     * ✅ Content-Type gibi sabit ayarları merkezi tutuyoruz
     * ✅ Logging ayarlarını tek yerden kontrol ediyoruz
     * ✅ Allure raporlama otomatik eklenir
     *
     * NOT: Alt class'lardaki @BeforeAll metotları bu metottan SONRA çalışır
     */
    @BeforeAll
    static void baseSetup() {
        RestAssured.baseURI = "https://jsonplaceholder.typicode.com";

        requestSpec = given()
                .baseUri("https://jsonplaceholder.typicode.com")
                .contentType("application/json")
                .header("Accept", "application/json")
                .filter(new AllureRestAssured())
                .log().ifValidationFails();
    }

    protected static RequestSpecification createAuthenticatedRequestSpec(String token) {
        return given()
                .baseUri(RestAssured.baseURI)
                .contentType("application/json")
                .header("Accept", "application/json")
                .header("Authorization", token)
                .log().ifValidationFails();
    }
}
