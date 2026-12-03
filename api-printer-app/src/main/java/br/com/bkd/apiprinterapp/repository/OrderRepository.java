package br.com.bkd.apiprinterapp.repository;

import br.com.bkd.apiprinterapp.enums.OrderStatus;
import br.com.bkd.apiprinterapp.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    boolean existsByEnergyTariffId(UUID energyTariffId);

    @Query("""
            select o from Order o
            where (:status is null or o.status = :status)
            """)
    Page<Order> search(@Param("status") OrderStatus status, Pageable pageable);

    @Query("""
            select o from Order o
            where o.client.email = :clientEmail
              and (:status is null or o.status = :status)
            """)
    Page<Order> searchByClientEmail(@Param("clientEmail") String clientEmail,
                                    @Param("status") OrderStatus status,
                                    Pageable pageable);
}
