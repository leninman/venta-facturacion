package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.models.AuditLog;
import com.tecnodestrezaconsulting.venta_facturacion.models.Product;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.AuditLogRepository;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeactivateProductService implements IDeactiveProductService{

    private final ProductRepository productRepository;
    private final AuditLogRepository auditLogRepository;

    @Override
    public void deactivateProduct(Long productId, String reason, String username) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado id=" + productId));

        product.setActive(false);
        productRepository.save(product);
        auditLogRepository.save(new AuditLog("PRODUCT", productId, "DELETE", reason, username));

    }


}
