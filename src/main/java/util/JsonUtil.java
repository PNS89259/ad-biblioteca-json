package util;

import model.*;

import javax.json.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class JsonUtil {

    public static Biblioteca jsonABiblioteca(JsonObject json) {

        List<Libro> libros = json.getJsonArray("libros")
                .stream()
                .map(JsonValue::asJsonObject)
                .map(JsonUtil::jsonALibro)
                .toList();

        List<Usuario> usuarios = json.getJsonArray("usuarios")
                .stream()
                .map(JsonValue::asJsonObject)
                .map(JsonUtil::jsonAUsuario)
                .toList();

        return Biblioteca.builder()
                .usuarios(usuarios)
                .libros(libros)
                .build();
    }

    private static Usuario jsonAUsuario(JsonObject json) {

        List<Prestamo> prestamos = Optional
                .ofNullable(json.getJsonArray("prestamos"))
                .orElse(Json.createArrayBuilder().build())
                .stream()
                .map(JsonValue::asJsonObject)
                .map(prestamo -> jsonAPrestamo(prestamo, json.getInt("id")))
                .toList();

        return Usuario.builder()
                .id(json.getInt("id"))
                .nombre(json.getString("nombre"))
                .correo(json.getString("correo"))
                .prestamos(prestamos)
                .build();
    }

    private static Prestamo jsonAPrestamo(
            JsonObject json,
            int idUsuario
    ) {

        return Prestamo.builder()
                .id(json.getInt("id"))
                .idUsuario(idUsuario)
                .libro(jsonALibro(json.getJsonObject("libro")))
                .fechaDevolucion(
                        LocalDate.parse(json.getString("fechaDevolucion"))
                )
                .build();
    }

    private static Libro jsonALibro(JsonObject json) {

        return Libro.builder()
                .id(json.getInt("id"))
                .titulo(json.getString("titulo"))
                .autor(json.getString("autor"))
                .estado(json.getString("estado", "disponible"))
                .build();
    }

    public static JsonObject bibliotecaAJson(Biblioteca biblioteca) {

        JsonArrayBuilder usuariosBuilder = Json.createArrayBuilder();

        biblioteca.getUsuarios()
                .stream()
                .map(JsonUtil::usuarioAJson)
                .forEach(usuariosBuilder::add);

        JsonArray usuarios = usuariosBuilder.build();


        JsonArrayBuilder librosBuilder = Json.createArrayBuilder();

        biblioteca.getLibros()
                .stream()
                .map(JsonUtil::libroAJson)
                .forEach(librosBuilder::add);

        JsonArray libros = librosBuilder.build();


        return Json.createObjectBuilder()
                .add("usuarios", usuarios)
                .add("libros", libros)
                .build();
    }

    private static JsonObject usuarioAJson(Usuario usuario) {

        JsonArrayBuilder prestamosBuilder = Json.createArrayBuilder();

        usuario.getPrestamos()
                .stream()
                .map(JsonUtil::prestamoAJson)
                .forEach(prestamosBuilder::add);

        JsonArray prestamos = prestamosBuilder.build();

        return Json.createObjectBuilder()
                .add("id", usuario.getId())
                .add("nombre", usuario.getNombre())
                .add("correo", usuario.getCorreo())
                .add("prestamos", prestamos)
                .build();
    }

    private static JsonObject prestamoAJson(Prestamo prestamo) {

        return Json.createObjectBuilder()
                .add("id", prestamo.getId())
                .add("libro", libroAJsonSinEstado(prestamo.getLibro()))
                .add("fechaDevolucion",
                        prestamo.getFechaDevolucion().toString())
                .build();
    }

    private static JsonObject libroAJsonSinEstado(Libro libro) {

        return Json.createObjectBuilder()
                .add("id", libro.getId())
                .add("titulo", libro.getTitulo())
                .add("autor", libro.getAutor())
                .build();
    }

    private static JsonObject libroAJson(Libro libro) {

        return Json.createObjectBuilder()
                .add("id", libro.getId())
                .add("titulo", libro.getTitulo())
                .add("autor", libro.getAutor())
                .add("estado", libro.getEstado())
                .build();
    }
}