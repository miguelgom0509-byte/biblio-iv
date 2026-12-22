package pe.edu.iesptecnojuliaca.biblio.service;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import pe.edu.iesptecnojuliaca.biblio.model.Estudiante;
import pe.edu.iesptecnojuliaca.biblio.repository.EstudianteRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests comprehensivos para PrestamoService
 * Cubre: CP01-CP05 (requerimientos), casos borde, análisis de complejidad ciclomática V(G)=4
 * 
 * Reglas de negocio (PDF TAPF-PC03):
 * 1. Estudiante debe existir
 * 2. Estudiante debe estar ACTIVO
 * 3. No debe tener 3+ préstamos activos
 * 4. Debe haber stock > 0
 * 5. Si todas se cumplen → AUTORIZADO
 */
@DisplayName("PrestamoService - Tests Comprehensivos")
class PrestamoServiceComprehensiveTest {

    private PrestamoService prestamoService;
    private EstudianteRepository mockRepository;

    @BeforeEach
    void setUp() {
        mockRepository = mock(EstudianteRepository.class);
        prestamoService = new PrestamoService(mockRepository);
    }

    // ============================================================
    // PRUEBAS UNITARIAS - MÉTODO PURA LÓGICA: puedePrestar()
    // Complejidad Ciclomática V(G) = 4 (3 decisiones + 1)
    // 4 caminos independientes → 5 casos de prueba (CP01-CP05)
    // ============================================================

    @Nested
    @DisplayName("CP01-CP05: Casos de prueba según requerimientos (V(G)=4)")
    class RequerimientosTests {

        // CP01: Sin stock (ejemplo del PDF)
        @Test
        @DisplayName("CP01: Stock = 0 → DENEGADO (camino 1: stock<=0)")
        void cp01_sinStock_debeDenegar() {
            // Arrange: stock=0, activo=true, prestamos=0
            // Act
            boolean resultado = prestamoService.puedePrestar(0, true, 0);
            // Assert
            assertFalse(resultado, "CP01: Sin stock debe denegar préstamo");
        }

        // CP02: Lector inactivo
        @Test
        @DisplayName("CP02: Lector inactivo → DENEGADO (camino 2: !lectorActivo)")
        void cp02_lectorInactivo_debeDenegar() {
            // Arrange: stock=1, activo=false, prestamos=0
            boolean resultado = prestamoService.puedePrestar(1, false, 0);
            assertFalse(resultado, "CP02: Lector inactivo debe denegar préstamo");
        }

        // CP03: Límite préstamos (3 o más)
        @Test
        @DisplayName("CP03: 3 préstamos activos → DENEGADO (camino 3: prestamos>=3)")
        void cp03_tresPrestamos_debeDenegar() {
            boolean resultado = prestamoService.puedePrestar(1, true, 3);
            assertFalse(resultado, "CP03: 3+ préstamos debe denegar");
        }

        @ParameterizedTest
        @ValueSource(ints = {3, 4, 5, 10, 100})
        @DisplayName("CP03: Varios valores >= 3 → DENEGADO")
        void cp03_variosValoresMayorIgualTres_debeDenegar(int prestamos) {
            assertFalse(prestamoService.puedePrestar(1, true, prestamos),
                    "Con " + prestamos + " préstamos debe denegar");
        }

        // CP04: Préstamo exitoso (todas condiciones OK)
        @Test
        @DisplayName("CP04: Todas condiciones OK → AUTORIZADO (camino 4: todos pasan)")
        void cp04_todoCorrecto_debeAutorizar() {
            boolean resultado = prestamoService.puedePrestar(1, true, 0);
            assertTrue(resultado, "CP04: Todo correcto debe autorizar");
        }

        @ParameterizedTest
        @CsvSource({
            "1, true, 0",
            "5, true, 1",
            "10, true, 2",
            "100, true, 2"
        })
        @DisplayName("CP04: Múltiples combinaciones válidas → AUTORIZADO")
        void cp04_multiplesCombinacionesValidas_debeAutorizar(int stock, boolean activo, int prestamos) {
            assertTrue(prestamoService.puedePrestar(stock, activo, prestamos),
                    "stock=" + stock + ", activo=" + activo + ", prestamos=" + prestamos + " debe autorizar");
        }

