# Insider One – UI Test Automation

Java 17 + Selenium + TestNG projesi. **Page Object Model (POM)** kullanır; BDD yok.  
Tarayıcı parametrik (Chrome / Firefox), testng.xml ile seçilir. Hata durumunda ekran görüntüsü alınır.

## Gereksinimler

- **JDK 17**
- **Maven 3.6+**
- **Chrome** (varsayılan). İsteğe bağlı: **Firefox** (Firefox testleri için)

## Proje yapısı

```
src/
├── main/java/com/osmankarabakla/automation/
│   ├── config/       ConfigReader
│   ├── pages/        BasePage, HomePage, QACareersPage, LeverPage
│   └── utils/        BrowserType, DriverFactory, WaitUtils, ScreenshotUtils
└── test/
    ├── java/com/osmankarabakla/automation/
    │   ├── base/      BaseTest (screenshot on failure, Allure)
    │   └── tests/     InsiderScenarioTest
    └── resources/     config.properties
```

## Test senaryosu (4 adım)

1. **Ana sayfa:** https://insiderone.com/ açılır; sayfa açıldığı ve ana blokların yüklendiği kontrol edilir.
2. **QA kariyer sayfası:** https://insiderone.com/careers/quality-assurance/ açılır; “See all QA jobs” tıklanır; Location: **Istanbul, Turkey**, Department: **Quality Assurance** filtrelenir; ilan listesinin varlığı kontrol edilir.
3. **İlan içerikleri:** Tüm ilanlarda Position’da “Quality Assurance”, Department’ta “Quality Assurance”, Location’da “Istanbul, Turkey” geçtiği doğrulanır.
4. **View Role:** “View Role” tıklanır; Lever başvuru sayfasına yönlendirildiği kontrol edilir.

## Çalıştırma

- **Chrome ile (varsayılan):**  
  `mvn test`

- **Sadece Chrome (alternatif suite):**  
  `mvn test -Dsurefire.suiteXmlFiles=testng-chrome.xml`

- **Chrome + Firefox:**  
  `testng.xml` içinde Firefox test bloğunun yorumunu kaldırın veya:  
  `mvn test -Dsurefire.suiteXmlFiles=testng-chrome-firefox.xml`

- **Allure raporu:**  
  `mvn allure:serve`  
  (Önce en az bir kez `mvn test` çalıştırılmış olmalı.)

## Konfigürasyon

- **src/test/resources/config.properties**  
  - URL’ler, varsayılan tarayıcı, timeout.  
  - Site “Istanbul, Turkiye” kullanıyorsa:  
    `filter.location.istanbul=Istanbul, Turkiye`

- **Tarayıcı seçimi:**  
  `testng.xml` (veya kullandığınız suite) içindeki `<parameter name="browser" value="chrome"/>` / `value="firefox"` ile değiştirilir.

## Hata durumunda ekran görüntüsü

- **Dosya:** Proje kökünde `screenshots/` klasörüne kaydedilir.  
- **Allure:** Rapor içinde “Screenshot on failure” eki olarak görünür.

## Bağımlılıklar (güncel)

- Selenium 4.26.0  
- TestNG 7.10.2  
- WebDriverManager 5.8.0  
- Allure TestNG 2.29.0  
- AssertJ 3.26.3  
- Commons IO 2.17.0  

Site yapısı değişirse `QACareersPage` ve gerekirse `HomePage` içindeki locator’lar (id, css, xpath) güncellenmelidir.
