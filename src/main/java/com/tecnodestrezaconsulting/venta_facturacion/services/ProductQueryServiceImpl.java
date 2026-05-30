package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.AttributeValueResponseDto;
import com.tecnodestrezaconsulting.venta_facturacion.dto.ProductResponseDto;
import com.tecnodestrezaconsulting.venta_facturacion.dto.ProductVariantResponseDto;
import com.tecnodestrezaconsulting.venta_facturacion.models.Product;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.*;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductQueryServiceImpl implements IProductQueryService{

    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    @Override
    public List<ProductResponseDto> searchProducts(Long id, String filter) {
        List<Product> products = productRepository.searchByNameDescriptionOrCode(filter);

        return products.stream().map(product -> {
            List<ProductVariantResponseDto> variantDtos = product.getVariants().stream().map(variant -> {
                List<AttributeValueResponseDto> attributes = variant.getAttributeValues().stream().map(vav ->
                        new AttributeValueResponseDto(
                                vav.getAttributeValue().getAttribute().getName(),
                                vav.getAttributeValue().getValue()
                        )
                ).toList();

                return new ProductVariantResponseDto(
                        variant.getId(),
                        variant.getSku(),
                        variant.getStock(),
                        variant.getPrice(),
                        attributes
                );
            }).toList();

            return new ProductResponseDto(
                    product.getId(),
                    product.getCode(),
                    product.getName(),
                    product.getDescription(),
                    product.isActive(),
                    product.getDivision() != null ? product.getDivision().getName() : null,
                    product.getDepartment() != null ? product.getDepartment().getName() : null,
                    product.getSector() != null ? product.getSector().getName() : null,
                    product.getCategory() != null ? product.getCategory().getName() : null,
                    product.getFamily() != null ? product.getFamily().getName() : null,
                    product.getSubfamily() != null ? product.getSubfamily().getName() : null,
                    product.getProductLine() != null ? product.getProductLine().getName() : null,
                    product.getBrand() != null ? product.getBrand().getName() : null,
                    product.getUnitOfMeasure() != null ? product.getUnitOfMeasure().getName() : null,
                    variantDtos
            );
        }).toList();
    }


}