        // CP05: Límite inferior (2 préstamos activos)
        @Test
        @DisplayName("CP05: 2 préstamos activos → AUTORIZADO (límite inferior válido)")
        void cp05_dosPrestamos_debeAutorizar() {
            boolean resultado = prestamoService.puedePrestar(1, true, 2);
            assertTrue(resultado, "CP05: 2 préstamos (límite inferior) debe autorizar");
        }
    }

    @Nested
    @DisplayName("Casos Borde (Boundary Value Analysis)")
    class BoundaryTests {

        @ParameterizedTest
        @ValueSource(ints = {-5, -1, 0})
        @DisplayName("Stock <= 0 → DENEGADO (límite inferior stock)")
        void stockCeroONegativo_debeDenegar(int stock) {
            assertFalse(prestamoService.puedePrestar(stock, true, 0),
                    "Stock " + stock + " debe denegar");
        }

        @ParameterizedTest
        @ValueSource(ints = {1, 2, 10, Integer.MAX_VALUE})
        @DisplayName("Stock >= 1 → OK (límite superior stock)")
        void stockPositivo_debePermitir(int stock) {
            assertTrue(prestamoService.puedePrestar(stock, true, 0),
                    "Stock " + stock + " debe permitir (si resto OK)");
        }

        @ParameterizedTest
        @ValueSource(ints = {-1, 0, 1, 2})
        @DisplayName("Préstamos < 3 → OK (límite inferior préstamos)")
        void prestamosMenorTres_debePermitir(int prestamos) {
            assertTrue(prestamoService.puedePrestar(1, true, prestamos),
                    "Préstamos " + prestamos + " debe permitir");
        }

        @ParameterizedTest
        @ValueSource(ints = {3, 4, Integer.MAX_VALUE})
        @DisplayName("Préstamos >= 3 → DENEGADO (límite superior préstamos)")
        void prestamosTresOMas_debeDenegar(int prestamos) {
            assertFalse(prestamoService.puedePrestar(1, true, prestamos),
                    "Préstamos " + prestamos + " debe denegar");
        }
    }

    @Nested
    @DisplayName("Tabla de Decisiones (Decision Table Testing)")
    class DecisionTableTests {

        @ParameterizedTest(name = "{index}: stock={0}, activo={1}, prestamos={2} -> {3}")
        @CsvSource({
            // stock, activo, prestamos, esperado, camino
            "0, true,  0, false, 'C1: stock<=0'",
            "0, true,  2, false, 'C1: stock<=0 (short-circuit)'",
            "0, false, 3, false, 'C1: stock<=0 (short-circuit)'",
            "1, false, 0, false, 'C2: !activo'",
            "1, false, 2, false, 'C2: !activo'",
            "1, true,  3, false, 'C3: prestamos>=3'",
            "5, true,  5, false, 'C3: prestamos>=3'",
            "1, true,  0, true,  'C4: todos OK'",
            "1, true,  1, true,  'C4: todos OK'",
            "1, true,  2, true,  'C4: todos OK (límite)'",
            "5, true,  2, true,  'C4: todos OK'"
        })
        void tablaDecisionCompleta(int stock, boolean activo, int prestamos, boolean esperado, String camino) {
            boolean resultado = prestamoService.puedePrestar(stock, activo, prestamos);
            assertEquals(esperado, resultado, "Fallo en " + camino);
        }
    }

    // ============================================================
    // PRUEBAS DE INTEGRACIÓN - MÉTODO CON REPOSITORIO: evaluarPrestamoPorId()
    // ============================================================

    @Nested
    @DisplayName("evaluarPrestamoPorId() - Integración con Repository")
    class IntegracionRepositoryTests {

