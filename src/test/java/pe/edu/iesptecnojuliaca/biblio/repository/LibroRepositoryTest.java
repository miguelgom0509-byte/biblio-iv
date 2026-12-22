package pe.edu.iesptecnojuliaca.biblio.repository;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pe.edu.iesptecnojuliaca.biblio.model.Libro;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests para LibroRepository (Capa de datos)
 * Verifica: CRUD en memoria, IDs auto-generados, búsquedas
 */
@DisplayName("LibroRepository - Tests de Repositorio")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class LibroRepositoryTest {

    private LibroRepository repository;

    @BeforeEach
    void setUp() {
        repository = new LibroRepository();
    }

    // ============================================================
    // LISTAR
    // ============================================================

    @Test
    @Order(1)
    @DisplayName("listar() - Debe retornar 3 libros iniciales")
    void listar_debeRetornarTresLibrosIniciales() {
        List<Libro> libros = repository.listar();

        assertNotNull(libros);
        assertEquals(3, libros.size());
        assertEquals("Java desde cero", libros.get(0).getTitulo());
        assertEquals("Spring Boot básico", libros.get(1).getTitulo());
        assertEquals("Testing de Software", libros.get(2).getTitulo());
    }

    @Test
    @Order(2)
    @DisplayName("listar() - Debe retornar lista independiente (inmutable)")
    void listar_debeRetornarListaIndependiente() {
        List<Libro> libros = repository.listar();
        int sizeOriginal = libros.size();

        // Modificar lista retornada no debe afectar repositorio
        libros.clear();

        List<Libro> librosNuevos = repository.listar();
        assertEquals(sizeOriginal, librosNuevos.size());
    }

    // ============================================================
    // BUSCAR POR ID
    // ============================================================

    @Test
    @Order(10)
    @DisplayName("buscarPorId(1L) - Debe retornar libro existente")
    void buscarPorId_existente_debeRetornarOptionalConLibro() {
        Optional<Libro> resultado = repository.buscarPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals(1L, resultado.get().getId());
        assertEquals("Java desde cero", resultado.get().getTitulo());
    }

    @Test
    @Order(11)
    @DisplayName("buscarPorId(999L) - Debe retornar Optional.empty()")
    void buscarPorId_inexistente_debeRetornarEmpty() {
        Optional<Libro> resultado = repository.buscarPorId(999L);

        assertTrue(resultado.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, -1L, -100L})
    @Order(12)
    @DisplayName("buscarPorId(0 o negativo) - Debe retornar empty")
    void buscarPorId_ceroONegativo_debeRetornarEmpty(Long id) {
        assertTrue(repository.buscarPorId(id).isEmpty());
    }

    // ============================================================
    // GUARDAR (CREATE/UPDATE)
    // ============================================================

    @Test
    @Order(20)
    @DisplayName("save(nuevo) - Debe asignar ID auto-incremental")
    void save_nuevoLibro_debeAsignarId() {
        Libro nuevo = new Libro("Nuevo Libro", "Autor", "Categoría", 2024);
        assertNull(nuevo.getId(), "ID debe ser null antes de guardar");

        Libro guardado = repository.save(nuevo);

        assertNotNull(guardado.getId());
        assertTrue(guardado.getId() > 0);
        assertEquals("Nuevo Libro", guardado.getTitulo());
    }

    @Test
    @Order(21)
    @DisplayName("save(nuevo) - Debe persistir en listar()")
    void save_debePersistirEnListar() {
        int sizeAntes = repository.listar().size();

        Libro nuevo = new Libro("Persistente", "Autor", "Cat", 2024);
        repository.save(nuevo);

        List<Libro> libros = repository.listar();
        assertEquals(sizeAntes + 1, libros.size());
        assertTrue(libros.stream().anyMatch(l -> l.getTitulo().equals("Persistente")));
    }

    @Test
    @Order(22)
    @DisplayName("save(existente) - Debe actualizar libro existente")
    void save_existente_debeActualizar() {
        // Obtener libro existente
        Optional<Libro> opt = repository.buscarPorId(1L);
        assertTrue(opt.isPresent());

        Libro existente = opt.get();
        String tituloOriginal = existente.getTitulo();

        // Modificar y guardar
        existente.setTitulo("Título Actualizado");
        Libro actualizado = repository.save(existente);

        // Verificar
        assertEquals(1L, actualizado.getId());
        assertEquals("Título Actualizado", actualizado.getTitulo());

        // Verificar en repositorio
        Optional<Libro> verificado = repository.buscarPorId(1L);
        assertTrue(verificado.isPresent());
        assertEquals("Título Actualizado", verificado.get().getTitulo());
    }

    @Test
    @Order(23)
    @DisplayName("save() - IDs deben ser únicos y secuenciales")
    void save_idsUnicosYSecuenciales() {
        Libro l1 = repository.save(new Libro("L1", "A", "C", 2020));
        Libro l2 = repository.save(new Libro("L2", "A", "C", 2020));
        Libro l3 = repository.save(new Libro("L3", "A", "C", 2020));

        assertNotEquals(l1.getId(), l2.getId());
        assertNotEquals(l2.getId(), l3.getId());
        assertNotEquals(l1.getId(), l3.getId());
    }

    // ============================================================
    // ELIMINAR
    // ============================================================

    @Test
    @Order(30)
    @DisplayName("deleteById(existente) - Debe eliminar y retornar true")
    void deleteById_existente_debeEliminar() {
        // Crear libro para eliminar
        Libro paraEliminar = repository.save(new Libro("Para borrar", "A", "C", 2020));
        Long id = paraEliminar.getId();

        assertTrue(repository.existsById(id));

        repository.deleteById(id);

        assertFalse(repository.existsById(id));
        assertTrue(repository.buscarPorId(id).isEmpty());
    }

    @Test
    @Order(31)
    @DisplayName("deleteById(inexistente) - No debe fallar")
    void deleteById_inexistente_noDebeFallar() {
        assertDoesNotThrow(() -> repository.deleteById(999L));
        assertFalse(repository.existsById(999L));
    }

    // ============================================================
    // EXISTS BY ID
    // ============================================================

    @Test
    @Order(40)
    @DisplayName("existsById(1L) - Debe retornar true para iniciales")
    void existsById_iniciales_debeRetornarTrue() {
        assertTrue(repository.existsById(1L));
        assertTrue(repository.existsById(2L));
        assertTrue(repository.existsById(3L));
    }

    @Test
    @Order(41)
    @DisplayName("existsById(999L) - Debe retornar false")
    void existsById_inexistente_debeRetornarFalse() {
        assertFalse(repository.existsById(999L));
    }

    // ============================================================
    // TESTS DE INTEGRIDAD DE DATOS
    // ============================================================

    @Test
    @Order(50)
    @DisplayName("Datos iniciales - Deben tener IDs 1, 2, 3")
    void datosIniciales_idsCorrectos() {
        assertEquals(1L, repository.buscarPorId(1L).get().getId());
        assertEquals(2L, repository.buscarPorId(2L).get().getId());
        assertEquals(3L, repository.buscarPorId(3L).get().getId());
    }

    @Test
    @Order(51)
    @DisplayName("Datos iniciales - Campos completos")
    void datosIniciales_camposCompletos() {
        Libro l1 = repository.buscarPorId(1L).get();
        assertEquals("Java desde cero", l1.getTitulo());
        assertEquals("Carlos Pérez", l1.getAutor());
        assertEquals("Programación", l1.getCategoria());
        assertEquals(2026, l1.getAnio());

        Libro l2 = repository.buscarPorId(2L).get();
        assertEquals("Spring Boot básico", l2.getTitulo());
        assertEquals("Ana Torres", l2.getAutor());
        assertEquals("Desarrollo Web", l2.getCategoria());
        assertEquals(2025, l2.getAnio());

        Libro l3 = repository.buscarPorId(3L).get();
        assertEquals("Testing de Software", l3.getTitulo());
        assertEquals("Luis Ramos", l3.getAutor());
        assertEquals("Pruebas de Software", l3.getCategoria());
        assertEquals(2024, l3.getAnio());
    }
}