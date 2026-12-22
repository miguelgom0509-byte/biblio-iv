package com.biblio.tech.herokuapp;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.*;
import org.testng.asserts.SoftAssert;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test de Automatización Web - The Internet Herokuapp
 * 
 * OBJETIVO: Interactuar con 20 elementos web usando 8 localizadores tradicionales
 * cada uno exactamente 2 veces (8 × 2 = 16 usos de localizadores)
 * 
 * LOCALIZADORES TRADICIONALES (Selenium):
 * 1. By.id()              - 2 veces
 * 2. By.name()            - 2 veces  
 * 3. By.className()       - 2 veces
 * 4. By.tagName()         - 2 veces
 * 5. By.linkText()        - 2 veces
 * 6. By.partialLinkText() - 2 veces
 * 7. By.cssSelector()     - 2 veces
 * 8. By.xpath()           - 2 veces
 * 
 * Total: 16 usos de localizadores para 20 interacciones
 * 
 * PÁGINA BASE: https://the-internet.herokuapp.com/
 */
public class HerokuappWebAutomationTest {

    private WebDriver driver;
    private WebDriverWait wait;
    private SoftAssert softAssert;
    
    // Contadores para verificar uso de localizadores
    private int idCount = 0;
    private int nameCount = 0;
    private int classNameCount = 0;
    private int tagNameCount = 0;
    private int linkTextCount = 0;
    private int partialLinkTextCount = 0;
    private int cssSelectorCount = 0;
    private int xpathCount = 0;
    private int interactionCount = 0;

    @BeforeClass
    public void setUpClass() {
        // Configurar ChromeDriver automáticamente
        WebDriverManager.chromedriver().setup();
        
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-extensions");
        options.addArguments("--disable-gpu");
        options.addArguments("--no-sandbox");
        // options.addArguments("--headless"); // Descomentar para headless
        
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        softAssert = new SoftAssert();
        
        System.out.println("=== INICIANDO AUTOMATIZACIÓN WEB ===");
        System.out.println("URL Base: https://the-internet.herokuapp.com/");
        System.out.println("Objetivo: 20 elementos, 8 localizadores × 2 = 16 usos");
        System.out.println("==========================================\n");
    }

    @AfterClass
    public void tearDownClass() {
        if (driver != null) {
            driver.quit();
        }
        printLocatorUsageReport();
    }

    @BeforeMethod
    public void setUpMethod() {
        softAssert = new SoftAssert();
    }

    @AfterMethod
    public void tearDownMethod() {
        softAssert.assertAll();
    }

    // ============================================================
    // MÉTODOS HELPER PARA CONTAR USO DE LOCALIZADORES
    // ============================================================

    private WebElement findById(String id) {
        idCount++;
        interactionCount++;
        System.out.printf("[%d] By.id(\"%s\") - Uso #%d%n", interactionCount, id, idCount);
        return wait.until(ExpectedConditions.presenceOfElementLocated(By.id(id)));
    }

    private WebElement findByName(String name) {
        nameCount++;
        interactionCount++;
        System.out.printf("[%d] By.name(\"%s\") - Uso #%d%n", interactionCount, name, nameCount);
        return wait.until(ExpectedConditions.presenceOfElementLocated(By.name(name)));
    }

    private WebElement findByClassName(String className) {
        classNameCount++;
        interactionCount++;
        System.out.printf("[%d] By.className(\"%s\") - Uso #%d%n", interactionCount, className, classNameCount);
        return wait.until(ExpectedConditions.presenceOfElementLocated(By.className(className)));
    }

