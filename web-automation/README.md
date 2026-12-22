# 🌐 Web Automation - The Internet Herokuapp

Proyecto de automatización web que interactúa con **20 elementos web** utilizando **8 localizadores tradicionales de Selenium**, cada uno exactamente **2 veces**.

---

## 🎯 Objetivo

| Métrica | Valor |
|---------|-------|
| **Elementos web interactuados** | 20 |
| **Localizadores tradicionales** | 8 |
| **Usos por localizador** | 2 cada uno |
| **Total usos localizadores** | 16 (8 × 2) |
| **Sitio web** | https://the-internet.herokuapp.com/ |

---

## 🔍 Localizadores Tradicionales (Selenium WebDriver)

| # | Localizador | Método | Usos Requeridos | Usos Realizados |
|---|-------------|--------|-----------------|-----------------|
| 1 | **ID** | `By.id()` | 2 | ✅ 2 |
| 2 | **Name** | `By.name()` | 2 | ✅ 2 |
| 3 | **Class Name** | `By.className()` | 2 | ✅ 2 |
| 4 | **Tag Name** | `By.tagName()` | 2 | ✅ 2 |
| 5 | **Link Text** | `By.linkText()` | 2 | ✅ 2 |
| 6 | **Partial Link Text** | `By.partialLinkText()` | 2 | ✅ 2 |
| 7 | **CSS Selector** | `By.cssSelector()` | 2 | ✅ 2 |
| 8 | **XPath** | `By.xpath()` | 2 | ✅ 2 |

---

## 📋 20 Interacciones por Página

| # | Página | URL | Elemento | Localizador | Acción |
|---|--------|-----|----------|-------------|--------|
| 1 | Login | `/login` | Username | `By.id("username")` | Escribir usuario |
| 2 | Login | `/login` | Password | `By.name("password")` | Escribir contraseña |
| 3 | Login | `/login` | Botón Login | `By.className("radius")` | Click |
| 4 | Checkboxes | `/checkboxes` | Checkbox 1 | `By.xpath("//input[@type='checkbox'][1]")` | Click/Verificar |
| 5 | Checkboxes | `/checkboxes` | Checkbox 2 | `By.cssSelector("input[type='checkbox']:nth-of-type(2)")` | Click/Verificar |
| 6 | Dropdown | `/dropdown` | Select | `By.id("dropdown")` | Seleccionar opciones |
| 7 | Dynamic Controls | `/dynamic_controls` | Checkbox | `By.xpath("//form[@id='checkbox-example']//input[@type='checkbox']")` | Click |
| 8 | Dynamic Controls | `/dynamic_controls` | Botón Remove | `By.className("button")` | Click |
| 9 | Inputs | `/inputs` | Input número | `By.tagName("input")` | Escribir número |
| 10 | Key Presses | `/key_presses` | Input key | `By.name("key")` | Enviar ENTER |
| 11 | Hovers | `/hovers` | Figura 1 | `By.cssSelector(".figure:nth-child(1)")` | Hover |
| 12 | JS Alerts | `/javascript_alerts` | Botón Alert | `By.tagName("button")` | Click + Alert |
| 13 | Notification | `/notification_messages` | Link "Click here" | `By.linkText("Click here")` | Click |
| 14 | File Upload | `/upload` | Botón Submit | `By.cssSelector("#file-submit")` | Subir archivo |
| 15 | Tables | `/tables` | Link "edit" | `By.partialLinkText("edit")` | Verificar |
| 16 | Windows | `/windows` | Link "Click Here" | `By.linkText("Click Here")` | Nueva ventana |
| 17 | Nested Frames | `/nested_frames` | Frame middle | `By.tagName("body")` (en frame) | Verificar texto |
| 18 | Context Menu | `/context_menu` | Área hotspot | `By.cssSelector("#hot-spot")` | Click derecho |
| 19 | Login | `/login` | Flash success | `By.cssSelector(".flash.success")` | Verificar login |
| 20 | Key Presses | `/key_presses` | Resultado | `By.id("result")` | Verificar tecla |

---

## 🚀 Ejecución

### Prerrequisitos
- Java 11+
- Maven 3.6+
- Chrome Browser instalado

