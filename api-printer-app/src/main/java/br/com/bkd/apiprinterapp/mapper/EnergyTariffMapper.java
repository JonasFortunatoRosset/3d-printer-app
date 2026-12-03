package br.com.bkd.apiprinterapp.mapper;

import br.com.bkd.apiprinterapp.dto.energytariff.request.CreateEnergyTariffRequest;
import br.com.bkd.apiprinterapp.dto.energytariff.response.CreatedEnergyTariffResponse;
import br.com.bkd.apiprinterapp.dto.energytariff.response.EnergyTariffResponse;
import br.com.bkd.apiprinterapp.model.EnergyTariff;
import org.springframework.stereotype.Component;

@Component
public class EnergyTariffMapper {

    public EnergyTariff toEntity(CreateEnergyTariffRequest energyTariffDto) {
        EnergyTariff energyTariff = new EnergyTariff();
        energyTariff.setPricePerKwh(energyTariffDto.pricePerKwh());
        energyTariff.setValidFrom(energyTariffDto.validFrom());
        return energyTariff;
    }

    public CreatedEnergyTariffResponse toCreatedResponse(EnergyTariff energyTariff) {
        return new CreatedEnergyTariffResponse(
                energyTariff.getId(),
                energyTariff.getPricePerKwh(),
                energyTariff.getValidFrom());
    }

    public EnergyTariffResponse toResponse(EnergyTariff energyTariff) {
        return new EnergyTariffResponse(
                energyTariff.getId(),
                energyTariff.getPricePerKwh(),
                energyTariff.getValidFrom());
    }
}
