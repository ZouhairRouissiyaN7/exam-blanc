package rouissiya.zouhair.inventory_service.query.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rouissiya.zouhair.inventory_service.query.entities.Category;

public interface CategoryRepository extends JpaRepository<Category, String> {
}
