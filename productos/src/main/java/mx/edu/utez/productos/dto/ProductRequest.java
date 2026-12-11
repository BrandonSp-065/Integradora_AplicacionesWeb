
package mx.edu.utez.productos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record ProductRequest(

        @NotBlank(message = "El nombre es obligatorio")
        @NotNull
        String name,

        @NotNull(message = "El stock es obligatorio")
        @PositiveOrZero
        Integer stock,

        @NotNull(message = "El precio es obligatorio")
        @Positive
        Double price,

        @NotNull(message = "La categoria es obligatoria")
        Long categoryId

) {
}
