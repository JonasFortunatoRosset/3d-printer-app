package br.com.bkd.apiprinterapp.service;

import br.com.bkd.apiprinterapp.dto.servicesprinter.request.CreateServicesPrinterRequest;
import br.com.bkd.apiprinterapp.dto.servicesprinter.request.UpdateServicesPrinterRequest;
import br.com.bkd.apiprinterapp.dto.servicesprinter.response.CreatedServicesPrinterResponse;
import br.com.bkd.apiprinterapp.dto.servicesprinter.response.ServicesPrinterResponse;
import br.com.bkd.apiprinterapp.exception.ConflictException;
import br.com.bkd.apiprinterapp.exception.ResourceNotFoundException;
import br.com.bkd.apiprinterapp.mapper.ServicesPrinterMapper;
import br.com.bkd.apiprinterapp.model.ServicesPrinter;
import br.com.bkd.apiprinterapp.repository.ServicesPrinterRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ServicesPrinterService {

    private final ServicesPrinterRepository servicesPrinterRepository;
    private final ServicesPrinterMapper servicesPrinterMapper;

    public ServicesPrinterService(ServicesPrinterRepository servicesPrinterRepository,
                                  ServicesPrinterMapper servicesPrinterMapper) {
        this.servicesPrinterRepository = servicesPrinterRepository;
        this.servicesPrinterMapper = servicesPrinterMapper;
    }

    @Transactional(readOnly = true)
    public Page<ServicesPrinterResponse> getAllServicesPrinters(String name, Boolean active, Pageable pageable) {
        String nameFilter = name == null ? "" : name.trim();
        return servicesPrinterRepository.search(nameFilter, active, pageable)
                .map(servicesPrinterMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public ServicesPrinterResponse getServicesPrinterById(UUID id) {
        return servicesPrinterMapper.toResponse(findServicesPrinterById(id));
    }

    @Transactional
    public CreatedServicesPrinterResponse createServicesPrinter(CreateServicesPrinterRequest servicesPrinterDto) {
        if (servicesPrinterRepository.existsByNameIgnoreCase(servicesPrinterDto.name().trim())) {
            throw new ConflictException("Já existe um serviço com este nome");
        }
        ServicesPrinter servicesPrinter = servicesPrinterMapper.toEntity(servicesPrinterDto);
        return servicesPrinterMapper.toCreatedResponse(servicesPrinterRepository.save(servicesPrinter));
    }

    @Transactional
    public ServicesPrinterResponse updateServicesPrinter(UUID id, UpdateServicesPrinterRequest servicesPrinterDto) {
        ServicesPrinter servicesPrinter = findServicesPrinterById(id);

        if (servicesPrinterRepository.existsByNameIgnoreCaseAndIdNot(servicesPrinterDto.name().trim(), id)) {
            throw new ConflictException("Já existe um serviço com este nome");
        }

        servicesPrinter.setName(servicesPrinterDto.name().trim());
        servicesPrinter.setDescription(servicesPrinterDto.description());
        servicesPrinter.setPricePerHour(servicesPrinterDto.pricePerHour());
        if (servicesPrinterDto.active() != null) {
            servicesPrinter.setActive(servicesPrinterDto.active());
        }
        return servicesPrinterMapper.toResponse(servicesPrinterRepository.save(servicesPrinter));
    }

    @Transactional
    public void deleteServicesPrinter(UUID id) {
        ServicesPrinter servicesPrinter = findServicesPrinterById(id);
        servicesPrinterRepository.delete(servicesPrinter);
    }

    private ServicesPrinter findServicesPrinterById(UUID id) {
        return servicesPrinterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Serviço", id));
    }
}
