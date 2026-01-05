# 📊 Allure Report - Sonuç Yönetimi

## ❓ Soru: Allure Otomatik Günceller mi? Üstüne mi Yazar?

**Kısa Cevap:** `mvn clean test` kullanırsanız **üstüne yazar**, `mvn test` kullanırsanız **üzerine ekler**.

---

## 🧪 Gerçek Test Sonuçları

### Test 1: İlk Çalıştırma (5 test)
```bash
$ rm -rf target/allure-results  # Temizle
$ mvn test -Dtest=AllureReportTest

Sonuç:
target/allure-results/
├── *-result.json (5 adet)  # 5 test sonucu
└── ...attachments

Allure Report'ta: 5 test görünür ✅
```

### Test 2: İkinci Çalıştırma - Clean OLMADAN (1 test daha)
```bash
$ mvn test -Dtest=AllureReportTest#should_get_single_user_with_allure_report
# NOT: "clean" YOK!

Sonuç:
target/allure-results/
├── *-result.json (6 adet)  # ESKİ 5 + YENİ 1 = 6 test!
└── ...attachments

Allure Report'ta: 6 test görünür ✅
```

### Test 3: Üçüncü Çalıştırma - Clean İLE (1 test)
```bash
$ mvn clean test -Dtest=AllureReportTest#should_get_single_user_with_allure_report
# NOT: "clean" VAR! Eskiler silindi!

Sonuç:
target/allure-results/
├── *-result.json (1 adet)  # ESKİLER SİLİNDİ, SADECE YENİ 1
└── ...attachments

Allure Report'ta: 1 test görünür ✅
```

---

## 📊 Davranış Tablosu

| Komut | Davranış | Sonuç |
|-------|----------|-------|
| `mvn clean test` | ❌ Eski sonuçları SİLER | Sadece YENİ testler görünür |
| `mvn test` | ✅ Eski sonuçları KORUR | ESKİ + YENİ testler görünür |
| `rm -rf target/allure-results` + `mvn test` | ❌ Manuel silme | Sadece YENİ testler görünür |

---

## 🎯 Senaryolar ve Öneriler

### Senaryo 1: İlk kez 70 test çalıştırdım, sonra 1 test daha çalıştırdım

#### Durum A: `mvn test` (clean YOK)
```bash
# İlk çalıştırma
$ mvn test -Dtest=UserApiTest
# 70 test çalıştı ✅

# İkinci çalıştırma (clean YOK!)
$ mvn test -Dtest=AllureReportTest#should_get_single_user_with_allure_report
# 1 test çalıştı ✅

# Allure raporu aç
$ mvn allure:serve
```

**Sonuç:** Raporda **71 test** görünür (70 + 1) ✅

---

#### Durum B: `mvn clean test` (clean VAR)
```bash
# İlk çalıştırma
$ mvn clean test -Dtest=UserApiTest
# 70 test çalıştı ✅

# İkinci çalıştırma (clean VAR!)
$ mvn clean test -Dtest=AllureReportTest#should_get_single_user_with_allure_report
# "clean" eski 70 testi sildi!
# 1 test çalıştı ✅

# Allure raporu aç
$ mvn allure:serve
```

**Sonuç:** Raporda **1 test** görünür (eskiler silindi) ❌

---

### Senaryo 2: Tüm testleri çalıştırıp rapor almak istiyorum

```bash
# ÖNERİLEN: clean ile başla
$ mvn clean test

# Allure raporu aç
$ mvn allure:serve
```

**Sonuç:** Sadece bu çalıştırmadaki testler görünür ✅

---

### Senaryo 3: Farklı zamanlarda çalıştırdığım testleri biriktirmek istiyorum

```bash
# İlk gün: Smoke testleri
$ mvn test -Dtest=SmokeTests

# İkinci gün: Regression testleri (clean YOK!)
$ mvn test -Dtest=RegressionTests

# Üçüncü gün: API testleri (clean YOK!)
$ mvn test -Dtest=ApiTests

# Toplu rapor
$ mvn allure:serve
```

**Sonuç:** Tüm testler (Smoke + Regression + API) raporda görünür ✅

---

## 💡 Best Practices

### ✅ YAPILMASI GEREKENLER

#### 1. Her test koşusunda temiz başlamak istiyorsanız
```bash
mvn clean test
```

#### 2. CI/CD pipeline'da (her zaman clean kullanın!)
```yaml
# Jenkins, GitHub Actions, GitLab CI, vb.
- name: Run tests
  run: mvn clean test  # clean olmazsa önceki build'in sonuçları kalır!

- name: Generate Allure Report
  run: mvn allure:report
```

#### 3. Lokal geliştirmede (hızlı test için)
```bash
# Hızlı test - clean yok
mvn test -Dtest=MyTest

# Sonra toplu rapor için clean ile
mvn clean test
mvn allure:serve
```

---

### ❌ YAPILMAMASI GEREKENLER

