# TAPF-PC03 - Caso Práctico: BiblioTech

## Práctica Calificada - Testing y Automatización de Pruebas Funcionales

---

## Caso Práctico: BIBLIOTECH

El sistema BiblioTech permite realizar préstamos de libros a estudiantes.

### Reglas de Negocio para Autorizar Préstamo
1. ✅ El estudiante debe **existir**
2. ✅ El estudiante debe estar **ACTIVO**
3. ✅ No debe tener **3 o más préstamos activos**
4. ✅ Debe existir **al menos un ejemplar disponible** (stock > 0)
5. ✅ Si todas se cumplen → **Préstamo AUTORIZADO**

---

## Implementación Spring Boot

### Proyecto Base
- **Framework**: Spring Boot 3.x
- **Java**: 21
- **Build**: Maven
- **Testing**: JUnit 5 + Mockito

### Estructura
```
src/main/java/pe/edu/iesptecnojuliaca/biblio/
├── model/
│   ├── Estudiante.java
│   └── Libro.java
├── repository/
│   ├── EstudianteRepository.java
│   └── LibroRepository.java
├── service/
│   ├── PrestamoService.java        ← REGLA DE NEGOCIO
│   └── LibroService.java
├── controller/
│   ├── PrestamoController.java     ← ENDPOINT /api/prestamos/evaluar
│   └── LibroController.java        ← CRUD /api/libros
└── BiblioApplication.java
```

### PrestamoService - Regla de Negocio
```java
@Service
public class PrestamoService {

    private final EstudianteRepository estudianteRepository;

    public PrestamoService(EstudianteRepository estudianteRepository) {
        this.estudianteRepository = estudianteRepository;
    }

    // Método original - Lógica pura (tests unitarios)
    public boolean puedePrestar(int stock, boolean lectorActivo, int prestamosActivos) {
        if (stock <= 0) {
            return false;                    // Decisión 1: Stock
        }
        if (!lectorActivo) {
            return false;                    // Decisión 2: Lector activo
        }
        if (prestamosActivos >= 3) {
            return false;                    // Decisión 3: Límite préstamos
        }
        return true;                         // Todas pasan
    }

    // Nuevo método - Valida existencia en BD
    public boolean evaluarPrestamoPorId(Long idEstudiante, int stock, int prestamosActivos) {
        Optional<Estudiante> estudianteOpt = estudianteRepository.buscarPorId(idEstudiante);
        
        if (estudianteOpt.isEmpty()) {
            System.out.println("El estudiante con ID " + idEstudiante + " no existe.");
            return false;
        }
        
        Estudiante estudiante = estudianteOpt.get();
        return puedePrestar(stock, estudiante.isActivo(), prestamosActivos);
    }
}
```

---

## Análisis Antes de Programar Pruebas

### Método a Analizar: `puedePrestar()`

#### a. ¿Cuántas decisiones existen?
**3 decisiones** (3 estructuras `if`):
1. `if (stock <= 0)`
2. `if (!lectorActivo)`
3. `if (prestamosActivos >= 3)`

#### b. Complejidad Ciclomática V(G)
```
V(G) = número de decisiones + 1
V(G) = 3 + 1
V(G) = 4
```

#### c. ¿Cuántos caminos independientes deberían probarse?
**4 caminos independientes** (igual a V(G))

#### d. Grafo de Flujo
```
         ┌─────────────┐
         │   INICIO    │
         └──────┬──────┘
                │
                ▼
         ┌─────────────┐
         │ stock <= 0? │──Sí──→ RETURN FALSE
         └──────┬──────┘
                │ No
                ▼
         ┌─────────────┐
         │!lectorActivo│──Sí──→ RETURN FALSE
         └──────┬──────┘
                │ No
                ▼
         ┌─────────────┐
         │prestamos>=3?│──Sí──→ RETURN FALSE
         └──────┬──────┘
                │ No
                ▼
         ┌─────────────┐
         │RETURN TRUE  │
         └─────────────┘
```

**Nodos**: 6 (Inicio, 3 decisiones, 2 returns)  
**Aristas**: 7  
**Componentes conexos**: 1  
**V(G) = E - N + 2P = 7 - 6 + 2 = 4** ✅

---

## Diseñar Casos de Prueba (CP01-CP05)

| Caso | Descripción | Stock | Activo | Préstamos | Esperado | Camino |
|------|-------------|-------|--------|-----------|----------|--------|
| **CP01** | Sin stock (ejemplo PDF) | 0 | true | 0 | **false** | 1 |
| **CP02** | Lector inactivo | 1 | false | 0 | **false** | 2 |
| **CP03** | Límite préstamos (3+) | 1 | true | 3 | **false** | 3 |
| **CP04** | Préstamo exitoso | 1 | true | 0 | **true** | 4 |
| **CP05** | Límite inferior (2 préstamos) | 1 | true | 2 | **true** | 4 |

**Cobertura**: 100% caminos (4/4), 100% decisiones (3/3)

---

## Automatización con JUnit 5

