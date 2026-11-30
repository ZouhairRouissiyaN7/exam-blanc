package rouissiya.zouhair.customer_service.query.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rouissiya.zouhair.customer_service.query.entities.Customer;

public interface CustomerRepository extends JpaRepository<Customer, String> {
}
