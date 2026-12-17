package streams;

import model.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class OperacionesStreams {

    private final Biblioteca biblioteca;

    public OperacionesStreams(Biblioteca biblioteca) {
        this.biblioteca = biblioteca;
    }

    // Listar todos los libros disponibles
    public List<Libro> librosDisponibles() {

        return biblioteca.getLibros()
                .stream()
                .filter(libro ->
                        libro.getEstado().equalsIgnoreCase("disponible"))
                .toList();
    }

    // Buscar libros por autor
    public List<Libro> buscarPorAutor(String autor) {

        return biblioteca.getLibros()
                .stream()
                .filter(libro ->
                        libro.getAutor().equalsIgnoreCase(autor))
                .toList();
    }

    // Obtener todos los usuarios con préstamos activos
    public List<Usuario> usuariosConPrestamos() {

        return biblioteca.getUsuarios()
                .stream()
                .filter(usuario ->
                        !usuario.getPrestamos().isEmpty())
                .toList();
    }

    // Calcular el número total de préstamos activos
    public long totalPrestamosActivos() {

        return biblioteca.getUsuarios()
                .stream()
                .flatMap(usuario -> usuario.getPrestamos().stream())
                .count();
    }

    // Listar los títulos de libros prestados por un usuario específico
    public List<String> librosPrestadosUsuario(int idUsuario) {

        return biblioteca.getUsuarios()
                .stream()
                .filter(usuario -> usuario.getId() == idUsuario)
                .flatMap(usuario -> usuario.getPrestamos().stream())
                .map(prestamo -> prestamo.getLibro().getTitulo())
                .toList();
    }

    // Validar si hay libros atrasados
    public List<Prestamo> prestamosVencidos() {

        return biblioteca.getUsuarios()
                .stream()
                .flatMap(usuario -> usuario.getPrestamos().stream())
                .filter(prestamo -> prestamo.getFechaDevolucion()
                        .isBefore(LocalDate.now()))
                .toList();
    }

    // Generar estadísticas sobre préstamos
    // El número total de libros prestados.
    public long totalLibrosPrestados() {
        return totalPrestamosActivos();
    }

    // El usuario con más préstamos activos.
    public Optional<Usuario> usuarioConMasPrestamos() {

        return biblioteca.getUsuarios()
                .stream()
                .filter(usuario ->
                        !usuario.getPrestamos().isEmpty())
                .max((u1, u2) ->
                        Integer.compare(
                                u1.getPrestamos().size(),
                                u2.getPrestamos().size()
                        ));
    }

    // Los autores cuyos libros están más prestados.
    public Map<String, Long> prestamosPorAutor() {

        return biblioteca.getUsuarios()
                .stream()
                .flatMap(usuario -> usuario.getPrestamos().stream())
                .collect(Collectors.groupingBy(
                        prestamo -> prestamo.getLibro().getAutor(),
                        Collectors.counting()
                ));
    }

    // Eliminar préstamos vencidos automáticamente
    public void eliminarPrestamosVencidos() {

        biblioteca.getUsuarios()
                .forEach(usuario -> {
                    List<Prestamo> prestamosVigentes = usuario.getPrestamos().stream()
                            .filter(prestamo -> !prestamo.getFechaDevolucion()
                                    .isBefore(LocalDate.now()))
                            .toList();

                    usuario.setPrestamos(prestamosVigentes);
                });
    }
}