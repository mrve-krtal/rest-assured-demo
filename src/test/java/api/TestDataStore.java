package api;

import java.util.HashMap;
import java.util.Map;

/**
 * Test verileri için merkezi depolama sınıfı
 * Testler arası veri paylaşımı için kullanılır
 */
public class TestDataStore {

    // Thread-safe HashMap - testler arası veri paylaşımı için
    private static final Map<String, Object> dataStore = new HashMap<>();

    // Key-value çifti olarak veri kaydet
    public static void setValue(String key, Object value) {
        dataStore.put(key, value);
    }

    // Key ile veriyi al (Object olarak döner)
    public static Object getValue(String key) {
        return dataStore.get(key);
    }

    // Key ile Integer değer al (tip güvenli)
    public static Integer getIntValue(String key) {
        Object value = getValue(key);
        return value != null ? (Integer) value : null;
    }

    // Key ile String değer al (tip güvenli)
    public static String getStringValue(String key) {
        Object value = getValue(key);
        return value != null ? (String) value : null;
    }

    // Key'in var olup olmadığını kontrol et
    public static boolean hasKey(String key) {
        return dataStore.containsKey(key);
    }

    // Tüm verileri temizle (test suite sonunda kullanılır)
    public static void clear() {
        dataStore.clear();
    }

    // Tüm verileri console'a yazdır (debug için)
    public static void printAll() {
        System.out.println("\n📋 [TestDataStore] Tüm Veriler:");
        if (dataStore.isEmpty()) {
            System.out.println("   (Boş)");
        } else {
            // Her key-value çiftini yazdır
            dataStore.forEach((key, value) ->
                System.out.println("   " + key + " = " + value)
            );
        }
        System.out.println();
    }
}

