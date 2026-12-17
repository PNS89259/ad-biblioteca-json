package model;

import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Prestamo {

    private int id;
    private int idUsuario;
    private Libro libro;
    private LocalDate fechaDevolucion;
}