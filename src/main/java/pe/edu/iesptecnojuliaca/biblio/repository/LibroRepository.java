package pe.edu.iesptecnojuliaca.biblio.repository;

import org.springframework.stereotype.Repository;
import pe.edu.iesptecnojuliaca.biblio.model.Libro;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class LibroRepository {

    private final Map<Long, Libro> libros = new LinkedHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public LibroRepository() {
        // Datos iniciales
        save(new Libro("Java desde cero", "Carlos Pérez", "Programación", 2026));
        save(new Libro("Spring Boot básico", "Ana Torres", "Desarrollo Web", 2025));
        save(new Libro("Testing de Software", "Luis Ramos", "Pruebas de Software", 2024));
    }

    public List<Libro> listar() {
        return new ArrayList<>(libros.values());
    }

    public Optional<Libro> buscarPorId(Long id) {
        return Optional.ofNullable(libros.get(id));
    }

    public Libro save(Libro libro) {
        if (libro.getId() == null) {
            libro.setId(idGenerator.incrementAndGet());
        }
        libros.put(libro.getId(), libro);
        return libro;
    }

    public void deleteById(Long id) {
        libros.remove(id);
    }

    public boolean existsById(Long id) {
        return libros.containsKey(id);
    }
}