package service;

import model.*;
import repository.BibliotecaJsonRepository;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BibliotecaService {

    private final BibliotecaJsonRepository repository;

    public BibliotecaService(BibliotecaJsonRepository repository) {
        this.repository = repository;
    }

    public Biblioteca cargarBiblioteca() throws IOException {
        return repository.leer();
    }

    public void guardarBiblioteca(Biblioteca biblioteca)
            throws IOException {
        repository.guardar(biblioteca);
    }

    public void agregarUsuario(Biblioteca biblioteca, Usuario usuario) {

        List<Usuario> usuarios = new ArrayList<>(biblioteca.getUsuarios());

        usuarios.add(usuario);

        biblioteca.setUsuarios(usuarios);
    }

    public void agregarLibro(Biblioteca biblioteca, Libro libro) {

        List<Libro> libros = new ArrayList<>(biblioteca.getLibros());

        libros.add(libro);

        biblioteca.setLibros(libros);
    }

    public void registrarPrestamo(
            Biblioteca biblioteca,
            int idUsuario,
            int idLibro,
            LocalDate fechaDevolucion
    ) {

        Usuario usuario = biblioteca.getUsuarios()
                .stream()
                .filter(u -> u.getId() == idUsuario)
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Usuario no encontrado"));

        Libro libro = biblioteca.getLibros()
                .stream()
                .filter(l -> l.getId() == idLibro)
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Libro no encontrado"));

        if (!libro.getEstado().equalsIgnoreCase("disponible")) {
            throw new IllegalArgumentException(
                    "El libro no está disponible");
        }

        Prestamo prestamo = Prestamo.builder()
                .id(generarIdPrestamo(biblioteca))
                .idUsuario(idUsuario)
                .libro(libro)
                .fechaDevolucion(fechaDevolucion)
                .build();

        List<Prestamo> prestamos = new ArrayList<>(
                usuario.getPrestamos()
        );

        prestamos.add(prestamo);

        usuario.setPrestamos(prestamos);

        libro.setEstado("prestado");
    }

    private int generarIdPrestamo(Biblioteca biblioteca) {

        return biblioteca.getUsuarios()
                .stream()
                .flatMap(usuario -> usuario.getPrestamos().stream())
                .mapToInt(Prestamo::getId)
                .max()
                .orElse(0) + 1;
    }
}