package vn.iotstar.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping({"/", "/home"})
    public String home() {
        return "index";
    }

    @GetMapping("/categories")
    public String categoriesPage() {
        return "categories/ajax";
    }

    @GetMapping("/products")
    public String productsPage() {
        return "products/ajax";
    }
}