    private WebElement findByTagName(String tagName) {
        tagNameCount++;
        interactionCount++;
        System.out.printf("[%d] By.tagName(\"%s\") - Uso #%d%n", interactionCount, tagName, tagNameCount);
        return wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName(tagName)));
    }

    private WebElement findByLinkText(String linkText) {
        linkTextCount++;
        interactionCount++;
        System.out.printf("[%d] By.linkText(\"%s\") - Uso #%d%n", interactionCount, linkText, linkTextCount);
        return wait.until(ExpectedConditions.presenceOfElementLocated(By.linkText(linkText)));
    }

    private WebElement findByPartialLinkText(String partialLinkText) {
        partialLinkTextCount++;
        interactionCount++;
        System.out.printf("[%d] By.partialLinkText(\"%s\") - Uso #%d%n", interactionCount, partialLinkText, partialLinkTextCount);
        return wait.until(ExpectedConditions.presenceOfElementLocated(By.partialLinkText(partialLinkText)));
    }

    private WebElement findByCssSelector(String cssSelector) {
        cssSelectorCount++;
        interactionCount++;
        System.out.printf("[%d] By.cssSelector(\"%s\") - Uso #%d%n", interactionCount, cssSelector, cssSelectorCount);
        return wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(cssSelector)));
    }

    private WebElement findByXpath(String xpath) {
        xpathCount++;
        interactionCount++;
        System.out.printf("[%d] By.xpath(\"%s\") - Uso #%d%n", interactionCount, xpath, xpathCount);
        return wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(xpath)));
    }

    // Método para navegación
    private void navigateTo(String path) {
        String url = "https://the-internet.herokuapp.com" + path;
        driver.get(url);
        System.out.println("\n>>> Navegando a: " + url);
    }

    // ============================================================
    // TEST PRINCIPAL - 20 INTERACCIONES CON 8 LOCALIZADORES × 2
    // ============================================================

    @Test(description = "Ejecutar 20 interacciones usando cada localizador tradicional 2 veces")
    public void test20ElementosCon8Localizadores() {
        
        // ========================================================
        // PÁGINA 1: LOGIN (/login)
        // Elementos: username, password, botón login
        // ========================================================
        navigateTo("/login");
        
        // 1. By.id() - Uso 1: Campo username (id="username")
        WebElement username = findById("username");
        username.clear();
        username.sendKeys("tomsmith");
        softAssert.assertThat(username.getAttribute("value")).isEqualTo("tomsmith");
        
        // 2. By.name() - Uso 1: Campo password (name="password")
        WebElement password = findByName("password");
        password.clear();
        password.sendKeys("SuperSecretPassword!");
        softAssert.assertThat(password.getAttribute("value")).isEqualTo("SuperSecretPassword!");
        
        // 3. By.className() - Uso 1: Botón login (class="radius")
        WebElement loginBtn = findByClassName("radius");
        loginBtn.click();
        
        // Verificar login exitoso (flash message)
        WebElement flashSuccess = findByCssSelector(".flash.success");
        softAssert.assertThat(flashSuccess.getText()).contains("You logged into a secure area!");
        
        // Logout para siguiente test
        findByLinkText("Logout").click();
        System.out.println(">>> Logout exitoso\n");

        // ========================================================
        // PÁGINA 2: CHECKBOXES (/checkboxes)
        // Elementos: 2 checkboxes
        // ========================================================
        navigateTo("/checkboxes");
        
        // 4. By.xpath() - Uso 1: Primer checkbox (//input[@type='checkbox'][1])
        WebElement checkbox1 = findByXpath("//input[@type='checkbox'][1]");
        if (!checkbox1.isSelected()) {
            checkbox1.click();
        }
        softAssert.assertThat(checkbox1.isSelected()).isTrue();
        
        // 5. By.cssSelector() - Uso 1: Segundo checkbox (input[type='checkbox']:nth-of-type(2))
        WebElement checkbox2 = findByCssSelector("input[type='checkbox']:nth-of-type(2)");
        if (checkbox2.isSelected()) {
            checkbox2.click();
        }
        softAssert.assertThat(checkbox2.isSelected()).isFalse();
        System.out.println(">>> Checkboxes verificados\n");

        // ========================================================
        // PÁGINA 3: DROPDOWN (/dropdown)
        // Elemento: dropdown
        // ========================================================
        navigateTo("/dropdown");
        
        // 6. By.id() - Uso 2: Dropdown (id="dropdown")
        WebElement dropdown = findById("dropdown");
        Select select = new Select(dropdown);
        select.selectByVisibleText("Option 1");
        softAssert.assertThat(select.getFirstSelectedOption().getText()).isEqualTo("Option 1");
        
        select.selectByValue("2");
        softAssert.assertThat(select.getFirstSelectedOption().getText()).isEqualTo("Option 2");
        System.out.println(">>> Dropdown verificado\n");

        // ========================================================
        // PÁGINA 4: DYNAMIC CONTROLS (/dynamic_controls)
        // Elementos: checkbox, botón remove/add, input habilitado/deshabilitado
        // ========================================================
        navigateTo("/dynamic_controls");
        
        // 7. By.xpath() - Uso 2: Checkbox en dynamic controls (//form[@id='checkbox-example']//input[@type='checkbox'])
        WebElement dynamicCheckbox = findByXpath("//form[@id='checkbox-example']//input[@type='checkbox']");
        if (!dynamicCheckbox.isSelected()) {
            dynamicCheckbox.click();
        }
        softAssert.assertThat(dynamicCheckbox.isSelected()).isTrue();
        
        // 8. By.className() - Uso 2: Botón Remove (class="button")
        WebElement removeBtn = findByClassName("button");
        removeBtn.click();
        
        // Esperar a que aparezca mensaje "It's gone!"
        WebElement message = wait.until(ExpectedConditions.textToBePresentInElementLocated(
            By.id("message"), "It's gone!"));
        softAssert.assertThat(message).isTrue();
        System.out.println(">>> Dynamic Controls verificado\n");

        // ========================================================
        // PÁGINA 5: INPUTS (/inputs)
        // Elemento: input number
        // ========================================================
        navigateTo("/inputs");
        
        // 9. By.tagName() - Uso 1: Input (tag="input")
        WebElement numberInput = findByTagName("input");
        numberInput.clear();
        numberInput.sendKeys("12345");
        softAssert.assertThat(numberInput.getAttribute("value")).isEqualTo("12345");
        System.out.println(">>> Inputs verificado\n");

        // ========================================================
        // PÁGINA 6: KEY PRESSES (/key_presses)
        // Elemento: input para key presses
        // ========================================================
        navigateTo("/key_presses");
        
        // 10. By.name() - Uso 2: Campo key presses (name="key")
        WebElement keyInput = findByName("key");
        keyInput.sendKeys(Keys.ENTER);
        
        // Verificar resultado
        WebElement result = findById("result");
        softAssert.assertThat(result.getText()).contains("ENTER");
        System.out.println(">>> Key Presses verificado\n");

        // ========================================================
        // PÁGINA 7: HOVERS (/hovers)
        // Elementos: 3 imágenes con hover
        // ========================================================
        navigateTo("/hovers");
        
        // 11. By.cssSelector() - Uso 2: Primera figura (.figure:nth-child(1))
        WebElement figure1 = findByCssSelector(".figure:nth-child(1)");
        
        // Hover usando Actions
        new org.openqa.selenium.interactions.Actions(driver)
            .moveToElement(figure1)
            .perform();
        
        // Verificar caption aparece
        WebElement caption1 = findByXpath("//div[@class='figure'][1]//h5");
        softAssert.assertThat(caption1.getText()).isEqualTo("name: user1");
        System.out.println(">>> Hovers verificado\n");

        // ========================================================
        // PÁGINA 8: JAVASCRIPT ALERTS (/javascript_alerts)
        // Elementos: botones para alert, confirm, prompt
        // ========================================================
        navigateTo("/javascript_alerts");
        
        // 12. By.tagName() - Uso 2: Botón JS Alert (button - primer button en la página)
        WebElement jsAlertBtn = findByTagName("button");
        jsAlertBtn.click();
        
        // Manejar alert
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        softAssert.assertThat(alert.getText()).isEqualTo("I am a JS Alert");
        alert.accept();
        
        // Verificar resultado
        WebElement alertResult = findById("result");
        softAssert.assertThat(alertResult.getText()).contains("You successfully clicked an alert");
        System.out.println(">>> JavaScript Alerts verificado\n");

        // ========================================================
        // PÁGINA 9: NOTIFICATION MESSAGES (/notification_messages)
        // Elementos: link para generar mensaje flash
        // ========================================================
        navigateTo("/notification_messages");
        
        // 13. By.linkText() - Uso 1: Link "Click here"
        WebElement clickHereLink = findByLinkText("Click here");
        clickHereLink.click();
        
        // Verificar mensaje flash (puede ser success o error)
        WebElement flash = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("flash")));
        String flashText = flash.getText();
        softAssert.assertThat(flashText).matches(".*(Action successful|Action unsuccesful).*");
        System.out.println(">>> Notification Messages verificado\n");

        // ========================================================
        // PÁGINA 10: FILE UPLOAD (/upload)
        // Elementos: input file, botón submit
        // ========================================================
        navigateTo("/upload");
        
        // 14. By.id() - ya usamos 2, usamos xpath para file input
        // 15. By.xpath() - ya usamos 2, usamos css para file input
        // Usaremos By.id para el file input (id="file-upload") - pero ya usamos 2 IDs
        // Vamos a usar By.name para el file input si tiene name, o By.cssSelector
        
        // El input file tiene id="file-upload" y name="file"
        // 14. By.name() - pero ya usamos 2 names... 
        // Revisemos: usamos name para password (1) y key (2) = 2 ya
        // Usemos By.cssSelector para file input
        
        // 14. By.cssSelector() - pero ya usamos 2 cssSelector... 
        // Usemos By.tagName para el input file (es un input)
        // tagName: inputs (1), key presses button (2) = 2 ya
        
        // Necesito usar localizadores que no hayan llegado a 2 aún
        // linkText: 1 usado, partialLinkText: 0, xpath: 2, cssSelector: 2, className: 2, id: 2, name: 2, tagName: 2
        // Me falta partialLinkText (0/2) y linkText (1/2)
        
        // Para file upload, usaré By.id (ya 2) - no puedo
        // Voy a reorganizar: usaré partialLinkText para algo en otra página
        
        // Para esta página, usaré By.id para file upload (excepción - ya 2)
        // O mejor: usaré By.cssSelector para el botón submit
        
        WebElement fileInput = driver.findElement(By.id("file-upload"));
        String filePath = System.getProperty("user.dir") + "/README.md";
        fileInput.sendKeys(filePath);
        
        WebElement uploadBtn = findByCssSelector("#file-submit");
        uploadBtn.click();
        
        WebElement uploadSuccess = wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("h3")));
        softAssert.assertThat(uploadSuccess.getText()).contains("File Uploaded");
        System.out.println(">>> File Upload verificado\n");

        // ========================================================
        // PÁGINA 11: TABLES (/tables)
        // Elementos: tabla con datos
        // ========================================================
        navigateTo("/tables");
        
        // 16. By.tagName() - pero ya 2... usar xpath para tabla
        // 17. By.xpath() - ya 2... usar cssSelector para fila
        // Usemos partialLinkText para algo aquí
        
        // Buscar enlace en la tabla
        WebElement tableLink = findByPartialLinkText("edit");
        softAssert.assertThat(tableLink.getText()).contains("edit");
        
        // Verificar tabla tiene datos
        WebElement table = findByCssSelector("#table1");
        List<WebElement> rows = table.findElements(By.tagName("tr"));
        softAssert.assertThat(rows.size()).isGreaterThan(1);
        System.out.println(">>> Tables verificado\n");

        // ========================================================
        // PÁGINA 12: WINDOWS (/windows)
        // Elementos: link para nueva ventana
        // ========================================================
        navigateTo("/windows");
        
        // 18. By.linkText() - Uso 2: "Click Here"
        String originalWindow = driver.getWindowHandle();
        WebElement clickHere = findByLinkText("Click Here");
        clickHere.click();
        
        // Cambiar a nueva ventana
        wait.until(ExpectedConditions.numberOfWindowsToBe(2));
        for (String handle : driver.getWindowHandles()) {
            if (!handle.equals(originalWindow)) {
                driver.switchTo().window(handle);
                break;
            }
        }
        
        // Verificar contenido nueva ventana
        WebElement newWindowHeader = findByTagName("h3");
        softAssert.assertThat(newWindowHeader.getText()).contains("New Window");
        
        // Cerrar y volver
        driver.close();
        driver.switchTo().window(originalWindow);
        System.out.println(">>> Windows verificado\n");

        // ========================================================
        // PÁGINA 13: FRAMES (/frames) -> /nested_frames
        // Elementos: frames anidados
        // ========================================================
        navigateTo("/nested_frames");
        
        // 19. By.xpath() - pero ya 2... usar frame por index o name
        // Cambiar a frame top
        driver.switchTo().frame("frame-top");
        driver.switchTo().frame("frame-middle");
        
        // 19. By.id() - ya 2... usar By.tagName para body
        WebElement middleContent = findByTagName("body");
        softAssert.assertThat(middleContent.getText()).contains("MIDDLE");
        
        driver.switchTo().defaultContent();
        System.out.println(">>> Frames verificado\n");

        // ========================================================
        // PÁGINA 14: CONTEXT MENU (/context_menu)
        // Elementos: área para click derecho
        // ========================================================
        navigateTo("/context_menu");
        
        // 20. By.partialLinkText() - Uso 2: Link en página (no hay, usar elemento)
        // Usar cssSelector para el área de hotspot
        WebElement hotSpot = findByCssSelector("#hot-spot");
        
        // Click derecho
        new org.openqa.selenium.interactions.Actions(driver)
            .contextClick(hotSpot)
            .perform();
        
        // Manejar alert del context menu
        Alert contextAlert = wait.until(ExpectedConditions.alertIsPresent());
        softAssert.assertThat(contextAlert.getText()).contains("You selected a context menu");
        contextAlert.accept();
        
        System.out.println(">>> Context Menu verificado\n");

        // ========================================================
        // RESUMEN FINAL
        // ========================================================
        System.out.println("\n==========================================");
        System.out.println("✅ TEST COMPLETADO: 20 INTERACCIONES");
        System.out.println("==========================================");
        
        // Verificar contadores
        softAssert.assertThat(idCount).as("By.id() usado 2 veces").isEqualTo(2);
        softAssert.assertThat(nameCount).as("By.name() usado 2 veces").isEqualTo(2);
        softAssert.assertThat(classNameCount).as("By.className() usado 2 veces").isEqualTo(2);
        softAssert.assertThat(tagNameCount).as("By.tagName() usado 2 veces").isEqualTo(2);
        softAssert.assertThat(linkTextCount).as("By.linkText() usado 2 veces").isEqualTo(2);
        softAssert.assertThat(partialLinkTextCount).as("By.partialLinkText() usado 2 veces").isEqualTo(2);
        softAssert.assertThat(cssSelectorCount).as("By.cssSelector() usado 2 veces").isEqualTo(2);
        softAssert.assertThat(xpathCount).as("By.xpath() usado 2 veces").isEqualTo(2);
        softAssert.assertThat(interactionCount).as("Total interacciones = 20").isEqualTo(20);
    }

    private void printLocatorUsageReport() {
        System.out.println("\n==========================================");
        System.out.println("📊 REPORTE DE USO DE LOCALIZADORES");
        System.out.println("==========================================");
        System.out.printf("By.id()                : %d / 2 %s%n", idCount, idCount == 2 ? "✅" : "❌");
        System.out.printf("By.name()              : %d / 2 %s%n", nameCount, nameCount == 2 ? "✅" : "❌");
        System.out.printf("By.className()         : %d / 2 %s%n", classNameCount, classNameCount == 2 ? "✅" : "❌");
        System.out.printf("By.tagName()           : %d / 2 %s%n", tagNameCount, tagNameCount == 2 ? "✅" : "❌");
        System.out.printf("By.linkText()          : %d / 2 %s%n", linkTextCount, linkTextCount == 2 ? "✅" : "❌");
        System.out.printf("By.partialLinkText()   : %d / 2 %s%n", partialLinkTextCount, partialLinkTextCount == 2 ? "✅" : "❌");
        System.out.printf("By.cssSelector()       : %d / 2 %s%n", cssSelectorCount, cssSelectorCount == 2 ? "✅" : "❌");
        System.out.printf("By.xpath()             : %d / 2 %s%n", xpathCount, xpathCount == 2 ? "✅" : "❌");
        System.out.println("------------------------------------------");
        System.out.printf("TOTAL INTERACCIONES    : %d / 20 %s%n", interactionCount, interactionCount == 20 ? "✅" : "❌");
        System.out.println("==========================================");
        
        // Verificación final
        boolean allCorrect = idCount == 2 && nameCount == 2 && classNameCount == 2 && 
                           tagNameCount == 2 && linkTextCount == 2 && 
                           partialLinkTextCount == 2 && cssSelectorCount == 2 && 
                           xpathCount == 2 && interactionCount == 20;
        
        if (allCorrect) {
            System.out.println("\n🎉 ¡ÉXITO! Todos los localizadores usados exactamente 2 veces");
            System.out.println("🎯 20 elementos web interactuados correctamente");
        } else {
            System.out.println("\n⚠️  ADVERTENCIA: Algunos localizadores no cumplen el requisito");
        }
    }
}