package pe.edu.iesptecnojuliaca.biblio.repository;

import org.junit.jupiter.api.*;
import pe.edu.iesptecnojuliaca.biblio.model.Estudiante;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests para EstudianteRepository
 * Datos iniciales (PDF TAPF-PC03):
 * - ID 1: Juan Pérez, ACTIVO
 * - ID 2: María López, INACTIVO
 * - ID 3: Carlos Ruiz, ACTIVO
 */
@DisplayName("EstudianteRepository - Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class EstudianteRepositoryTest {

    private EstudianteRepository repository;

    @BeforeEach
    void setUp() {
        repository = new EstudianteRepository();
    }

    @Test
    @Order(1)
    @DisplayName("listar() - Debe retornar 3 estudiantes iniciales")
    void listar_debeRetornarTresEstudiantes() {
        List<Estudiante> estudiantes = repository.listar();

        assertEquals(3, estudiantes.size());
    }

    @Test
    @Order(2)
    @DisplayName("buscarPorId(1L) - Juan Perez, ACTIVO")
    void buscarPorId_1_debeRetornarJuanActivo() {
        Optional<Estudiante> opt = repository.buscarPorId(1L);

        assertTrue(opt.isPresent());
        Estudiante e = opt.get();
        assertEquals(1L, e.getId());
        assertEquals("Juan Perez", e.getNombre());
        assertTrue(e.isActivo());
    }

    @Test
    @Order(3)
    @DisplayName("buscarPorId(2L) - Maria Lopez, INACTIVO")
    void buscarPorId_2_debeRetornarMariaInactivo() {
        Optional<Estudiante> opt = repository.buscarPorId(2L);

        assertTrue(opt.isPresent());
        Estudiante e = opt.get();
        assertEquals(2L, e.getId());
        assertEquals("Maria Lopez", e.getNombre());
        assertFalse(e.isActivo());
    }

    @Test
    @Order(4)
    @DisplayName("buscarPorId(3L) - Carlos Ruiz, ACTIVO")
    void buscarPorId_3_debeRetornarCarlosActivo() {
        Optional<Estudiante> opt = repository.buscarPorId(3L);

        assertTrue(opt.isPresent());
        Estudiante e = opt.get();
        assertEquals(3L, e.getId());
        assertEquals("Carlos Ruiz", e.getNombre());
        assertTrue(e.isActivo());
    }

    @Test
    @Order(5)
    @DisplayName("buscarPorId(999L) - Debe retornar empty")
    void buscarPorId_inexistente_debeRetornarEmpty() {
        assertTrue(repository.buscarPorId(999L).isEmpty());
    }

    @Test
    @Order(6)
    @DisplayName("Datos iniciales - Verificar reglas de negocio para tests")
    void datosIniciales_verificarReglasNegocio() {
        // Para CP01: Estudiante 1 (activo) + stock=0 → DENEGADO
        // Para CP02: Estudiante 2 (inactivo) → DENEGADO
        // Para CP03: Estudiante 1/3 (activo) + 3 prestamos → DENEGADO
        // Para CP04: Estudiante 1/3 (activo) + stock>0 + prestamos<3 → AUTORIZADO

        Estudiante juan = repository.buscarPorId(1L).get();
        Estudiante maria = repository.buscarPorId(2L).get();
        Estudiante carlos = repository.buscarPorId(3L).get();

        // Juan - Activo
        assertTrue(juan.isActivo());
        assertEquals("Juan Perez", juan.getNombre());

        // María - Inactivo
        assertFalse(maria.isActivo());
        assertEquals("Maria Lopez", maria.getNombre());

        // Carlos - Activo
        assertTrue(carlos.isActivo());
        assertEquals("Carlos Ruiz", carlos.getNombre());
    }
}