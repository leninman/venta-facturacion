package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.AttributeValueDto;
import com.tecnodestrezaconsulting.venta_facturacion.dto.CreateProductRequestDto;
import com.tecnodestrezaconsulting.venta_facturacion.dto.ProductVariantDto;
import com.tecnodestrezaconsulting.venta_facturacion.models.*;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


@Service
@RequiredArgsConstructor
public class CreateProductServiceImpl implements ICreateProductService {

    private final ProductRepository productRepository;
    private final ProductVariantRepository_preli variantRepository;
    private final VariantAttributeValueRepository variantAttrValueRepository;
    private final DivisionRepository divisionRepository;
    private final DepartmentRepository departmentRepository;
    private final SectorRepository sectorRepository;
    private final CategoryRepository categoryRepository;
    private final FamilyRepository familyRepository;
    private final SubfamilyRepository subfamilyRepository;
    private final ProductLineRepository_preli productLineRepository;
    private final BrandRepository brandRepository;
    private final UnitOfMeasureRepository unitOfMeasureRepository;
    private final AttributeRepository attributeRepository;
    private final AttributeValueRepository attributeValueRepository;
    //private final IInventoryService inventoryService;

    /*@Transactional
    @Override
    public Product createProductWithVariantsOrBase(CreateProductRequestDto dto) {
        Product product = new Product();
        product.setCode(dto.getCode());
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setDivision(divisionRepository.findById(dto.getDivisionId()).orElse(null));
        product.setDepartment(departmentRepository.findById(dto.getDepartmentId()).orElse(null));
        product.setSector(sectorRepository.findById(dto.getSectorId()).orElse(null));
        product.setCategory(categoryRepository.findById(dto.getCategoryId()).orElse(null));
        product.setFamily(familyRepository.findById(dto.getFamilyId()).orElse(null));
        product.setSubfamily(subfamilyRepository.findById(dto.getSubfamilyId()).orElse(null));
        product.setProductLine(productLineRepository.findById(dto.getProductLineId()).orElse(null));
        product.setBrand(brandRepository.findById(dto.getBrandId()).orElse(null));
        product.setUnitOfMeasure(unitOfMeasureRepository.findById(dto.getUnitOfMeasureId()).orElse(null));
        product.setActive(true);

        Product savedProduct = productRepository.save(product);

        Set<ProductVariant> savedVariants = new HashSet<>();

        if (dto.getVariants() == null || dto.getVariants().isEmpty()) {
            // Crear una variante base sin atributos
            ProductVariant baseVariant = new ProductVariant();
            baseVariant.setProduct(savedProduct);
            baseVariant.setSku(dto.getCode()); // puede ser el mismo código
            baseVariant.setPrice(dto.getPrice());
            baseVariant.setStock(dto.getStock());
            baseVariant.setUnitCost(dto.getUnitCost());
            ProductVariant savedVariant = variantRepository.save(baseVariant);
            savedVariants.add(savedVariant);
        } else {
            for (ProductVariantDto varDto : dto.getVariants()) {
                ProductVariant variant = new ProductVariant();
                variant.setProduct(savedProduct);
                variant.setSku(varDto.getSku());
                variant.setPrice(varDto.getPrice());
                variant.setStock(varDto.getStock());
                variant.setUnitCost(varDto.getUnitCost());
                ProductVariant savedVariant = variantRepository.save(variant);
                savedVariants.add(savedVariant);

                for (AttributeValueDto attrDto : varDto.getAttributes()) {
                    Attribute attribute = attributeRepository.findById(attrDto.getAttributeId())
                            .orElseThrow(() -> new RuntimeException("Atributo no encontrado"));

                    AttributeValue value = attributeValueRepository.findById(attrDto.getAttributeValueId())
                            .orElseThrow(() -> new RuntimeException("Valor de atributo no encontrado"));

                    VariantAttributeValue vav = new VariantAttributeValue();
                    vav.setVariant(variant);
                    vav.setAttributeValue(value);
                    variantAttrValueRepository.save(vav);
                }
            }
        }

        // Actualizar el set de variantes del producto en memoria con las entidades guardadas
        savedProduct.setVariants(savedVariants);

        // Obtener las variantes asociadas
        List<ProductVariant> listVariant = variantRepository.findByProductId(savedProduct.getId());
        for (ProductVariant variant : listVariant) {
            System.out.println("Variant ID: " + variant.getId());
            System.out.println("SKU: " + variant.getSku());
            System.out.println("Stock: " + variant.getStock());
            System.out.println("Unit Cost: " + variant.getUnitCost());
            System.out.println("Price: " + variant.getPrice());
            System.out.println("---------");
        }

        return savedProduct;
    }*/

    @Transactional
    @Override
    public Product createProductWithVariantsOrBase(CreateProductRequestDto dto) {

        // ================================
        // 1. CREACIÓN DEL PRODUCTO BASE
        // ================================
        Product product = new Product();
        product.setCode(dto.getCode());
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());

