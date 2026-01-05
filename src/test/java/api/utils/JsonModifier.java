package api.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.Map;

/**
 * 🔧 JsonModifier - JSON'ları Karate DSL gibi değiştirmek için utility
 *
 * KARATE DSL KARŞILAŞTIRMASI:
 * Karate: * set body.fieldName = 'value'
 * Java:   modifier.set("fieldName", "value");
 *
 * KULLANIM:
 * JsonModifier modifier = new JsonModifier("requests/user.json");
 * modifier.set("name", "Ahmet").set("email", "ahmet@test.com").toJsonString();
 */
public class JsonModifier {

    private final ObjectMapper objectMapper;
    private JsonNode jsonNode;

    // JSON dosyasından JsonModifier oluştur
    public JsonModifier(String jsonFilePath) {
        this.objectMapper = new ObjectMapper();
        // JsonFileReader ile dosyadan JSON oku
        String jsonContent = JsonFileReader.read(jsonFilePath);
        try {
            // String JSON'u JsonNode objesine parse et
            this.jsonNode = objectMapper.readTree(jsonContent);
        } catch (Exception e) {
            throw new RuntimeException("❌ JSON parse hatası: " + jsonFilePath, e);
        }
    }

    // JSON string'den JsonModifier oluştur (static factory method)
    public static JsonModifier fromString(String jsonString) {
        JsonModifier modifier = new JsonModifier();
        try {
            // String JSON'u JsonNode objesine parse et
            modifier.jsonNode = modifier.objectMapper.readTree(jsonString);
        } catch (Exception e) {
            throw new RuntimeException("❌ JSON parse hatası", e);
        }
        return modifier;
    }

    // Private constructor - sadece fromString() için
    private JsonModifier() {
        this.objectMapper = new ObjectMapper();
    }

    // JSON field'ını set et (nested path destekler: "address.city")
    public JsonModifier set(String path, Object value) {
        if (!jsonNode.isObject()) {
            throw new RuntimeException("❌ Root JSON object değil!");
        }

        ObjectNode objectNode = (ObjectNode) jsonNode;

        // Nested path kontrolü (nokta içeriyorsa: "address.city")
        if (path.contains(".")) {
            setNestedField(objectNode, path, value);
        } else {
            // Basit field (tek seviye: "name")
            setSimpleField(objectNode, path, value);
        }

        // Method chaining için this döndür
        return this;
    }

    // JSON field'ını sil (nested path destekler: "address.city")
    public JsonModifier remove(String path) {
        if (!jsonNode.isObject()) {
            throw new RuntimeException("❌ Root JSON object değil!");
        }

        ObjectNode objectNode = (ObjectNode) jsonNode;

        // Nested path kontrolü
        if (path.contains(".")) {
            removeNestedField(objectNode, path);
        } else {
            // Basit field'ı direkt sil
            objectNode.remove(path);
        }

        // Method chaining için this döndür
        return this;
    }

    // Birden fazla field'ı Map ile toplu set et
    public JsonModifier setMultiple(Map<String, Object> fields) {
        // Map'teki her key-value için set() metodunu çağır
        fields.forEach(this::set);
        return this;
    }

    // Birden fazla field'ı toplu sil
    public JsonModifier removeMultiple(String... paths) {
        // Varargs array'ındaki her path için remove() çağır
        for (String path : paths) {
            remove(path);
        }
        return this;
    }

    // JSON'u String olarak döndür (tek satır, kompakt format)
    public String toJsonString() {
        try {
            // JsonNode'u String'e çevir
            return objectMapper.writeValueAsString(jsonNode);
        } catch (Exception e) {
            throw new RuntimeException("❌ JSON string dönüşüm hatası", e);
        }
    }

    // JSON'u güzel formatlı String olarak döndür (girintili format)
    public String toPrettyJsonString() {
        try {
            // Pretty printer: JSON'u girintili ve okunabilir formatta yazdırır
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonNode);
        } catch (Exception e) {
            throw new RuntimeException("❌ JSON pretty print hatası", e);
        }
    }

    // JSON'u console'a yazdır (debug için)
    public JsonModifier print() {
        System.out.println("\n📄 JSON:");
        // Pretty format ile yazdır
        System.out.println(toPrettyJsonString());
        // Method chaining için this döndür
        return this;
    }

    // ========================================
    // Private Helper Methods
    // ========================================

    // Basit field'ı set et (type-safe şekilde)
    private void setSimpleField(ObjectNode node, String fieldName, Object value) {
        // Value'nun tipine göre uygun put metodunu çağır
        if (value instanceof String) {
            node.put(fieldName, (String) value);
        } else if (value instanceof Integer) {
            node.put(fieldName, (Integer) value);
        } else if (value instanceof Long) {
            node.put(fieldName, (Long) value);
        } else if (value instanceof Double) {
            node.put(fieldName, (Double) value);
        } else if (value instanceof Boolean) {
            node.put(fieldName, (Boolean) value);
        } else if (value == null) {
            node.putNull(fieldName);
        } else {
            // Complex object: serialize to JsonNode
            JsonNode valueNode = objectMapper.valueToTree(value);
            node.set(fieldName, valueNode);
        }
    }

    // Nested field'ı set et (örn: "address.city")
    private void setNestedField(ObjectNode root, String path, Object value) {
        // Path'i noktalara göre böl: "address.city" -> ["address", "city"]
        String[] parts = path.split("\\.");
        ObjectNode current = root;

        // Son field hariç tüm path'i traverse et
        for (int i = 0; i < parts.length - 1; i++) {
            String part = parts[i];
            // Eğer intermediate object yoksa oluştur
            if (!current.has(part)) {
                current.set(part, objectMapper.createObjectNode());
            }
            JsonNode node = current.get(part);
            if (!node.isObject()) {
                throw new RuntimeException("❌ Path object değil: " + part);
            }
            // Bir sonraki seviyeye geç
            current = (ObjectNode) node;
        }

        // Son field'ı set et
        String lastField = parts[parts.length - 1];
        setSimpleField(current, lastField, value);
    }

    // Nested field'ı sil (örn: "address.city")
    private void removeNestedField(ObjectNode root, String path) {
        // Path'i noktalara göre böl
        String[] parts = path.split("\\.");
        ObjectNode current = root;

        // Son field'ın parent'ına kadar ilerle
        for (int i = 0; i < parts.length - 1; i++) {
            String part = parts[i];
            // Field yoksa zaten silinecek bir şey yok
            if (!current.has(part)) return;
            JsonNode node = current.get(part);
            if (!node.isObject()) return;
            current = (ObjectNode) node;
        }

        // Son field'ı sil
        current.remove(parts[parts.length - 1]);
    }
}
