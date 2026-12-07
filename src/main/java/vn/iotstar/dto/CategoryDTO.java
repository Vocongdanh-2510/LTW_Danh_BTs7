package vn.iotstar.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryDTO {
    private Integer categoryId;

    @NotBlank(message = "Tên danh mục không được để trống")
    private String categoryname;

    private String images;

    @Builder.Default
    private Integer status = 1;
}
