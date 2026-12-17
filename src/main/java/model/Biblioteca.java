package model;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Biblioteca {

    @Builder.Default
    private List<Usuario> usuarios = List.of();

    @Builder.Default
    private List<Libro> libros = List.of();
}