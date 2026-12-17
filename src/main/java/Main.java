import model.*;
import repository.BibliotecaJsonRepository;
import service.BibliotecaService;
import streams.OperacionesStreams;

import java.nio.file.Path;
import java.time.LocalDate;

public class Main {

    public static void main(String[] args) {

        try {

            // Carga el JSON desde un archivo y muestra los datos en la consola con un formato legible.
            Path ruta = Path.of("src/main/resources/biblioteca.json");

            BibliotecaJsonRepository repository = new BibliotecaJsonRepository(ruta);
            BibliotecaService bibliotecaService = new BibliotecaService(repository);
            Biblioteca biblioteca = bibliotecaService.cargarBiblioteca();

            System.out.println("Carga el JSON desde un archivo y muestra los datos en la consola con un formato legible.");

            biblioteca.getUsuarios()
                    .forEach(System.out::println);

            biblioteca.getLibros()
                    .forEach(System.out::println);


            // Agrega un nuevo usuario y un nuevo libro.
            Usuario nuevoUsuario = Usuario.builder()
                    .id(3)
                    .nombre("Hugo Muñoz")
                    .correo("hugo.munoz@gmail.com")
                    .build();

            bibliotecaService.agregarUsuario(
                    biblioteca,
                    nuevoUsuario
            );

            Libro nuevoLibro = Libro.builder()
                    .id(103)
                    .titulo("El Hobbit")
                    .autor("J. R. R. Tolkien")
                    .estado("disponible")
                    .build();

            bibliotecaService.agregarLibro(
                    biblioteca,
                    nuevoLibro
            );

            // Registra un préstamo asignando un libro a un usuario.
            bibliotecaService.registrarPrestamo(
                    biblioteca,
                    3,
                    103,
                    LocalDate.now().plusDays(15)
            );

            // Guarda los cambios en el archivo JSON.
            bibliotecaService.guardarBiblioteca(
                    biblioteca
            );

            System.out.println("\nJSON actualizado correctamente.");

            // Operaciones suplementarias con Streams
            OperacionesStreams operaciones = new OperacionesStreams(biblioteca);

            // Listar todos los libros disponibles
            System.out.println("\nListar todos los libros disponibles");

            operaciones.librosDisponibles()
                    .forEach(System.out::println);

            // Buscar libros por autor
            System.out.println("\nBuscar libros por autor");

            operaciones.buscarPorAutor("J. R. R. Tolkien")
                    .forEach(System.out::println);

            // Obtener todos los usuarios con préstamos activos
            System.out.println("\nObtener todos los usuarios con préstamos activos");

            operaciones.usuariosConPrestamos()
                    .forEach(System.out::println);

            // Calcular el número total de préstamos activos
            System.out.println("\nCalcular el número total de préstamos activos");

            System.out.println(
                    operaciones.totalPrestamosActivos()
            );

            // Listar los títulos de libros prestados por un usuario específico
            System.out.println("\nListar los títulos de libros prestados por un usuario específico");

            operaciones.librosPrestadosUsuario(3)
                    .forEach(System.out::println);

            // Validar si hay libros atrasados
            System.out.println("\nValidar si hay libros atrasados");

            operaciones.prestamosVencidos()
                    .forEach(System.out::println);

            // Generar estadísticas sobre préstamos
            // Total de préstamos
            System.out.println("Total de préstamos activos: "+ operaciones.totalLibrosPrestados());

            // Usuario con más préstamos
            operaciones.usuarioConMasPrestamos()
                    .ifPresentOrElse(usuario ->
                                    System.out.println("Usuario con más préstamos: "
                                            + usuario.getNombre() + " (" + usuario.getPrestamos().size()
                                            + " préstamos)"
                            ),
                            () -> System.out.println("No hay usuarios con préstamos activos")
                    );

            // Préstamos por autor
            System.out.println("\nPréstamos por autor:");

            operaciones.prestamosPorAutor()
                    .forEach((autor, cantidad) ->
                            System.out.println(autor + ": " + cantidad + " préstamos")
                    );

            // Eliminar préstamos vencidos automáticamente
            System.out.println("\nEliminar préstamos vencidos automáticamente");

            operaciones.eliminarPrestamosVencidos();

            bibliotecaService.guardarBiblioteca(
                    biblioteca
            );

            System.out.println("Préstamos vencidos eliminados.");


        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}