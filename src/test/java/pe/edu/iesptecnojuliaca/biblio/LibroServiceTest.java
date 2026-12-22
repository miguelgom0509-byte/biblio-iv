package pe.edu.iesptecnojuliaca.biblio;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import pe.edu.iesptecnojuliaca.biblio.model.Libro;
import pe.edu.iesptecnojuliaca.biblio.service.LibroService;
import pe.edu.iesptecnojuliaca.biblio.repository.LibroRepository;

import java.util.Optional;

public class LibroServiceTest {

    @Test
    void obtenerLibroPorId_debeRetornarLibroExistente() {
        LibroRepository lr = new LibroRepository();
        LibroService ls = new LibroService(lr);

        Optional<Libro> resultado = ls.obtenerLibro(2L);

        assertTrue(resultado.isPresent());
        assertEquals("Spring Boot básico", resultado.get().getTitulo());
    }

    @Test
    void obtenerLibroPorId_debeRetornarEmptyParaIdInexistente() {
        LibroRepository lr = new LibroRepository();
        LibroService ls = new LibroService(lr);

        Optional<Libro> resultado = ls.obtenerLibro(999L);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void crearLibro_debeAsignarId() {
        LibroRepository lr = new LibroRepository();
        LibroService ls = new LibroService(lr);

        Libro nuevo = new Libro("Nuevo Libro", "Autor", "Categoría", 2024);
        Libro guardado = ls.crearLibro(nuevo);

        assertNotNull(guardado.getId());
        assertEquals("Nuevo Libro", guardado.getTitulo());
    }

    @Test
    void listarLibros_debeRetornarListaInicial() {
        LibroRepository lr = new LibroRepository();
        LibroService ls = new LibroService(lr);

        var libros = ls.listarLibros();

        assertEquals(3, libros.size());
    }
}
