
package mx.edu.utez.productos.service;

import mx.edu.utez.productos.dto.ProductResponse;
import mx.edu.utez.productos.exception.ResourceNotFoundException;
import mx.edu.utez.productos.model.Category;
import mx.edu.utez.productos.model.Product;
import mx.edu.utez.productos.repository.CategoryRepository;
import mx.edu.utez.productos.repository.ProductRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Optional;
import java.util.Map;

@Service
public class ProductService {

    private final ProductRepository repo;
    private final CategoryRepository repoCategory;
    private final RestTemplate restTemplate;

    @Value("${AUX_URL}")
    private String auxUrl;

    public ProductService(
            ProductRepository repo,
            CategoryRepository repoCategory,
            RestTemplate restTemplate) {

        this.repo = repo;
        this.repoCategory = repoCategory;
        this.restTemplate = restTemplate;
    }

    public List<Product> getAll() {
        return repo.findAll();
    }

    public Optional<Product> findById(Long id) {
        return repo.findById(id);
    }

    public Product save(Product product, Long categoryId) {

        Category category = repoCategory.findById(categoryId)
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                "Category not found with id: "
                                        + categoryId)
                );

        product.setCategory(category);

        return repo.save(product);
    }

    public List<Product> findByCategoryId(Long categoryId) {

        if (!repoCategory.existsById(categoryId)) {
            throw new ResourceNotFoundException(
                    "Category not found with id: " + categoryId
            );
        }

        return repo.findByCategoryId(categoryId);
    }

    public ProductResponse toResponse(Product product) {

        Double porcentaje = null;
        Double precioFinal = null;

        try {

            String url = auxUrl
                    + "/api/descuento?precio="
                    + product.getPrice()
                    + "&categoria="
                    + product.getCategory().getName();

            Map respuesta = restTemplate.getForObject(
                    url, Map.class
            );

            if (respuesta != null) {

                porcentaje = ((Number)
                        respuesta.get("porcentaje")).doubleValue();

                precioFinal = ((Number)
                        respuesta.get("precioFinal")).doubleValue();
            }

        } catch (Exception e) {

            porcentaje = null;
            precioFinal = null;
        }

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getStock(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                porcentaje,
                precioFinal
        );
    }
}
