package com.mpt.journal.controller;

import com.mpt.journal.model.CategoryModel;
import com.mpt.journal.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    @GetMapping
    public String list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer minId,
            @RequestParam(required = false) Integer maxId,
            @RequestParam(defaultValue = "false") boolean showDeleted,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model
    ) {
        List<CategoryModel> categories;
        if (search != null && !search.isBlank()) {
            categories = service.search(search, showDeleted);
        } else if (name != null || minId != null || maxId != null) {
            categories = service.filter(name, minId, maxId, showDeleted);
        } else {
            categories = service.findAll(showDeleted);
        }
        int total = categories.size();
        categories = service.getPage(categories, page, size);
        model.addAttribute("categories", categories);
        model.addAttribute("search", search);
        model.addAttribute("name", name);
        model.addAttribute("minId", minId);
        model.addAttribute("maxId", maxId);
        model.addAttribute("showDeleted", showDeleted);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalItems", total);
        return "categoryList";
    }

    @PostMapping("/add")
    public String add(@RequestParam String name) {
        service.add(new CategoryModel(0, name));
        return "redirect:/categories";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam int id, @RequestParam(defaultValue = "false") boolean hard) {
        service.delete(id, hard);
        return "redirect:/categories";
    }

    @PostMapping("/deleteMany")
    public String deleteMany(
            @RequestParam(required = false) List<Integer> idList,
            @RequestParam(defaultValue = "false") boolean hard
    ) {
        if (idList != null && !idList.isEmpty()) {
            service.deleteMany(idList, hard);
        }
        return "redirect:/categories";
    }
}