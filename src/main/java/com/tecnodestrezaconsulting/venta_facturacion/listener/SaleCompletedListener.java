package com.tecnodestrezaconsulting.venta_facturacion.listener;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.dto.response.UniDigitalInvoiceResponse;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.service.UniDigitalInvoiceRecordService;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.service.UniDigitalInvoiceService;
import com.tecnodestrezaconsulting.venta_facturacion.events.SaleCompletedEvent;
import com.tecnodestrezaconsulting.venta_facturacion.models.Sale;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.SaleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class SaleCompletedListener {

    private final UniDigitalInvoiceService invoiceService;
    private final UniDigitalInvoiceRecordService recordService;
    private final SaleRepository saleRepository;

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    @Transactional(
            propagation = Propagation.REQUIRES_NEW
    )
    /*public void handleSaleCompleted(
            SaleCompletedEvent event
    ) {

        if (!event.hasUsdTransaction()) {

            log.info(
                    "⏭ Sale {} skipped for UniDigital because it has no USD transaction",
                    event.saleId()
            );

            return;
        }

        try {

            boolean alreadyInvoiced =
                    recordService.existsBySaleId(event.saleId());

            if (alreadyInvoiced) {

                log.info(
                        "⏭ Sale {} already invoiced in UniDigital",
                        event.saleId()
                );

                return;
            }

            Sale sale =
                    saleRepository.findById(event.saleId())
                            .orElseThrow(() ->
                                    new IllegalArgumentException("SALE_NOT_FOUND"));

            UniDigitalInvoiceResponse response =
                    invoiceService.createAndApproveInvoice(sale);

            if (response == null) {

                log.info(
                        "⏭ UniDigital disabled or no response for sale {}",
                        event.saleId()
                );

                return;
            }

            recordService.saveInvoiceResponse(sale, response);

            log.info(
                    "✅ UniDigital invoice created for sale {}",
                    event.saleId()
            );

        } catch (Exception e) {

            log.error(
                    "❌ UniDigital failed for sale {}",
                    event.saleId(),
                    e
            );
        }
    }*/


    public void handleSaleCompleted(SaleCompletedEvent event) {

        if (!event.hasUsdTransaction()) return;

        Sale sale = saleRepository.findById(event.saleId())
                .orElseThrow();

        UniDigitalInvoiceResponse response =
                invoiceService.createAndApproveInvoice(
                        sale,
                        event.context()
                );

        recordService.saveInvoiceResponse(sale, response);
    }
}

