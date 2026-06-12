package com.ecommerce.product.service;

import com.ecommerce.common.exception.ConflictException;
import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.product.dto.CategoryDto;
import com.ecommerce.product.dto.CategoryRequest;
import com.ecommerce.product.entity.Category;
import com.ecommerce.product.mapper.CategoryMapper;
import com.ecommerce.product.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String CATEGORY_CACHE_KEY = "categories:all";
    private static final long CATEGORY_CACHE_TTL = 1800; // 30 min

    public List<CategoryDto> getAllCategories() {
        Object cached = redisTemplate.opsForValue().get(CATEGORY_CACHE_KEY);
        if (cached instanceof List<?> list) {
            return (List<CategoryDto>) list;
        }
        List<CategoryDto> categories = categoryMapper.toDtoList(categoryRepository.findByIsActiveTrue());
        redisTemplate.opsForValue().set(CATEGORY_CACHE_KEY, categories, CATEGORY_CACHE_TTL, TimeUnit.SECONDS);
        return categories;
    }

    public List<CategoryDto> getRootCategories() {
        return categoryMapper.toDtoList(categoryRepository.findByParentIsNull());
    }

    public CategoryDto getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
        return categoryMapper.toDto(category);
    }

    public List<CategoryDto> getSubCategories(Long parentId) {
        return categoryMapper.toDtoList(categoryRepository.findByParentId(parentId));
    }

    @Transactional
    public CategoryDto createCategory(CategoryRequest request) {
        String slug = request.getName().toLowerCase().replaceAll("[^a-z0-9\\s-]", "").replaceAll("\\s+", "-");
        if (categoryRepository.existsBySlug(slug)) {
            throw new ConflictException("Category with slug '" + slug + "' already exists");
        }

        Category category = categoryMapper.toEntity(request);
        category.setSlug(slug);

        if (request.getParentId() != null) {
            Category parent = categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getParentId()));
            category.setParent(parent);
        }

        category = categoryRepository.save(category);
        redisTemplate.delete(CATEGORY_CACHE_KEY);
        return categoryMapper.toDto(category);
    }

    @Transactional
    public CategoryDto updateCategory(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));

        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setImageUrl(request.getImageUrl());
        if (request.getIsActive() != null) category.setIsActive(request.getIsActive());
        if (request.getSortOrder() != null) category.setSortOrder(request.getSortOrder());

        if (request.getParentId() != null) {
            Category parent = categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getParentId()));
            category.setParent(parent);
        } else {
            category.setParent(null);
        }

        category = categoryRepository.save(category);
        redisTemplate.delete(CATEGORY_CACHE_KEY);
        return categoryMapper.toDto(category);
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
        category.setIsActive(false);
        categoryRepository.save(category);
        redisTemplate.delete(CATEGORY_CACHE_KEY);
    }
}