package model;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario {

    private int id;
    private String nombre;
    private String correo;

    @Builder.Default
    private List<Prestamo> prestamos = List.of();
}