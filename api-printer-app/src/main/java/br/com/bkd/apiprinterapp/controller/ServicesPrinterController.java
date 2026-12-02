package br.com.bkd.apiprinterapp.controller;

import br.com.bkd.apiprinterapp.dto.servicesprinter.request.CreateServicesPrinterRequest;
import br.com.bkd.apiprinterapp.dto.servicesprinter.request.UpdateServicesPrinterRequest;
import br.com.bkd.apiprinterapp.dto.servicesprinter.response.CreatedServicesPrinterResponse;
import br.com.bkd.apiprinterapp.dto.servicesprinter.response.ServicesPrinterResponse;
import br.com.bkd.apiprinterapp.service.ServicesPrinterService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/services")
public class ServicesPrinterController {

    private final ServicesPrinterService servicesPrinterService;

    public ServicesPrinterController(ServicesPrinterService servicesPrinterService) {
        this.servicesPrinterService = servicesPrinterService;
    }

    @GetMapping
    public Page<ServicesPrinterResponse> getAllServicesPrinters(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Boolean active,
            @PageableDefault(size = 10, sort = "name") Pageable pageable) {
        return servicesPrinterService.getAllServicesPrinters(name, active, pageable);
    }

    @GetMapping("/{id}")
    public ServicesPrinterResponse getServicesPrinterById(@PathVariable UUID id) {
        return servicesPrinterService.getServicesPrinterById(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreatedServicesPrinterResponse createServicesPrinter(
            @RequestBody @Valid CreateServicesPrinterRequest servicesPrinterDto) {
        return servicesPrinterService.createServicesPrinter(servicesPrinterDto);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PutMapping("/{id}")
    public ServicesPrinterResponse updateServicesPrinter(
            @PathVariable UUID id,
            @RequestBody @Valid UpdateServicesPrinterRequest servicesPrinterDto) {
        return servicesPrinterService.updateServicesPrinter(id, servicesPrinterDto);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteServicesPrinter(@PathVariable UUID id) {
        servicesPrinterService.deleteServicesPrinter(id);
    }
}
