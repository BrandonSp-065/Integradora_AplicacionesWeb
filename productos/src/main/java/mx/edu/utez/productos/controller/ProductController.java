
package mx.edu.utez.productos.controller;

import jakarta.validation.Valid;

import mx.edu.utez.productos.dto.ProductRequest;
import mx.edu.utez.productos.dto.ProductResponse;
import mx.edu.utez.productos.exception.ResourceNotFoundException;
import mx.edu.utez.productos.model.Product;
import mx.edu.utez.productos.service.ProductService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> findAll() {

        List<ProductResponse> listResponse = new ArrayList<>();

        for (Product p : service.getAll()) {
            listResponse.add(service.toResponse(p));
        }

        return ResponseEntity.ok(listResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getById(
            @PathVariable Long id) {

        Product product = service.findById(id)
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                "Product not found with id: " + id)
                );

        return ResponseEntity.ok(
                service.toResponse(product)
        );
    }

    @PostMapping
    public ResponseEntity<ProductResponse> save(
            @Valid @RequestBody ProductRequest product) {

        Product saved = service.save(
                toEntity(product),
                product.categoryId()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.toResponse(saved));
    }

    private Product toEntity(ProductRequest req) {

        Product product = new Product();

        product.setName(req.name());
        product.setPrice(req.price());
        product.setStock(req.stock());

        return product;
    }
}
