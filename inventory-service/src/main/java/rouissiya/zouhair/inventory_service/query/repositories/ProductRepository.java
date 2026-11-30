package rouissiya.zouhair.inventory_service.query.repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import rouissiya.zouhair.inventory_service.query.entities.Product;

public interface ProductRepository extends JpaRepository<Product, String> {

    List<Product> findByCategoryId(String categoryId);
}
