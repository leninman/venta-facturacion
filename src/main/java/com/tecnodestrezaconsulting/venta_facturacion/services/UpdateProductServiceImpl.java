package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.AttributeValueDto;
import com.tecnodestrezaconsulting.venta_facturacion.dto.ProductVariantDto;
import com.tecnodestrezaconsulting.venta_facturacion.dto.UpdateProductRequestDto;
import com.tecnodestrezaconsulting.venta_facturacion.models.*;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UpdateProductServiceImpl implements IUpdateProductService {

    private final ProductRepository productRepository;
    private final DivisionRepository divisionRepository;
    private final DepartmentRepository departmentRepository;
    private final SectorRepository sectorRepository;
    private final CategoryRepository categoryRepository;
    private final AttributeValueRepository attributeValueRepository;
    private final VariantAttributeValueRepository variantAttrValueRepository;
    private final ProductVariantRepository variantRepository;
    private final FamilyRepository familyRepository;
    private final SubfamilyRepository subfamilyRepository;
    private final ProductLineRepository_preli productLineRepository;
    private final BrandRepository brandRepository;
    private final UnitOfMeasureRepository unitOfMeasureRepository;


    @Transactional
    @Override
    public Product updateProduct(UpdateProductRequestDto dto) {


        Product product = productRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + dto.getId()));

        // Actualizar propiedades básicas
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setActive(dto.isActive());

        // Buscar o crear entidades relacionadas por nombre
        product.setDivision(divisionRepository.findById(dto.getDivisionId())
                .orElseThrow(() -> new RuntimeException("División inválida id=" + dto.getDivisionId())));
        product.setDepartment(departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new RuntimeException("Departamento inválido id=" + dto.getDepartmentId())));
        product.setSector(sectorRepository.findById(dto.getSectorId())
                .orElseThrow(() -> new RuntimeException("Sector inválido id=" + dto.getSectorId())));
        product.setCategory(categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Categoría inválida id=" + dto.getCategoryId())));
        product.setFamily(familyRepository.findById(dto.getFamilyId())
                .orElseThrow(() -> new RuntimeException("Familia inválida id=" + dto.getFamilyId())));
        product.setSubfamily(subfamilyRepository.findById(dto.getSubfamilyId())
                .orElseThrow(() -> new RuntimeException("Subfamilia inválida id=" + dto.getSubfamilyId())));
        product.setProductLine(productLineRepository.findById(dto.getProductLineId())
                .orElseThrow(() -> new RuntimeException("Línea de producto inválida id=" + dto.getProductLineId())));
        product.setBrand(brandRepository.findById(dto.getBrandId())
                .orElseThrow(() -> new RuntimeException("Marca inválida id=" + dto.getBrandId())));
        product.setUnitOfMeasure(unitOfMeasureRepository.findById(dto.getUnitOfMeasureId())
                .orElseThrow(() -> new RuntimeException("Unidad de medida inválida id=" + dto.getUnitOfMeasureId())));


        // Variantes actuales
        Set<ProductVariant> currentVariants = product.getVariants();
        Map<String, ProductVariant> currentBySku = currentVariants.stream()
                .collect(Collectors.toMap(ProductVariant::getSku, v -> v));

        Set<ProductVariant> updatedVariants = new HashSet<>();

        for (ProductVariantDto varDto : dto.getVariants()) {
            ProductVariant variant = currentBySku.get(varDto.getSku());

            if (variant != null) {
                // Actualizar existente
                variant.setStock(varDto.getStock());
                variant.setPrice(varDto.getPrice());

                syncVariantAttributesByValueId(variant, varDto.getAttributes());
                currentBySku.remove(varDto.getSku());
            } else {
                // Nueva variante
                variant = new ProductVariant();
                variant.setProduct(product);
                variant.setSku(varDto.getSku());
                variant.setStock(varDto.getStock());
                variant.setPrice(varDto.getPrice());
                variant = variantRepository.save(variant);

                Set<VariantAttributeValue> attrs = buildAttributeValuesByValueId(variant, varDto.getAttributes());
                variant.setAttributeValues(attrs);
                variantAttrValueRepository.saveAll(attrs);
            }

            updatedVariants.add(variant);
        }

        // Eliminar variantes que ya no están
        for (ProductVariant obsolete : currentBySku.values()) {
            variantAttrValueRepository.deleteAll(obsolete.getAttributeValues());
            variantRepository.delete(obsolete);
        }

        product.setVariants(updatedVariants);
        return productRepository.save(product);
    }

    private void syncVariantAttributesByValueId(ProductVariant variant, List<AttributeValueDto> dtoAttrs) {
        Map<Long, VariantAttributeValue> current = variant.getAttributeValues().stream()
                .collect(Collectors.toMap(
                        vav -> vav.getAttributeValue().getId(),
                        vav -> vav
                ));

        Set<VariantAttributeValue> newAttrs = new HashSet<>();

        for (AttributeValueDto attrDto : dtoAttrs) {
            AttributeValue value = attributeValueRepository.findById(attrDto.getAttributeValueId())
                    .orElseThrow(() -> new RuntimeException("Valor de atributo no encontrado con ID: " + attrDto.getAttributeValueId()));

            VariantAttributeValue existing = current.get(attrDto.getAttributeValueId());
            if (existing == null) {
                VariantAttributeValue newVAV = new VariantAttributeValue();
                newVAV.setVariant(variant);
                newVAV.setAttributeValue(value);
                newAttrs.add(newVAV);
            }

            current.remove(attrDto.getAttributeValueId());
        }

        variantAttrValueRepository.deleteAll(current.values());
        variantAttrValueRepository.saveAll(newAttrs);
        variant.getAttributeValues().addAll(newAttrs);
    }

    private Set<VariantAttributeValue> buildAttributeValuesByValueId(ProductVariant variant, List<AttributeValueDto> dtoAttrs) {
        Set<VariantAttributeValue> result = new HashSet<>();

        for (AttributeValueDto attrDto : dtoAttrs) {
            AttributeValue value = attributeValueRepository.findById(attrDto.getAttributeValueId())
                    .orElseThrow(() -> new RuntimeException("Valor de atributo no encontrado con ID: " + attrDto.getAttributeValueId()));

            VariantAttributeValue vav = new VariantAttributeValue();
            vav.setVariant(variant);
            vav.setAttributeValue(value);
            result.add(vav);
        }

        return result;
    }


}





