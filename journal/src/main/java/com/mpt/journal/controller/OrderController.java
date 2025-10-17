package com.mpt.journal.controller;

import com.mpt.journal.model.OrderModel;
import com.mpt.journal.model.ProductModel;
import com.mpt.journal.service.OrderService;
import com.mpt.journal.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final ProductService productService;

    public OrderController(OrderService orderService, ProductService productService) {
        this.orderService = orderService;
        this.productService = productService;
    }

    @GetMapping
    public String list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String customerName,
            @RequestParam(required = false) Double minTotal,
            @RequestParam(required = false) Double maxTotal,
            @RequestParam(required = false) Integer minProducts,
            @RequestParam(defaultValue = "false") boolean showDeleted,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model
    ) {
        List<OrderModel> orders;
        if (search != null && !search.isBlank()) {
            orders = orderService.search(search, showDeleted);
        } else if (customerName != null || minTotal != null || maxTotal != null || minProducts != null) {
            orders = orderService.filter(customerName, minTotal, maxTotal, minProducts, showDeleted);
        } else {
            orders = orderService.findAll(showDeleted);
        }
        int total = orders.size();
        orders = orderService.getPage(orders, page, size);
        model.addAttribute("orders", orders);
        model.addAttribute("products", productService.findAllProducts(false));
        model.addAttribute("search", search);
        model.addAttribute("customerName", customerName);
        model.addAttribute("minTotal", minTotal);
        model.addAttribute("maxTotal", maxTotal);
        model.addAttribute("minProducts", minProducts);
        model.addAttribute("showDeleted", showDeleted);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalItems", total);
        return "orderList";
    }

    @PostMapping("/add")
    public String addOrder(
            @RequestParam String customerName,
            @RequestParam List<Integer> productIds
    ) {
        double total = productService.findAllProducts(false).stream()
                .filter(p -> productIds.contains(p.getId()))
                .mapToDouble(ProductModel::getPrice)
                .sum();
        OrderModel order = new OrderModel(0, customerName, productIds, total);
        orderService.add(order);
        return "redirect:/orders";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam int id, @RequestParam(defaultValue = "false") boolean hard) {
        orderService.delete(id, hard);
        return "redirect:/orders";
    }

    @PostMapping("/deleteMany")
    public String deleteMany(
            @RequestParam(required = false) List<Integer> idList,
            @RequestParam(defaultValue = "false") boolean hard
    ) {
        if (idList != null && !idList.isEmpty()) {
            orderService.deleteMany(idList, hard);
        }
        return "redirect:/orders";
    }
}