#### 1. CI/CD'de clean kullanmamak
```bash
# YANLIŞ! Önceki build'in sonuçları kalır
mvn test  # clean yok!
```

#### 2. Eski sonuçlarla karışık rapor
```bash
# Pazartesi
mvn test -Dtest=Test1  # 10 test

# Salı (clean yok!)
mvn test -Dtest=Test2  # 5 test

# Rapor: 15 test (10 + 5) - Karışık! ❌
```

#### 3. Manuel target/allure-results silmek yerine clean kullanmamak
```bash
# YANLIŞ!
rm -rf target/allure-results
mvn test

# DOĞRU!
mvn clean test
```

---

## 🎯 Önerilen Kullanım Şekilleri

### Lokal Geliştirme (Dev Ortamı)
```bash
# Çalışırken - hızlı test
mvn test -Dtest=MyTest

# Rapor almak için - temiz başla
mvn clean test
mvn allure:serve
```

### CI/CD Pipeline (Otomasyon)
```bash
# HER ZAMAN clean kullan!
mvn clean test
mvn allure:report

# Raporu yayınla
mvn allure:serve  # veya HTML export
```

### Regression Test Suite
```bash
# Haftalık tam test
mvn clean test  # Tüm testler

# Allure raporu oluştur
mvn allure:report

# Raporu stakeholder'lara gönder
```

---

## 🔍 Allure Results Klasör Yapısı

```
target/allure-results/
├── <uuid>-result.json           # Her test için 1 adet
├── <uuid>-container.json         # Test suite bilgileri
├── <uuid>-attachment.txt         # Attachment'lar
├── <uuid>-attachment.html        # Request/Response HTML
└── history/                      # Test geçmişi (trend için)
    └── history.json
```

**Her test çalıştığında:**
- Yeni UUID ile dosyalar oluşur
- `clean` yapılmazsa eski dosyalar kalır
- `clean` yapılırsa tüm klasör silinir

---

## 📈 Test Geçmişi (History)

Allure, test geçmişini de saklar:

```bash
# İlk çalıştırma
mvn clean test
mvn allure:report  # history/ klasörü oluşur

# İkinci çalıştırma
mvn clean test
mvn allure:report  # Önceki history ile karşılaştırır

# Trend grafiği gösterir:
# - Test sayısı değişimi
# - Pass/Fail oranı
# - Süre değişimi
```

**Önemli:** History'yi korumak için `allure:report` çalıştırın!

---

## 🎬 Pratik Örnekler

### Örnek 1: Tek Test Debug
```bash
# Debug yaparken - hızlı
mvn test -Dtest=MyTest#specificMethod

# Rapor gerekli mi? Önceki sonuçlarla birlikte:
mvn allure:serve  # Tüm önceki testler + bu test

# Sadece bu test:
mvn clean test -Dtest=MyTest#specificMethod
mvn allure:serve
```

### Örnek 2: Farklı Test Suite'leri
```bash
# Smoke tests
mvn clean test -Dtest=*SmokeTest
mvn allure:report -o target/allure-smoke

# Regression tests
mvn clean test -Dtest=*RegressionTest
mvn allure:report -o target/allure-regression

# Ayrı raporlar!
```

### Örnek 3: Parametreli Test + Normal Test
```bash
# İlk parametreli test (10 case)
mvn test -Dtest=UserApiTest#should_create_users_with_different_data

# Sonra normal test (clean YOK!)
mvn test -Dtest=UserApiTest#should_get_user

# Rapor: 11 test (10 parametreli + 1 normal) ✅
mvn allure:serve
```

---

## 🎯 Özet

| Sorunuz | Cevap |
|---------|-------|
| **İlk 70 test, sonra 1 test çalıştırdım. Raporda ne görürüm?** | `mvn test` → 71 test (70+1) <br> `mvn clean test` → 1 test |
| **Otomatik günceller mi?** | Evet, `mvn test` ESKİLERİ KORUR, yenileri ekler |
| **Üstüne yazar mı?** | `mvn clean test` → Evet, eskiler silinir |
| **Hangi komutu kullanmalıyım?** | **Lokal:** `mvn test` (hızlı) <br> **CI/CD:** `mvn clean test` (temiz) |
| **Eski sonuçlardan kurtulmak için?** | `mvn clean test` veya `rm -rf target/allure-results` |

---

## ✅ En İyi Yaklaşım

### Günlük Kullanım
```bash
# Her sabah temiz başla
mvn clean test

# Gün içinde hızlı testler
mvn test -Dtest=...

# Gün sonu - toplu rapor
mvn clean test
mvn allure:serve
```

### CI/CD
```bash
# HER ZAMAN clean kullan!
mvn clean test
mvn allure:report
```

---

**🎉 Sonuç:** Allure çok akıllı - eski sonuçları koruyabilir veya silebilir. `clean` kullanımınıza bağlı! 🚀

