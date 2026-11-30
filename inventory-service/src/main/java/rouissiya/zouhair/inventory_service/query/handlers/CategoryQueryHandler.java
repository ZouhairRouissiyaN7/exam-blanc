package rouissiya.zouhair.inventory_service.query.handlers;

import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import rouissiya.zouhair.inventory_service.query.entities.Category;
import rouissiya.zouhair.inventory_service.query.queries.GetAllCategoriesQuery;
import rouissiya.zouhair.inventory_service.query.queries.GetCategoryByIdQuery;
import rouissiya.zouhair.inventory_service.query.repositories.CategoryRepository;

@Component
public class CategoryQueryHandler {

    private final CategoryRepository categoryRepository;

    public CategoryQueryHandler(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @QueryHandler
    public Category[] on(GetAllCategoriesQuery query) {
        return categoryRepository.findAll().toArray(new Category[0]);
    }

    @QueryHandler
    public Category on(GetCategoryByIdQuery query) {
        return categoryRepository.findById(query.categoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + query.categoryId()));
    }
}
