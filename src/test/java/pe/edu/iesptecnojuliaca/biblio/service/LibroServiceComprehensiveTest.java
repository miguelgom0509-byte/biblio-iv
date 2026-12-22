package pe.edu.iesptecnojuliaca.biblio.service;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pe.edu.iesptecnojuliaca.biblio.model.Libro;
import pe.edu.iesptecnojuliaca.biblio.repository.LibroRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests comprehensivos para LibroService (Capa de servicio)
 * Verifica: Lógica de negocio, validaciones, delegación a repositorio
 */
@DisplayName("LibroService - Tests Comprehensivos")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class LibroServiceComprehensiveTest {

    private LibroService libroService;
    private LibroRepository repository;

    @BeforeEach
    void setUp() {
        repository = new LibroRepository();
        libroService = new LibroService(repository);
    }

    // ============================================================
    // LISTAR LIBROS
    // ============================================================

    @Test
    @Order(1)
    @DisplayName("listarLibros() - Debe delegar a repository.listar()")
    void listarLibros_debeDelegarARepository() {
        List<Libro> libros = libroService.listarLibros();

        assertNotNull(libros);
        assertEquals(3, libros.size());
    }

    @Test
    @Order(2)
    @DisplayName("listarLibros() - Debe retornar lista independiente")
    void listarLibros_debeRetornarListaIndependiente() {
        List<Libro> libros1 = libroService.listarLibros();
        List<Libro> libros2 = libroService.listarLibros();

        assertNotSame(libros1, libros2);
        assertEquals(libros1.size(), libros2.size());
    }

    // ============================================================
    // OBTENER LIBRO POR ID
    // ============================================================

    @Test
    @Order(10)
    @DisplayName("obtenerLibro(1L) - Debe retornar Optional con libro")
    void obtenerLibro_existente_debeRetornarOptionalConLibro() {
        Optional<Libro> resultado = libroService.obtenerLibro(1L);

        assertTrue(resultado.isPresent());
        assertEquals("Java desde cero", resultado.get().getTitulo());
    }

    @Test
    @Order(11)
    @DisplayName("obtenerLibro(999L) - Debe retornar Optional.empty()")
    void obtenerLibro_inexistente_debeRetornarEmpty() {
        Optional<Libro> resultado = libroService.obtenerLibro(999L);

        assertTrue(resultado.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, -1L})
    @Order(12)
    @DisplayName("obtenerLibro(0 o negativo) - Debe retornar empty")
    void obtenerLibro_invalido_debeRetornarEmpty(Long id) {
        assertTrue(libroService.obtenerLibro(id).isEmpty());
    }

    // ============================================================
    // CREAR LIBRO
    // ============================================================

    @Test
    @Order(20)
    @DisplayName("crearLibro() - Debe asignar ID y persistir")
    void crearLibro_valido_debeAsignarIdYPersistir() {
        Libro nuevo = new Libro("Nuevo Título", "Nuevo Autor", "Nueva Cat", 2024);

        Libro guardado = libroService.crearLibro(nuevo);

        assertNotNull(guardado.getId());
        assertEquals("Nuevo Título", guardado.getTitulo());
        assertEquals("Nuevo Autor", guardado.getAutor());
    }

    @Test
    @Order(21)
    @DisplayName("crearLibro() - Debe incrementar contador de listar()")
    void crearLibro_debeIncrementarContador() {
        int antes = libroService.listarLibros().size();

        libroService.crearLibro(new Libro("Test", "Autor", "Cat", 2020));

        int despues = libroService.listarLibros().size();
        assertEquals(antes + 1, despues);
    }

    @Test
    @Order(22)
    @DisplayName("crearLibro() - Debe preservar todos los campos")
    void crearLibro_debePreservarCampos() {
        Libro original = new Libro("Título Completo", "Autor Completo", "Cat Completa", 2023);

        Libro guardado = libroService.crearLibro(original);

        assertEquals(original.getTitulo(), guardado.getTitulo());
        assertEquals(original.getAutor(), guardado.getAutor());
        assertEquals(original.getCategoria(), guardado.getCategoria());
        assertEquals(original.getAnio(), guardado.getAnio());
    }

    // ============================================================
    // ACTUALIZAR LIBRO
    // ============================================================

    @Test
    @Order(30)
    @DisplayName("actualizarLibro(1L) - Debe actualizar y retornar Optional con libro")
    void actualizarLibro_existente_debeActualizarYRetornar() {
        Libro actualizado = new Libro("Título Nuevo", "Autor Nuevo", "Cat Nueva", 2025);

        Optional<Libro> resultado = libroService.actualizarLibro(1L, actualizado);

        assertTrue(resultado.isPresent());
        assertEquals(1L, resultado.get().getId());
        assertEquals("Título Nuevo", resultado.get().getTitulo());
        assertEquals("Autor Nuevo", resultado.get().getAutor());
        assertEquals("Cat Nueva", resultado.get().getCategoria());
        assertEquals(2025, resultado.get().getAnio());
    }

    @Test
    @Order(31)
    @DisplayName("actualizarLibro(999L) - Debe retornar Optional.empty()")
    void actualizarLibro_inexistente_debeRetornarEmpty() {
        Libro actualizado = new Libro("Nuevo", "Autor", "Cat", 2020);

        Optional<Libro> resultado = libroService.actualizarLibro(999L, actualizado);

        assertTrue(resultado.isEmpty());
    }

    @Test
    @Order(32)
    @DisplayName("actualizarLibro() - Debe preservar ID original")
    void actualizarLibro_debePreservarId() {
        Libro actualizado = new Libro("Nuevo", "Autor", "Cat", 2020);

        Optional<Libro> resultado = libroService.actualizarLibro(2L, actualizado);

        assertTrue(resultado.isPresent());
        assertEquals(2L, resultado.get().getId());
    }

    // ============================================================
    // ELIMINAR LIBRO
    // ============================================================

    @Test
    @Order(40)
    @DisplayName("eliminarLibro(1L) - Debe retornar true y eliminar")
    void eliminarLibro_existente_debeRetornarTrue() {
        boolean resultado = libroService.eliminarLibro(1L);

        assertTrue(resultado);
        assertTrue(libroService.obtenerLibro(1L).isEmpty());
        assertEquals(2, libroService.listarLibros().size());
    }

    @Test
    @Order(41)
    @DisplayName("eliminarLibro(999L) - Debe retornar false")
    void eliminarLibro_inexistente_debeRetornarFalse() {
        boolean resultado = libroService.eliminarLibro(999L);

        assertFalse(resultado);
    }

    @Test
    @Order(42)
    @DisplayName("eliminarLibro() - Debe reducir tamaño de listar()")
    void eliminarLibro_debeReducirTamaño() {
        int antes = libroService.listarLibros().size();

        libroService.eliminarLibro(1L);

        int despues = libroService.listarLibros().size();
        assertEquals(antes - 1, despues);
    }

    // ============================================================
    // FLUJOS COMPLETOS
    // ============================================================

    @Test
    @Order(50)
    @DisplayName("Flujo: Crear → Obtener → Actualizar → Eliminar")
    void flujoCompleto_crearObtenerActualizarEliminar() {
        // CREAR
        Libro nuevo = new Libro("Flujo", "Autor", "Cat", 2024);
        Libro creado = libroService.crearLibro(nuevo);
        Long id = creado.getId();
        assertNotNull(id);

        // OBTENER
        Optional<Libro> obtenido = libroService.obtenerLibro(id);
        assertTrue(obtenido.isPresent());
        assertEquals("Flujo", obtenido.get().getTitulo());

        // ACTUALIZAR
        Libro paraActualizar = new Libro("Flujo Actualizado", "Autor", "Cat", 2025);
        Optional<Libro> actualizado = libroService.actualizarLibro(id, paraActualizar);
        assertTrue(actualizado.isPresent());
        assertEquals("Flujo Actualizado", actualizado.get().getTitulo());

        // ELIMINAR
        boolean eliminado = libroService.eliminarLibro(id);
        assertTrue(eliminado);

        // VERIFICAR ELIMINADO
        assertTrue(libroService.obtenerLibro(id).isEmpty());
    }

    // ============================================================
    // CASOS BORDE
    // ============================================================

    @Test
    @Order(60)
    @DisplayName("crearLibro() - Año límite (año actual + 1)")
    void crearLibro_anioFuturo_debePermitir() {
        Libro futuro = new Libro("Futuro", "Autor", "Cat", 2030);
        Libro guardado = libroService.crearLibro(futuro);
        assertEquals(2030, guardado.getAnio());
    }

    @Test
    @Order(61)
    @DisplayName("crearLibro() - Título muy largo")
    void crearLibro_tituloLargo_debePermitir() {
        String tituloLargo = "A".repeat(500);
        Libro largo = new Libro(tituloLargo, "Autor", "Cat", 2020);
        Libro guardado = libroService.crearLibro(largo);
        assertEquals(tituloLargo, guardado.getTitulo());
    }

    @Test
    @Order(62)
    @DisplayName("Múltiples operaciones concurrentes simuladas")
    void multiplesOperaciones_debenMantenerConsistencia() {
        // Crear varios
        for (int i = 0; i < 10; i++) {
            libroService.crearLibro(new Libro("Libro " + i, "Autor " + i, "Cat", 2020 + i));
        }

        assertEquals(13, libroService.listarLibros().size()); // 3 iniciales + 10

        // Eliminar pares
        List<Libro> todos = libroService.listarLibros();
        for (int i = 0; i < todos.size(); i += 2) {
            libroService.eliminarLibro(todos.get(i).getId());
        }

        // Verificar consistencia
        List<Libro> restantes = libroService.listarLibros();
        assertTrue(restantes.size() > 0);
    }
}