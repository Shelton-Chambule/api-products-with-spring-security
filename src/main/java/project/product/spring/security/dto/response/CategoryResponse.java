package project.product.spring.security.dto.response;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import project.product.spring.security.entity.Category;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class CategoryResponse {

    private Long id;
    private String name;

    public CategoryResponse(Category category){
        this.id = category.getId();
        this.name = category.getName();
    }
}
