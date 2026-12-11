
package mx.edu.utez.productos.dto;

public record ProductResponse(

        Long id,
        String name,
        double price,
        int stock,
        Long categoryId,
        String categoryName,
        Double porcentaje,
        Double precioFinal

) {
}
