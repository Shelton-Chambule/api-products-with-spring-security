package project.product.spring.security.services;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import project.product.spring.security.dto.request.CategoryRequest;
import project.product.spring.security.dto.response.CategoryResponse;
import project.product.spring.security.entity.Category;
import project.product.spring.security.mapper.CategoryMapper;
import project.product.spring.security.repository.CategoryRepository;
import project.product.spring.security.exception.ResourceNotFound;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper mapper;

    public CategoryResponse createCategory(CategoryRequest categoryRequest) {
        log.info("Creating category with name '{}'", categoryRequest.getName());
        CategoryResponse response = mapper.toResponse(categoryRepository.save(mapper.toEntity(categoryRequest)));
        log.info("Category '{}' created successfully", categoryRequest.getName());
        return response;
    }

    public Page<CategoryResponse> findAll(Pageable pageable) {
        log.debug("Fetching categories - page {} size {}", pageable.getPageNumber(), pageable.getPageSize());
        Page<Category> page = categoryRepository.findAll(pageable);
        Page<CategoryResponse> response = page.map(mapper::toResponse);
        log.debug("Found {} page in total", page.getTotalElements());
        return response;
    }

    public CategoryResponse findById(Long categoryId) {
        log.debug("Fetching category with id {}", categoryId);
        return mapper.toResponse(categoryRepository.findById(categoryId).orElseThrow(() -> {
            log.warn("Category with id {} not found", categoryId);
            return new ResourceNotFound(categoryId);
        }));
    }

    @Transactional
    public void deleteCategory(Long categoryId) {
        categoryRepository.findById(categoryId).orElseThrow(() -> {
            log.warn("Attempted to delete non-existent category with id {}", categoryId);
                 return    new ResourceNotFound(categoryId);
        });

        categoryRepository.deleteById(categoryId);
        log.info("Category with id {} deleted successfully", categoryId);
    }

    public CategoryResponse update(Long id, CategoryRequest categoryRequest) {
        try {
            Category categoryId = categoryRepository.getReferenceById(id);
            updateCategory(categoryId, categoryRequest);
            categoryRepository.save(categoryId);
            log.info("Category with id {} updated successfully", id);
            return new CategoryResponse(categoryId);
        } catch (EntityNotFoundException exception) {
            log.warn("Attempted to update non-existent category with id {}", id);
            throw new ResourceNotFound(id);
        }
    }

    private void updateCategory(Category categoryId, CategoryRequest categoryRequest) {
        categoryId.setName(categoryRequest.getName());
    }
}