        @Test
        @DisplayName("Estudiante existe y activo → usa puedePrestar()")
        void estudianteExisteActivo_debeDelegarACanPrestar() {
            // Arrange
            Estudiante estudiante = new Estudiante(1L, "Juan Pérez", true);
            when(mockRepository.buscarPorId(1L)).thenReturn(Optional.of(estudiante));

            // Act
            boolean resultado = prestamoService.evaluarPrestamoPorId(1L, 1, 0);

            // Assert
            assertTrue(resultado);
            verify(mockRepository).buscarPorId(1L);
        }

        @Test
        @DisplayName("Estudiante existe pero inactivo → DENEGADO")
        void estudianteExisteInactivo_debeDenegar() {
            Estudiante estudiante = new Estudiante(2L, "María López", false);
            when(mockRepository.buscarPorId(2L)).thenReturn(Optional.of(estudiante));

            boolean resultado = prestamoService.evaluarPrestamoPorId(2L, 10, 0);

            assertFalse(resultado);
        }

        @Test
        @DisplayName("Estudiante NO existe → DENEGADO (regla 1)")
        void estudianteNoExiste_debeDenegar() {
            when(mockRepository.buscarPorId(999L)).thenReturn(Optional.empty());

            boolean resultado = prestamoService.evaluarPrestamoPorId(999L, 10, 0);

            assertFalse(resultado);
            verify(mockRepository).buscarPorId(999L);
        }

        @Test
        @DisplayName("Estudiante existe, stock=0 → DENEGADO")
        void estudianteExisteStockCero_debeDenegar() {
            Estudiante estudiante = new Estudiante(1L, "Juan", true);
            when(mockRepository.buscarPorId(1L)).thenReturn(Optional.of(estudiante));

            boolean resultado = prestamoService.evaluarPrestamoPorId(1L, 0, 0);

            assertFalse(resultado);
        }

        @Test
        @DisplayName("Estudiante existe, 3+ préstamos → DENEGADO")
        void estudianteExisteTresPrestamos_debeDenegar() {
            Estudiante estudiante = new Estudiante(1L, "Juan", true);
            when(mockRepository.buscarPorId(1L)).thenReturn(Optional.of(estudiante));

            boolean resultado = prestamoService.evaluarPrestamoPorId(1L, 5, 3);

            assertFalse(resultado);
        }

        @Test
        @DisplayName("Estudiante existe, todo OK → AUTORIZADO")
        void estudianteExisteTodoOk_debeAutorizar() {
            Estudiante estudiante = new Estudiante(1L, "Juan", true);
            when(mockRepository.buscarPorId(1L)).thenReturn(Optional.of(estudiante));

            boolean resultado = prestamoService.evaluarPrestamoPorId(1L, 5, 2);

            assertTrue(resultado);
        }
    }

    @Nested
    @DisplayName("Cobertura de Código - Verificación de caminos")
    class CoverageTests {

        @Test
        @DisplayName("Verificar que se cubren los 4 caminos independientes")
        void verificarCoberturaCaminos() {
            // Camino 1: stock <= 0 (decisión 1 true)
            assertFalse(prestamoService.puedePrestar(0, true, 0));

            // Camino 2: stock > 0, !activo (decisión 1 false, decisión 2 true)
            assertFalse(prestamoService.puedePrestar(1, false, 0));

            // Camino 3: stock > 0, activo, prestamos >= 3 (dec 1 false, dec 2 false, dec 3 true)
            assertFalse(prestamoService.puedePrestar(1, true, 3));

            // Camino 4: stock > 0, activo, prestamos < 3 (todas false)
            assertTrue(prestamoService.puedePrestar(1, true, 0));

            // Verificación: 4 caminos = V(G) = 4 ✓
        }

        @Test
        @DisplayName("Verificar short-circuit evaluation")
        void verificarShortCircuit() {
            // Si stock<=0, no debe evaluar las otras condiciones
            // (no hay efectos secundarios en este método puro, pero verificamos comportamiento)
            assertFalse(prestamoService.puedePrestar(0, false, 100)); // Todas "malas" pero stock=0
            assertFalse(prestamoService.puedePrestar(-1, false, 100));
        }
    }
}