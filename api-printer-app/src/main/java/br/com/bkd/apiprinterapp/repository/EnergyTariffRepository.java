package br.com.bkd.apiprinterapp.repository;

import br.com.bkd.apiprinterapp.model.EnergyTariff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EnergyTariffRepository extends JpaRepository<EnergyTariff, UUID> {

    Optional<EnergyTariff> findFirstByValidFromLessThanEqualOrderByValidFromDesc(LocalDate date);

    boolean existsByValidFrom(LocalDate validFrom);

    boolean existsByValidFromAndIdNot(LocalDate validFrom, UUID id);
}
