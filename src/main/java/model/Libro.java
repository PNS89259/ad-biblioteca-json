package model;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Libro {

    private int id;
    private String titulo;
    private String autor;
    private String estado;
}