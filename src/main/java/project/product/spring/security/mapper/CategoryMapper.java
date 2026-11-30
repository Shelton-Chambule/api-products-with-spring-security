package project.product.spring.security.mapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import project.product.spring.security.dto.request.CategoryRequest;
import project.product.spring.security.dto.response.CategoryResponse;
import project.product.spring.security.entity.Category;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    @Mapping(target = "id", ignore = true)
    Category toEntity(CategoryRequest categoryRequest);

    CategoryResponse toResponse(Category category);

}
