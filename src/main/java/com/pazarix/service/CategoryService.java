package com.pazarix.service;

import com.pazarix.entity.Category;
import com.pazarix.repository.CategoryRepository;
import com.pazarix.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CategoryService {
    private final CategoryRepository categories;
    private final ProductRepository products;

    public CategoryService(CategoryRepository categories, ProductRepository products) {
        this.categories = categories;
        this.products = products;
    }

    public List<Category> all() {
        return categories.findAllByOrderByNameAsc();
    }

    public Category get(Long id) {
        return categories.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public long productCount(Long categoryId) {
        return products.countByCategoryId(categoryId);
    }


    @Transactional
    public Category save(Long id, String name, String description, String icon) {
        if (name == null || name.trim().length() < 2) throw new BusinessException("Kategori adı en az 2 karakter olmalıdır");
        String n = name.trim();
        boolean duplicate = id == null ? categories.existsByNameIgnoreCase(n) : categories.existsByNameIgnoreCaseAndIdNot(n, id);
        if (duplicate) throw new BusinessException("Bu isimde bir kategori zaten var");
        Category c = id == null ? new Category() : get(id);
        c.setName(n);
        c.setDescription(description == null || description.trim().isEmpty() ? null : description.trim());
        c.setIcon(icon == null || !icon.matches("bi-[a-z0-9-]+") ? "bi-tag" : icon);
        return categories.save(c);
    }

    @Transactional
    public void delete(Long id) {
        Category c = get(id);
        long count = products.countByCategoryId(id);
        if (count > 0) {
            throw new BusinessException("Bu kategoride " + count + " ürün var, önce ürünleri başka kategoriye taşıyın.");
        }
        categories.delete(c);
    }
}
