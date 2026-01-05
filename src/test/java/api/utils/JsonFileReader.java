package api.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * 📁 JsonFileReader - JSON dosyalarını okumak için utility class
 *
 * Bu class, test request body'lerini JSON dosyalarından dinamik olarak okur.
 *
 * AVANTAJLAR:
 * ✅ Request body'ler ayrı dosyalarda - kod daha temiz
 * ✅ JSON dosyalarını değiştirmek kolay
 * ✅ Aynı JSON'u birden fazla testte kullanabilirsiniz
 * ✅ JSON validation otomatik
 * ✅ Tekrar kullanılabilir
 *
 * KULLANIM:
 * String requestBody = JsonFileReader.read("requests/create_user.json");
 */
public class JsonFileReader {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    // JSON dosyasını String olarak okur
    public static String read(String filePath) {
        try (InputStream stream = JsonFileReader.class.getClassLoader()
                .getResourceAsStream(filePath)) {

            if (stream == null) {
                throw new RuntimeException("❌ Dosya bulunamadı: " + filePath);
            }

            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("❌ JSON okuma hatası: " + filePath, e);
        }
    }

    // JSON dosyasını JsonNode olarak okur
    public static JsonNode readAsJsonNode(String filePath) {
        try {
            return objectMapper.readTree(read(filePath));
        } catch (IOException e) {
            throw new RuntimeException("❌ JSON parse hatası: " + filePath, e);
        }
    }

    // JSON dosyasının var olup olmadığını kontrol eder
    public static boolean exists(String filePath) {
        try (InputStream stream = JsonFileReader.class.getClassLoader()
                .getResourceAsStream(filePath)) {
            return stream != null;
        } catch (IOException e) {
            return false;
        }
    }

    // JSON dosyasını güzel formatlı şekilde yazdırır (debug için)
    public static void prettyPrint(String filePath) {
        try {
            JsonNode jsonNode = readAsJsonNode(filePath);
            String prettyJson = objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValueAsString(jsonNode);
            System.out.println("\n📄 " + filePath + ":");
            System.out.println(prettyJson);
        } catch (Exception e) {
            System.err.println("❌ Pretty print hatası: " + e.getMessage());
        }
    }
}
