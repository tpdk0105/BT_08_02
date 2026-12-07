package vn.iotstar.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    // Trang Home (Mục 5 - GraphQL + AJAX: sản phẩm giá tăng dần & lọc theo Category)
    @GetMapping("/")
    public String home() {
        return "home";
    }

    // Mục 4 - RESTful API + AJAX CRUD
    @GetMapping("/rest/categories")
    public String restCategories() {
        return "rest/categories";
    }

    @GetMapping("/rest/products")
    public String restProducts() {
        return "rest/products";
    }

    // Mục 5 - GraphQL API + AJAX CRUD, tìm kiếm, phân trang
    @GetMapping("/graphql/categories")
    public String graphqlCategories() {
        return "graphql/categories";
    }

    @GetMapping("/graphql/products")
    public String graphqlProducts() {
        return "graphql/products";
    }
}
