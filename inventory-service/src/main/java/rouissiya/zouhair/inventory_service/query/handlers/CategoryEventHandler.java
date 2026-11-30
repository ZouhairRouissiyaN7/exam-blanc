package rouissiya.zouhair.inventory_service.query.handlers;

import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Service;
import rouissiya.zouhair.common_api.events.CategoryCreatedEvent;
import rouissiya.zouhair.common_api.events.CategoryUpdatedEvent;
import rouissiya.zouhair.inventory_service.query.entities.Category;
import rouissiya.zouhair.inventory_service.query.repositories.CategoryRepository;

@Service
@Slf4j
public class CategoryEventHandler {

    private final CategoryRepository categoryRepository;

    public CategoryEventHandler(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @EventHandler
    public void on(CategoryCreatedEvent event) {
        log.info("QUERY SIDE: CategoryCreatedEvent received");
        categoryRepository.save(Category.builder()
                .id(event.categoryId())
                .name(event.name())
                .description(event.description())
                .build());
    }

    @EventHandler
    public void on(CategoryUpdatedEvent event) {
        log.info("QUERY SIDE: CategoryUpdatedEvent received");
        Category category = categoryRepository.findById(event.categoryId()).orElseThrow();
        category.setName(event.name());
        category.setDescription(event.description());
        categoryRepository.save(category);
    }
}
