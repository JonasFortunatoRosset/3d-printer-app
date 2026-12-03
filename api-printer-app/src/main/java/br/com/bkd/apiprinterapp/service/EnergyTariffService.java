package br.com.bkd.apiprinterapp.service;

import br.com.bkd.apiprinterapp.dto.energytariff.request.CreateEnergyTariffRequest;
import br.com.bkd.apiprinterapp.dto.energytariff.request.UpdateEnergyTariffRequest;
import br.com.bkd.apiprinterapp.dto.energytariff.response.CreatedEnergyTariffResponse;
import br.com.bkd.apiprinterapp.dto.energytariff.response.EnergyTariffResponse;
import br.com.bkd.apiprinterapp.exception.ConflictException;
import br.com.bkd.apiprinterapp.exception.ResourceNotFoundException;
import br.com.bkd.apiprinterapp.mapper.EnergyTariffMapper;
import br.com.bkd.apiprinterapp.model.EnergyTariff;
import br.com.bkd.apiprinterapp.repository.EnergyTariffRepository;
import br.com.bkd.apiprinterapp.repository.OrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class EnergyTariffService {

    private final EnergyTariffRepository energyTariffRepository;
    private final OrderRepository orderRepository;
    private final EnergyTariffMapper energyTariffMapper;

    public EnergyTariffService(EnergyTariffRepository energyTariffRepository,
                               OrderRepository orderRepository,
                               EnergyTariffMapper energyTariffMapper) {
        this.energyTariffRepository = energyTariffRepository;
        this.orderRepository = orderRepository;
        this.energyTariffMapper = energyTariffMapper;
    }

    @Transactional(readOnly = true)
    public Page<EnergyTariffResponse> getAllEnergyTariffs(Pageable pageable) {
        return energyTariffRepository.findAll(pageable).map(energyTariffMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public EnergyTariffResponse getEnergyTariffById(UUID id) {
        return energyTariffMapper.toResponse(findEnergyTariffById(id));
    }

    @Transactional
    public CreatedEnergyTariffResponse createEnergyTariff(CreateEnergyTariffRequest energyTariffDto) {
        if (energyTariffRepository.existsByValidFrom(energyTariffDto.validFrom())) {
            throw new ConflictException("Já existe uma tarifa com início de vigência nesta data");
        }
        EnergyTariff energyTariff = energyTariffMapper.toEntity(energyTariffDto);
        return energyTariffMapper.toCreatedResponse(energyTariffRepository.save(energyTariff));
    }

    @Transactional
    public EnergyTariffResponse updateEnergyTariff(UUID id, UpdateEnergyTariffRequest energyTariffDto) {
        EnergyTariff energyTariff = findEnergyTariffById(id);

        if (energyTariffRepository.existsByValidFromAndIdNot(energyTariffDto.validFrom(), id)) {
            throw new ConflictException("Já existe uma tarifa com início de vigência nesta data");
        }
        if (orderRepository.existsByEnergyTariffId(id)) {
            throw new ConflictException("A tarifa já foi usada em pedidos e não pode ser alterada");
        }

        energyTariff.setPricePerKwh(energyTariffDto.pricePerKwh());
        energyTariff.setValidFrom(energyTariffDto.validFrom());
        return energyTariffMapper.toResponse(energyTariffRepository.save(energyTariff));
    }

    @Transactional
    public void deleteEnergyTariff(UUID id) {
        EnergyTariff energyTariff = findEnergyTariffById(id);
        if (orderRepository.existsByEnergyTariffId(id)) {
            throw new ConflictException("A tarifa já foi usada em pedidos e não pode ser excluída");
        }
        energyTariffRepository.delete(energyTariff);
    }

    private EnergyTariff findEnergyTariffById(UUID id) {
        return energyTariffRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarifa de energia", id));
    }
}
