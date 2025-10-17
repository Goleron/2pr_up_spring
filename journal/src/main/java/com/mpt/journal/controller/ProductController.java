package com.mpt.journal.controller;

import com.mpt.journal.model.ProductModel;
import com.mpt.journal.model.CategoryModel;
import com.mpt.journal.service.ProductService;
import com.mpt.journal.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private static final int DEFAULT_PAGE_SIZE = 10;

    public ProductController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    // --- Просмотр товаров с фильтрацией, поиском и пагинацией ---
    @GetMapping
    public String listProducts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "false") boolean showDeleted,
            Model model
    ) {
        // Получение всех категорий для выпадающего списка (без удалённых)
        List<CategoryModel> categories = categoryService.findAll(false);
        model.addAttribute("categories", categories);

        // Выборка товаров по фильтрам
        List<ProductModel> base;
        if (search != null && !search.isBlank()) {
            base = productService.searchProducts(search, showDeleted);
        } else if ((category != null && !category.isBlank()) ||
                (brand != null && !brand.isBlank()) ||
                minPrice != null || maxPrice != null) {
            base = productService.filterProducts(category, brand, minPrice, maxPrice, showDeleted);
        } else {
            base = productService.findAllProducts(showDeleted);
        }

        // Пагинация
        if (size < DEFAULT_PAGE_SIZE) size = DEFAULT_PAGE_SIZE;
        int total = base.size();
        List<ProductModel> pageItems = productService.getProductsPage(base, page, size);

        // Передаём данные в шаблон
        model.addAttribute("products", pageItems);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalItems", total);
        model.addAttribute("search", search);
        model.addAttribute("category", category);
        model.addAttribute("brand", brand);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("showDeleted", showDeleted);

        return "productList";
    }

    // --- Добавление товара ---
    @PostMapping("/add")
    public String addProduct(
            @RequestParam String name,
            @RequestParam String category,
            @RequestParam double price,
            @RequestParam int quantity,
            @RequestParam String brand
    ) {
        productService.addProduct(new ProductModel(0, name, category, price, quantity, brand));
        return "redirect:/products";
    }

    // --- Обновление товара ---
    @PostMapping("/update")
    public String updateProduct(
            @RequestParam int id,
            @RequestParam String name,
            @RequestParam String category,
            @RequestParam double price,
            @RequestParam int quantity,
            @RequestParam String brand,
            @RequestParam(defaultValue = "false") boolean deleted
    ) {
        ProductModel m = new ProductModel(id, name, category, price, quantity, brand);
        m.setDeleted(deleted);
        productService.updateProduct(m);
        return "redirect:/products";
    }

    // --- Удаление одного товара ---
    @PostMapping("/delete")
    public String deleteProduct(
            @RequestParam int id,
            @RequestParam(defaultValue = "false") boolean hard
    ) {
        productService.deleteProduct(id, hard);
        return "redirect:/products";
    }

    // --- Множественное удаление ---
    @PostMapping("/deleteMany")
    public String deleteMany(
            @RequestParam(required = false) String ids,
            @RequestParam(required = false) List<Integer> idList,
            @RequestParam(defaultValue = "false") boolean hard
    ) {
        List<Integer> toDelete = List.of();
        if (idList != null && !idList.isEmpty()) {
            toDelete = idList;
        } else if (ids != null && !ids.isBlank()) {
            toDelete = Arrays.stream(ids.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .map(Integer::parseInt)
                    .collect(Collectors.toList());
        }

        if (!toDelete.isEmpty()) {
            productService.deleteMany(toDelete, hard);
        }

        return "redirect:/products";
    }
}