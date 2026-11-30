package rouissiya.zouhair.order_service.query.repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import rouissiya.zouhair.order_service.query.entities.Order;

public interface OrderRepository extends JpaRepository<Order, String> {

    List<Order> findByCustomerId(String customerId);
}
