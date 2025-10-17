package com.mpt.journal.service;

import com.mpt.journal.model.OrderModel;

import java.util.List;

public interface OrderService {
    List<OrderModel> findAll(boolean includeDeleted);
    OrderModel add(OrderModel order);
    void delete(int id, boolean hard);
    void deleteMany(List<Integer> ids, boolean hard);
    List<OrderModel> search(String query, boolean includeDeleted);
    List<OrderModel> filter(String customerName, Double minTotal, Double maxTotal, Integer minProducts, boolean includeDeleted);
    List<OrderModel> getPage(List<OrderModel> source, int page, int size);
}