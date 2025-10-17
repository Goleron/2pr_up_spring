package com.mpt.journal.service;

import com.mpt.journal.model.ProductModel;

import java.util.List;

public interface ProductService {
    List<ProductModel> findAllProducts(boolean includeDeleted);
    ProductModel addProduct(ProductModel product);
    ProductModel updateProduct(ProductModel product);
    void deleteProduct(int id, boolean hard);
    void deleteMany(List<Integer> ids, boolean hard);
    List<ProductModel> searchProducts(String query, boolean includeDeleted);
    List<ProductModel> filterProducts(String category, String brand, Double minPrice, Double maxPrice, boolean includeDeleted);
    List<ProductModel> getProductsPage(List<ProductModel> source, int page, int size);
}