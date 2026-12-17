package repository;

import model.Biblioteca;
import util.JsonUtil;

import javax.json.Json;
import javax.json.JsonObject;
import javax.json.JsonReader;
import javax.json.JsonWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class BibliotecaJsonRepository {

    private final Path ruta;

    public BibliotecaJsonRepository(Path ruta) {
        this.ruta = ruta;
    }

    public Biblioteca leer() throws IOException {

        try (var input = Files.newBufferedReader(ruta);
             JsonReader reader = Json.createReader(input)) {

            JsonObject json = reader.readObject();

            return JsonUtil.jsonABiblioteca(json);
        }
    }

    public void guardar(Biblioteca biblioteca) throws IOException {

        JsonObject json = JsonUtil.bibliotecaAJson(biblioteca);

        try (var output = Files.newBufferedWriter(ruta);
             JsonWriter writer = Json.createWriter(output)) {

            writer.writeObject(json);
        }
    }
}