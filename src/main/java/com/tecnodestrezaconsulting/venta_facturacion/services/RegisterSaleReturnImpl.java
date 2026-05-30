package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.InventoryEntryDTO;
import com.tecnodestrezaconsulting.venta_facturacion.dto.SaleReturnDTO;
import com.tecnodestrezaconsulting.venta_facturacion.dto.SaleReturnItemDTO;
import com.tecnodestrezaconsulting.venta_facturacion.models.*;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RegisterSaleReturnImpl implements IRegisterSaleReturn {


    private final ProductRepository productRepo;
    private final ProductVariantRepository variantRepo;
    private final SaleRepository saleRepo;
    private final CustomerRepository customerRepo;
    //private final IInventoryServiceProductList inventoryService;
    private final SaleReturnRepository saleReturnRepo;
    private final SaleReturnItemRepository saleReturnItemRepo;


    @Transactional
    @Override
    public SaleReturn registerSaleReturn(SaleReturnDTO dto) {
        Sale sale = saleRepo.findById(dto.getSaleId())
                .orElseThrow(() -> new IllegalArgumentException("Venta no encontrada"));

        Customer customer = customerRepo.findById(dto.getCustomerId())
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));

        SaleReturn saleReturn = new SaleReturn();
        saleReturn.setSale(sale);
        saleReturn.setCustomer(customer);
        saleReturn.setDate(dto.getDate() != null ? dto.getDate() : LocalDate.now());
        saleReturn.setReference(dto.getReference());
        saleReturn.setTotalAmount(BigDecimal.ZERO); // Se recalcula más abajo

        saleReturnRepo.save(saleReturn);

        BigDecimal total = BigDecimal.ZERO;
        List<InventoryEntryDTO> inventoryEntries = new ArrayList<>();

        for (SaleReturnItemDTO itemDTO : dto.getItems()) {
            Product product = productRepo.findById(itemDTO.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));

            ProductVariant variant = variantRepo.findById(itemDTO.getVariantId())
                    .orElseThrow(() -> new IllegalArgumentException("Variante no encontrada"));

            SaleReturnItem item = new SaleReturnItem();
            item.setSaleReturn(saleReturn);
            item.setProduct(product);
            item.setVariant(variant);
            item.setQuantity(itemDTO.getQuantity());
            item.setUnitPrice(itemDTO.getUnitPrice());
            item.setTotalPrice(itemDTO.getQuantity().multiply(itemDTO.getUnitPrice()));

            saleReturnItemRepo.save(item); // ✅ Se guarda el item

            // Preparamos entrada de inventario
            InventoryEntryDTO entryDTO = new InventoryEntryDTO();
            entryDTO.setProductId(product.getId());
            entryDTO.setVariantId(variant.getId());
            entryDTO.setQuantity(itemDTO.getQuantity());
            entryDTO.setUnitCost(itemDTO.getUnitPrice()); // Puede ser también el costo anterior si lo manejas así
            entryDTO.setReference("Devolución venta " + saleReturn.getId());
            entryDTO.setSubtype(InventorySubtype.SALE_RETURN);
            entryDTO.setDate(dto.getDate());

            inventoryEntries.add(entryDTO);

            total = total.add(item.getTotalPrice());
        }

        saleReturn.setTotalAmount(total);
        saleReturnRepo.save(saleReturn);
        //inventoryService.registerInventoryEntry(inventoryEntries); // ✅ Se registra entrada al inventario

        return saleReturn;
    }

}