### PrestamoServiceTest.java
```java
package pe.edu.iesptecnojuliaca.biblio;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PrestamoServiceTest {

    // CP01: No hay stock (Ejemplo del PDF)
    @Test
    void noDebePrestarSinStock() {
        EstudianteRepository repo = new EstudianteRepository();
        PrestamoService servicio = new PrestamoService(repo);

        boolean resultado = servicio.puedePrestar(0, true, 0);

        assertFalse(resultado, "Debería retornar false porque no hay stock");
    }

    // CP02: Lector inactivo
    @Test
    void noDebePrestarSiLectorInactivo() {
        EstudianteRepository repo = new EstudianteRepository();
        PrestamoService servicio = new PrestamoService(repo);

        boolean resultado = servicio.puedePrestar(1, false, 0);

        assertFalse(resultado, "Debería retornar false porque el lector no está activo");
    }

    // CP03: Límite de préstamos alcanzado (3 o más)
    @Test
    void noDebePrestarSiTieneTresPrestamosActivos() {
        EstudianteRepository repo = new EstudianteRepository();
        PrestamoService servicio = new PrestamoService(repo);

        boolean resultado = servicio.puedePrestar(1, true, 3);

        assertFalse(resultado, "Debería retornar false porque ya tiene 3 préstamos");
    }

    // CP04: Préstamo exitoso (Todas las condiciones se cumplen)
    @Test
    void debePrestarSiCumpleTodasLasCondiciones() {
        EstudianteRepository repo = new EstudianteRepository();
        PrestamoService servicio = new PrestamoService(repo);

        boolean resultado = servicio.puedePrestar(1, true, 0);

        assertTrue(resultado, "Debería retornar true porque todo está correcto");
    }

    // CP05: Límite inferior de préstamos (2 activos)
    @Test
    void debePrestarSiTieneDosPrestamosActivos() {
        EstudianteRepository repo = new EstudianteRepository();
        PrestamoService servicio = new PrestamoService(repo);

        boolean resultado = servicio.puedePrestar(1, true, 2);

        assertTrue(resultado, "Debería retornar true porque tiene menos de 3 préstamos");
    }
}
```

### Ejemplo CP01 del PDF (Automatizado)
```java
@Test
void noDebePrestarSinStock() {
    // Arrange
    PrestamoService servicio = new PrestamoService(new EstudianteRepository());

    // Act
    boolean resultado = servicio.puedePrestar(0, true, 0);

    // Assert
    assertFalse(resultado);
}
```

### Ejecutar Pruebas
```bash
# Maven
./mvnw test

# Solo esta clase
./mvnw test -Dtest=PrestamoServiceTest

# Con cobertura (JaCoCo)
./mvnw test jacoco:report
# Reporte: target/site/jacoco/index.html
```

---

## Endpoint REST - PrestamoController

```java
@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final PrestamoService prestamoService;

    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    @GetMapping("/evaluar")
    public ResponseEntity<String> evaluarPrestamo(
            @RequestParam Long idEstudiante,
            @RequestParam int stock,
            @RequestParam int prestamosActivos) {

        boolean autorizado = prestamoService.evaluarPrestamoPorId(idEstudiante, stock, prestamosActivos);

        if (autorizado) {
            return ResponseEntity.ok("✅ Préstamo AUTORIZADO");
        } else {
            return ResponseEntity.badRequest().body("❌ Préstamo DENEGADO");
        }
    }
}
```

### Probar con curl
```bash
# Estudiante 1 (Juan Pérez - Activo), stock=1, 0 préstamos
curl "http://localhost:8080/api/prestamos/evaluar?idEstudiante=1&stock=1&prestamosActivos=0"
# ✅ Préstamo AUTORIZADO

# Estudiante 2 (Maria López - Inactivo)
curl "http://localhost:8080/api/prestamos/evaluar?idEstudiante=2&stock=1&prestamosActivos=0"
# ❌ Préstamo DENEGADO

# Estudiante inexistente
curl "http://localhost:8080/api/prestamos/evaluar?idEstudiante=999&stock=1&prestamosActivos=0"
# ❌ Préstamo DENEGADO
```

---

## Resumen de Entregables PC03

| Ítem | Archivo | Estado |
|------|---------|--------|
| PrestamoService (regla negocio) | `service/PrestamoService.java` | ✅ |
| JUnit Tests CP01-CP05 | `test/PrestamoServiceTest.java` | ✅ |
| Complejidad Ciclomática V(G)=4 | Análisis documentado | ✅ |
| Grafo de flujo | Documentado arriba | ✅ |
| Endpoint REST | `controller/PrestamoController.java` | ✅ |
| EstudianteRepository (mock BD) | `repository/EstudianteRepository.java` | ✅ |
| Model Estudiante | `model/Estudiante.java` | ✅ |

---

## Métricas de Calidad

```bash
# Cobertura de código
./mvnw test jacoco:report

# Métricas SonarQube
./mvnw sonar:sonar \
  -Dsonar.projectKey=biblio \
  -Dsonar.host.url=http://localhost:9000 \
  -Dsonar.login=TOKEN
```

**Objetivos**:
- Coverage: > 80%
- Complexity: V(G) ≤ 10 por método
- Duplications: < 3%
- 0 Bugs, 0 Vulnerabilities, 0 Code Smells

---

## Referencias
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Cyclomatic Complexity](https://en.wikipedia.org/wiki/Cyclomatic_complexity)
- [Testing Pyramid](https://martinfowler.com/articles/practical-test-pyramid.html)
- [Spring Boot Testing](https://docs.spring.io/spring-boot/docs/current/reference/html/testing.html)