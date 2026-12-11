
package mx.edu.utez.productos.controller;

import jakarta.validation.Valid;

import mx.edu.utez.productos.dto.CategoryRequest;
import mx.edu.utez.productos.dto.CategoryResponse;
import mx.edu.utez.productos.dto.ProductResponse;
import mx.edu.utez.productos.exception.ResourceNotFoundException;
import mx.edu.utez.productos.model.Category;
import mx.edu.utez.productos.model.Product;
import mx.edu.utez.productos.service.CategoryService;
import mx.edu.utez.productos.service.ProductService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService service;
    private final ProductService productService;

    public CategoryController(
            CategoryService service,
            ProductService productService) {

        this.service = service;
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<List<CategoryResponse>> findAll() {

        List<CategoryResponse> listResponse = new ArrayList<>();

        for (Category c : service.getAll()) {
            listResponse.add(toResponse(c));
        }

        return ResponseEntity.ok(listResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getById(
            @PathVariable Long id) {

        Category category = service.findById(id)
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                "Category not found with id: " + id)
                );

        return ResponseEntity.ok(toResponse(category));
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> save(
            @Valid @RequestBody CategoryRequest request) {

        Category saved = service.save(toEntity(request));

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(saved));
    }

    @GetMapping("/{id}/products")
    public ResponseEntity<List<ProductResponse>> getProducts(
            @PathVariable Long id) {

        List<ProductResponse> listResponse = new ArrayList<>();

        for (Product p : productService.findByCategoryId(id)) {

            listResponse.add(productService.toResponse(p));

        }

        return ResponseEntity.ok(listResponse);
    }

    private CategoryResponse toResponse(Category category) {

        return new CategoryResponse(
                category.getId(),
                category.getName()
        );
    }

    private Category toEntity(CategoryRequest req) {

        Category category = new Category();

        category.setName(req.name());

        return category;
    }
}
