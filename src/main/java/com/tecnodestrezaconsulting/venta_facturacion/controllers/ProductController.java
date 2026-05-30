package com.tecnodestrezaconsulting.venta_facturacion.controllers;

import com.tecnodestrezaconsulting.venta_facturacion.dto.CreateProductRequestDto;
import com.tecnodestrezaconsulting.venta_facturacion.dto.DeactivateProductRequestDto;
import com.tecnodestrezaconsulting.venta_facturacion.dto.ProductResponseDto;
import com.tecnodestrezaconsulting.venta_facturacion.dto.UpdateProductRequestDto;
import com.tecnodestrezaconsulting.venta_facturacion.models.Product;
import com.tecnodestrezaconsulting.venta_facturacion.services.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "http://127.0.0.1:5500")
@RequiredArgsConstructor
public class ProductController {

    private final ICreateProductService productService;
    private final IResponseCreateProductService responseService;
    private final IProductQueryService productQueryService;
    private final IUpdateProductService updateProductService;
    private final IDeactiveProductService deactivateProductService;

    @PostMapping("/create")
    public ResponseEntity<ProductResponseDto> createProduct(@RequestBody CreateProductRequestDto dto) {

        Product created = productService.createProductWithVariantsOrBase(dto);
        ProductResponseDto responseDto = responseService.getProductWithVariants(created.getId());
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProductResponseDto>> searchProducts(@RequestParam String filter) {
        List<ProductResponseDto> results = productQueryService.searchProducts(null, filter);
        return ResponseEntity.ok(results);
    }


    @PutMapping("/update")

    public ResponseEntity<ProductResponseDto> updateProduct(
            @RequestBody UpdateProductRequestDto dto
    ) {
        updateProductService.updateProduct(dto);
        ProductResponseDto responseDto = responseService.getProductWithVariants(dto.getId());
        return ResponseEntity.ok(responseDto);
    }

    @PostMapping("/deactivate")
    public ResponseEntity<Void> deactivateProduct(@RequestBody DeactivateProductRequestDto request) {
        deactivateProductService.deactivateProduct(
                request.getProductId(),
                request.getReason(),
                request.getUsername()
        );
        return ResponseEntity.noContent().build();
    }
}