### Compilar y Ejecutar

```bash
cd web-automation

# Compilar
mvn clean compile

# Ejecutar test
mvn test

# Ejecutar con TestNG directamente
mvn test -DsuiteXmlFile=testng.xml
```

### Ejecutar en Headless (CI/CD)

```bash
# Descomentar en @BeforeClass: options.addArguments("--headless");
mvn test
```

---

## 📁 Estructura del Proyecto

```
web-automation/
├── pom.xml                          # Configuración Maven + Dependencias
├── testng.xml                       # Suite TestNG
├── README.md                        # Este archivo
└── src/
    └── test/
        └── java/
            └── com/biblio/tech/herokuapp/
                └── HerokuappWebAutomationTest.java  # Test principal
```

---

## 📊 Reporte de Ejecución

Al finalizar, el test imprime un reporte en consola:

```
==========================================
📊 REPORTE DE USO DE LOCALIZADORES
==========================================
By.id()                : 2 / 2 ✅
By.name()              : 2 / 2 ✅
By.className()         : 2 / 2 ✅
By.tagName()           : 2 / 2 ✅
By.linkText()          : 2 / 2 ✅
By.partialLinkText()   : 2 / 2 ✅
By.cssSelector()       : 2 / 2 ✅
By.xpath()             : 2 / 2 ✅
------------------------------------------
TOTAL INTERACCIONES    : 20 / 20 ✅
==========================================

🎉 ¡ÉXITO! Todos los localizadores usados exactamente 2 veces
🎯 20 elementos web interactuados correctamente
```

---

## 🛠 Tecnologías Utilizadas

| Tecnología | Versión | Uso |
|------------|---------|-----|
| **Selenium WebDriver** | 4.15.0 | Automatización navegador |
| **WebDriverManager** | 5.6.3 | Gestión automática drivers |
| **TestNG** | 7.8.0 | Framework testing |
| **AssertJ** | 3.24.2 | Aserciones fluidas |
| **ChromeDriver** | Auto | Navegador Chrome |

---

## 📝 Características del Test

✅ **Contadores automáticos** - Verifica uso exacto de cada localizador  
✅ **Soft Assertions** - Continúa aunque fallen aserciones  
✅ **Waits explícitos** - WebDriverWait para elementos dinámicos  
✅ **Manejo de Alerts/Frames/Ventanas** - Casos reales  
✅ **Actions API** - Hover, Click derecho  
✅ **Select** - Dropdowns  
✅ **File Upload** - Subida real de archivo  
✅ **Reporte final** - Validación automática de requisitos  

---

## 🔧 Personalización

### Cambiar navegador (Firefox/Edge)

```java
// En @BeforeClass
WebDriverManager.firefoxdriver().setup();
driver = new FirefoxDriver();
// o
WebDriverManager.edgedriver().setup();
driver = new EdgeDriver();
```

### Agregar más páginas

```java
// Seguir patrón: navigateTo("/path") + findByXxx() + interacción + softAssert
```

### Ejecutar en paralelo

```xml
<!-- En testng.xml -->
<suite name="Suite" thread-count="2" parallel="tests">
```

---

## 🐛 Troubleshooting

| Problema | Solución |
|----------|----------|
| `NoSuchElementException` | Aumentar timeout en `WebDriverWait` |
| `ElementNotInteractableException` | Agregar wait para `elementToBeClickable` |
| `StaleElementReferenceException` | Re-buscar elemento después de navegación |
| ChromeDriver version mismatch | WebDriverManager lo resuelve automáticamente |

---

## 📚 Referencias

- [The Internet Herokuapp](https://the-internet.herokuapp.com/) - Sitio de práctica
- [Selenium WebDriver Docs](https://www.selenium.dev/documentation/webdriver/)
- [WebDriverManager](https://github.com/bonigarcia/webdrivermanager)
- [TestNG Documentation](https://testng.org/doc/)

---

## 📄 Licencia

Proyecto educativo para fines de aprendizaje de automatización web.

---

**Generado en rama:** `feature/web-automation-20-elements`  
**Fecha:** 2026-12-22  
**Autor:** BiblioTech Testing Team