package br.com.bkd.apiprinterapp.repository;

import br.com.bkd.apiprinterapp.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, UUID> {

    List<OrderItem> findByOrderIdOrderByIdAsc(UUID orderId);

    Optional<OrderItem> findByIdAndOrderId(UUID id, UUID orderId);
}
