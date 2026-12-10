package vn.iotstar.dto;

import lombok.Data;

@Data
public class ProductInput {
    private String name;
    private Double price;
    private Integer quantity;
    private String description;
    private String images;
    private Integer categoryId;
}
