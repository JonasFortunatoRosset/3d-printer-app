package br.com.bkd.apiprinterapp.controller;

import br.com.bkd.apiprinterapp.dto.energytariff.request.CreateEnergyTariffRequest;
import br.com.bkd.apiprinterapp.dto.energytariff.request.UpdateEnergyTariffRequest;
import br.com.bkd.apiprinterapp.dto.energytariff.response.CreatedEnergyTariffResponse;
import br.com.bkd.apiprinterapp.dto.energytariff.response.EnergyTariffResponse;
import br.com.bkd.apiprinterapp.service.EnergyTariffService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/energy-tariffs")
public class EnergyTariffController {

    private final EnergyTariffService energyTariffService;

    public EnergyTariffController(EnergyTariffService energyTariffService) {
        this.energyTariffService = energyTariffService;
    }

    @GetMapping
    public Page<EnergyTariffResponse> getAllEnergyTariffs(
            @PageableDefault(size = 10, sort = "validFrom", direction = Sort.Direction.DESC) Pageable pageable) {
        return energyTariffService.getAllEnergyTariffs(pageable);
    }

    @GetMapping("/{id}")
    public EnergyTariffResponse getEnergyTariffById(@PathVariable UUID id) {
        return energyTariffService.getEnergyTariffById(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreatedEnergyTariffResponse createEnergyTariff(
            @RequestBody @Valid CreateEnergyTariffRequest energyTariffDto) {
        return energyTariffService.createEnergyTariff(energyTariffDto);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PutMapping("/{id}")
    public EnergyTariffResponse updateEnergyTariff(@PathVariable UUID id,
                                                   @RequestBody @Valid UpdateEnergyTariffRequest energyTariffDto) {
        return energyTariffService.updateEnergyTariff(id, energyTariffDto);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEnergyTariff(@PathVariable UUID id) {
        energyTariffService.deleteEnergyTariff(id);
    }
}
