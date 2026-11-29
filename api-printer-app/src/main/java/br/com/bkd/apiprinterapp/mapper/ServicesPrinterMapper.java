package br.com.bkd.apiprinterapp.mapper;

import br.com.bkd.apiprinterapp.dto.servicesprinter.request.CreateServicesPrinterRequest;
import br.com.bkd.apiprinterapp.dto.servicesprinter.response.CreatedServicesPrinterResponse;
import br.com.bkd.apiprinterapp.dto.servicesprinter.response.ServicesPrinterResponse;
import br.com.bkd.apiprinterapp.model.ServicesPrinter;
import org.springframework.stereotype.Component;

@Component
public class ServicesPrinterMapper {

    public ServicesPrinter toEntity(CreateServicesPrinterRequest servicesPrinterDto) {
        ServicesPrinter servicesPrinter = new ServicesPrinter();
        servicesPrinter.setName(servicesPrinterDto.name().trim());
        servicesPrinter.setDescription(servicesPrinterDto.description());
        servicesPrinter.setPricePerHour(servicesPrinterDto.pricePerHour());
        servicesPrinter.setActive(servicesPrinterDto.active() == null || servicesPrinterDto.active());
        return servicesPrinter;
    }

    public CreatedServicesPrinterResponse toCreatedResponse(ServicesPrinter servicesPrinter) {
        return new CreatedServicesPrinterResponse(
                servicesPrinter.getId(),
                servicesPrinter.getName(),
                servicesPrinter.getDescription(),
                servicesPrinter.getPricePerHour(),
                servicesPrinter.getActive());
    }

    public ServicesPrinterResponse toResponse(ServicesPrinter servicesPrinter) {
        return new ServicesPrinterResponse(
                servicesPrinter.getId(),
                servicesPrinter.getName(),
                servicesPrinter.getDescription(),
                servicesPrinter.getPricePerHour(),
                servicesPrinter.getActive());
    }
}
