package project.product.spring.security.services;
import project.product.spring.security.dto.request.ProductRequest;
import project.product.spring.security.dto.response.ProductResponse;
import project.product.spring.security.entity.Category;
import project.product.spring.security.entity.Product;
import project.product.spring.security.exception.ResourceNotFound;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import project.product.spring.security.mapper.ProductMapper;
import project.product.spring.security.repository.CategoryRepository;
import project.product.spring.security.repository.ProductRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper mapper;

    @Transactional
    public ProductResponse createProduct(ProductRequest productRequestDTO) {

        log.info("Creating product '{}' for category id {}", productRequestDTO.getName(), productRequestDTO.getCategoryId());

        Category category = categoryRepository.findById(productRequestDTO.getCategoryId()).orElseThrow(() -> {
            log.warn("Category with id {} not found while creating product '{}'", productRequestDTO.getCategoryId(), productRequestDTO.getName());
            return new ResourceNotFound(productRequestDTO.getCategoryId());
        });

        Product product = mapper.toEntity(productRequestDTO);
        product.setCategory(category);

        Product savedProduct = productRepository.save(product);
        log.info("Product '{}' created successfully", productRequestDTO.getName());
        return mapper.toResponse(savedProduct);
    }

    @Transactional
    public void deleteProduct(Long productId) {
        productRepository.findById(productId).orElseThrow(() -> {
            log.warn("Attempted to delete non-existent product with id {}", productId);
            return new ResourceNotFound(productId);
        });

        productRepository.deleteById(productId);
        log.info("Product with id {} deleted successfully", productId);
    }

    public ProductResponse findByIdProduct(Long productId) {
        log.debug("Fetching product with id {}", productId);
        return mapper.toResponse(productRepository.findById(productId).orElseThrow(() -> {
            log.warn("Product with id {} not found", productId);
            return new ResourceNotFound(productId);
        }));
    }

    public Page<ProductResponse> findAllProduct(Pageable pageable) {
        log.debug("Fetching products - page {} size {}", pageable.getPageNumber(), pageable.getPageSize());
        Page<Product> products = productRepository.findAll(pageable);
        Page<ProductResponse> responses = products.map(mapper::toResponse);
        log.debug("Found {} products in total", products.getTotalElements());
        return responses;
    }

    public ProductResponse updateProduct(Long productId, ProductRequest productRequestDTO) {

        Product product = productRepository.findById(productId).orElseThrow(() -> {
            log.warn("Attempted to update non-existent product with id {}", productId);
            return new ResourceNotFound(productId);
        });

        update(product, productRequestDTO);
        Product save = productRepository.save(product);
        log.info("Product with id {} updated successfully", productId);
        return new ProductResponse(save);
    }

    private void update(Product product, ProductRequest productRequestDTO) {
        Category category = categoryRepository.findById(productRequestDTO.getCategoryId()).orElseThrow(() -> {
            log.warn("Category with id {} not found while updating product", productRequestDTO.getCategoryId());
            return new ResourceNotFound(productRequestDTO.getCategoryId());
        });
        product.setName(productRequestDTO.getName());
        product.setPrice(productRequestDTO.getPrice());
        product.setCategory(category);
    }

}