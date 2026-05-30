package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.*;
import com.tecnodestrezaconsulting.venta_facturacion.models.Product;
import com.tecnodestrezaconsulting.venta_facturacion.models.ProductVariant;
import com.tecnodestrezaconsulting.venta_facturacion.models.VariantAttributeValue;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.ProductRepository;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.VariantAttributeValueRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResponseProductServiceImpl implements IResponseCreateProductService{

    private final ProductRepository productRepository;
    private final VariantAttributeValueRepository vavRepository;

    @Transactional(readOnly = true)
    @Override
    public ProductResponseDto getProductWithVariants(Long idProduct) {
        // 1. Traer producto con variantes
        Product product = productRepository.findByIdWithVariants(idProduct)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        // 2. Cargar manualmente todos los VariantAttributeValue de esas variantes
        List<ProductVariant> variants = new ArrayList<>(product.getVariants());
        List<VariantAttributeValue> allVavs = vavRepository.findByVariantIn(variants);

        // 3. Agrupar por variant e inyectar en cada ProductVariant
        Map<Long, Set<VariantAttributeValue>> grouped = allVavs.stream()
                .collect(Collectors.groupingBy(vav -> vav.getVariant().getId(),
                        Collectors.toSet()));

        for (ProductVariant v : variants) {
            Set<VariantAttributeValue> set = grouped.getOrDefault(v.getId(), Collections.emptySet());
            v.getAttributeValues().clear();
            v.getAttributeValues().addAll(set);
        }

        // DEBUG
        System.out.println("Product ID: " + product.getId());
        for (ProductVariant v : variants) {
            System.out.println("Variant ID: " + v.getId() +
                    " → attributeValues: " + v.getAttributeValues().size());
        }

        // 4. Mapear a DTO
        List<ProductVariantResponseDto> variantDtos = variants.stream().map(variant -> {
            List<AttributeValueResponseDto> attrs = variant.getAttributeValues().stream()
                    .map(vav -> new AttributeValueResponseDto(
                            vav.getAttributeValue().getAttribute().getName(),
                            vav.getAttributeValue().getValue()))
                    .toList();

            return new ProductVariantResponseDto(
                    variant.getId(),
                    variant.getSku(),
                    variant.getStock(),
                    variant.getPrice(),
                    attrs
            );
        }).toList();

        return new ProductResponseDto(
                product.getId(),
                product.getCode(),
                product.getName(),
                product.getDescription(),
                product.isActive(),
                product.getDivision().getName(),
                product.getDepartment().getName(),
                product.getSector().getName(),
                product.getCategory().getName(),
                product.getFamily().getName(),
                product.getSubfamily().getName(),
                product.getProductLine().getName(),
                product.getBrand().getName(),
                product.getUnitOfMeasure().getName(),
                variantDtos
        );
    }

}
