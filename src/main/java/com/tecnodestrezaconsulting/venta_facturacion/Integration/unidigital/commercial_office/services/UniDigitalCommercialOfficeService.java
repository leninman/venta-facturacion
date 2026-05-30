package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.commercial_office.services;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.commercial_office.dto.response.UniDigitalCommercialOfficeDto;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.commercial_office.dto.response.UniDigitalCommercialOfficeResponse;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.commercial_office.models.CommercialOffice;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.commercial_office.repositories.CommercialOfficeRepository;
import com.tecnodestrezaconsulting.venta_facturacion.models.CompanySettings;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.CompanySettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UniDigitalCommercialOfficeService {

    private final WebClient uniDigitalWebClient;
    private final CompanySettingsRepository companySettingsRepository;
    private final CommercialOfficeRepository commercialOfficeRepository;

    @Transactional
    public List<CommercialOffice> syncCommercialOffices(String accessToken) {

        /*UniDigitalCommercialOfficeResponse response = uniDigitalWebClient
                .get()
                .uri("/commercialOffice")
                .retrieve()
                .bodyToMono(UniDigitalCommercialOfficeResponse.class)
                .block();*/
        UniDigitalCommercialOfficeResponse response = uniDigitalWebClient
                .get()
                .uri("/commercialOffice")
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve()
                .bodyToMono(UniDigitalCommercialOfficeResponse.class)
                .block();

        if (response == null ||
                response.getResult() == null ||
                response.getResult().getResult() == null) {
            throw new IllegalArgumentException("COMMERCIAL_OFFICE_RESPONSE_INVALID");
        }

        CompanySettings companySettings = companySettingsRepository
                .findFirstByOrderByIdAsc()
                .orElseThrow(() -> new IllegalArgumentException("COMPANY_SETTINGS_NOT_FOUND"));

        List<UniDigitalCommercialOfficeDto> remoteOffices = response.getResult().getResult();

        Set<String> receivedStrongIds = new HashSet<>();
        List<CommercialOffice> savedOffices = new ArrayList<>();

        for (UniDigitalCommercialOfficeDto dto : remoteOffices) {

            receivedStrongIds.add(dto.getStrongId());

            CommercialOffice office = commercialOfficeRepository
                    .findByStrongId(dto.getStrongId())
                    .orElseGet(CommercialOffice::new);

            office.setRemoteId(dto.getId());
            office.setStrongId(dto.getStrongId());
            office.setName(dto.getName());
            office.setAddress(dto.getAddress());
            office.setMunicipality(dto.getMunicipality());
            office.setState(dto.getState());
            office.setSourceCreatedAt(dto.getCreated());
            office.setSourceCreatedBy(dto.getCreatedBy());
            office.setCompanySettings(companySettings);

            savedOffices.add(commercialOfficeRepository.save(office));
        }

        // Opcional: borrar del catálogo local las oficinas que ya no vengan en UniDigital
        List<CommercialOffice> existingOffices =
                commercialOfficeRepository.findByCompanySettings_Id(companySettings.getId());

        for (CommercialOffice office : existingOffices) {
            if (office.getStrongId() != null && !receivedStrongIds.contains(office.getStrongId())) {
                commercialOfficeRepository.delete(office);
            }
        }

        return savedOffices;
    }
}