        product.setDivision(divisionRepository.findById(dto.getDivisionId()).orElse(null));
        product.setDepartment(departmentRepository.findById(dto.getDepartmentId()).orElse(null));
        product.setSector(sectorRepository.findById(dto.getSectorId()).orElse(null));
        product.setCategory(categoryRepository.findById(dto.getCategoryId()).orElse(null));
        product.setFamily(familyRepository.findById(dto.getFamilyId()).orElse(null));
        product.setSubfamily(subfamilyRepository.findById(dto.getSubfamilyId()).orElse(null));
        product.setProductLine(productLineRepository.findById(dto.getProductLineId()).orElse(null));
        product.setBrand(brandRepository.findById(dto.getBrandId()).orElse(null));
        product.setUnitOfMeasure(unitOfMeasureRepository.findById(dto.getUnitOfMeasureId()).orElse(null));

        product.setActive(true);

        // ==========================================================
        // 🔥 FIX 1: SETEAR CORRECTAMENTE hasVariants ANTES DE GUARDAR
        // ==========================================================
        boolean hasVariants = dto.getVariants() != null && !dto.getVariants().isEmpty();
        product.setHasVariants(hasVariants);

        // Guardamos el producto
        Product savedProduct = productRepository.save(product);

        Set<ProductVariant> savedVariants = new HashSet<>();

        // ==========================================
        // 2. CREACIÓN DE VARIANTES DEL PRODUCTO
        // ==========================================
        if (!hasVariants) {

            // ==========================================================
            // 🔥 FIX 2: CASO PRODUCTO SIMPLE (SIN VARIANTES)
            // Se crea una variante base automáticamente
            // ==========================================================
            ProductVariant baseVariant = new ProductVariant();
            baseVariant.setProduct(savedProduct);
            baseVariant.setSku(dto.getCode());
            baseVariant.setPrice(dto.getPrice());
            baseVariant.setStock(dto.getStock());
            baseVariant.setUnitCost(dto.getUnitCost());

            ProductVariant savedVariant = variantRepository.save(baseVariant);
            savedVariants.add(savedVariant);

        } else {

            // ==========================================================
            // 🔥 CASO PRODUCTO CON VARIANTES
            // ==========================================================
            for (ProductVariantDto varDto : dto.getVariants()) {

                ProductVariant variant = new ProductVariant();
                variant.setProduct(savedProduct);
                variant.setSku(varDto.getSku());
                variant.setPrice(varDto.getPrice());
                variant.setStock(varDto.getStock());
                variant.setUnitCost(varDto.getUnitCost());

                ProductVariant savedVariant = variantRepository.save(variant);
                savedVariants.add(savedVariant);

                // ==========================================
                // 🔥 ASOCIACIÓN DE ATRIBUTOS POR VARIANTE
                // ==========================================
                for (AttributeValueDto attrDto : varDto.getAttributes()) {

                    Attribute attribute = attributeRepository.findById(attrDto.getAttributeId())
                            .orElseThrow(() -> new RuntimeException("Atributo no encontrado"));

                    AttributeValue value = attributeValueRepository.findById(attrDto.getAttributeValueId())
                            .orElseThrow(() -> new RuntimeException("Valor de atributo no encontrado"));

                    VariantAttributeValue vav = new VariantAttributeValue();
                    vav.setVariant(variant);
                    vav.setAttributeValue(value);

                    variantAttrValueRepository.save(vav);
                }
            }
        }

        // ==========================================================
        // 🔥 FIX 3: SINCRONIZAR RELACIÓN EN MEMORIA (IMPORTANTE)
        // ==========================================================
        savedProduct.setVariants(savedVariants);

        // ==========================================================
        // 🔥 FIX 4 (OPCIONAL): DEBUG DE VARIANTES
        // ==========================================================
        List<ProductVariant> listVariant =
                variantRepository.findByProductId(savedProduct.getId());

        for (ProductVariant variant : listVariant) {
            System.out.println("Variant ID: " + variant.getId());
            System.out.println("SKU: " + variant.getSku());
            System.out.println("Stock: " + variant.getStock());
            System.out.println("Unit Cost: " + variant.getUnitCost());
            System.out.println("Price: " + variant.getPrice());
            System.out.println("---------");
        }

        // ==========================================================
        // 🔥 FIX 5 (OPCIONAL): INTEGRACIÓN INVENTARIO
        // ==========================================================
    /*
    List<Long> listVariantIds = listVariant.stream()
            .map(ProductVariant::getId)
            .collect(Collectors.toList());

    inventoryService.registerEntry(
            savedProduct.getId(),
            listVariantIds,
            "CREATION",
            "INITIAL_LOAD"
    );
    */

        return savedProduct;
    }

}
