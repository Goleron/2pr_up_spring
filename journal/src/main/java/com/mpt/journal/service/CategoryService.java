package com.mpt.journal.service;

import com.mpt.journal.model.CategoryModel;

import java.util.List;

public interface CategoryService {
    List<CategoryModel> findAll(boolean includeDeleted);
    CategoryModel add(CategoryModel category);
    CategoryModel ensureCategoryExists(String categoryName);
    void delete(int id, boolean hard);
    void deleteMany(List<Integer> ids, boolean hard);
    List<CategoryModel> search(String query, boolean includeDeleted);
    List<CategoryModel> filter(String name, Integer minId, Integer maxId, boolean includeDeleted);
    List<CategoryModel> getPage(List<CategoryModel> source, int page, int size);
}