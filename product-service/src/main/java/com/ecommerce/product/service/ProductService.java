package com.ecommerce.product.service;

import com.ecommerce.common.dto.PageResponse;
import com.ecommerce.common.event.InventoryUpdateEvent;
import com.ecommerce.common.exception.ConflictException;
import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.product.dto.*;
import com.ecommerce.product.entity.*;
import com.ecommerce.product.mapper.ProductMapper;
import com.ecommerce.product.repository.CategoryRepository;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.product.specification.ProductSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String PRODUCT_CACHE_KEY = "product:";
    private static final long PRODUCT_CACHE_TTL = 600; // 10 min

    public ProductDto getProductById(Long id) {
        String cacheKey = PRODUCT_CACHE_KEY + id;
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof ProductDto dto) {
            return dto;
        }
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        ProductDto dto = productMapper.toDto(product);
        redisTemplate.opsForValue().set(cacheKey, dto, PRODUCT_CACHE_TTL, TimeUnit.SECONDS);
        return dto;
    }

    public ProductDto getProductBySlug(String slug) {
        Product product = productRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "slug", slug));
        return productMapper.toDto(product);
    }

    public PageResponse<ProductDto> searchProducts(ProductSearchRequest request) {
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        if (request.getSortBy() != null) {
            Sort.Direction dir = "asc".equalsIgnoreCase(request.getSortDir()) ? Sort.Direction.ASC : Sort.Direction.DESC;
            sort = Sort.by(dir, request.getSortBy());
        }
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), sort);
        Page<Product> page = productRepository.findAll(ProductSpecification.search(request), pageable);
        List<ProductDto> dtos = productMapper.toDtoList(page.getContent());

        return PageResponse.<ProductDto>builder()
                .content(dtos)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }

    @Transactional
    public ProductDto createProduct(Long sellerId, ProductRequest request) {
        if (productRepository.existsBySku(request.getSku())) {
            throw new ConflictException("Product with SKU '" + request.getSku() + "' already exists");
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));

        Product product = productMapper.toEntity(request);
        product.setSellerId(sellerId);
        product.setCategory(category);
        product.setSlug(generateSlug(request.getName()));

        if (request.getVariants() != null) {
            for (var v : request.getVariants()) {
                ProductVariant variant = productMapper.toVariantEntity(v);
                variant.setProduct(product);
                product.getVariants().add(variant);
            }
        }

        if (request.getImages() != null) {
            for (var i : request.getImages()) {
                ProductImage image = productMapper.toImageEntity(i);
                image.setProduct(product);
                product.getImages().add(image);
            }
        }

        product = productRepository.save(product);
        return productMapper.toDto(product);
    }

    @Transactional
    public ProductDto updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));

        int oldStock = product.getStock();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setShortDescription(request.getShortDescription());
        product.setBrand(request.getBrand());
        product.setCategory(category);
        product.setPrice(request.getPrice());
        product.setComparePrice(request.getComparePrice());
        product.setCostPrice(request.getCostPrice());
        product.setStock(request.getStock());
        product.setSku(request.getSku());
        product.setWeight(request.getWeight());
        product.setDimensions(request.getDimensions());
        product.setMetaTitle(request.getMetaTitle());
        product.setMetaDescription(request.getMetaDescription());
        product.setTags(request.getTags());

        // Update variants
        product.getVariants().clear();
        if (request.getVariants() != null) {
            for (var v : request.getVariants()) {
                ProductVariant variant = productMapper.toVariantEntity(v);
                variant.setProduct(product);
                product.getVariants().add(variant);
            }
        }

        // Update images
        product.getImages().clear();
        if (request.getImages() != null) {
            for (var i : request.getImages()) {
                ProductImage image = productMapper.toImageEntity(i);
                image.setProduct(product);
                product.getImages().add(image);
            }
        }

        product = productRepository.save(product);
        redisTemplate.delete(PRODUCT_CACHE_KEY + id);

        // Send inventory update event if stock changed
        if (oldStock != request.getStock()) {
            InventoryUpdateEvent event = InventoryUpdateEvent.create(id, null, product.getSku(), oldStock, request.getStock());
            kafkaTemplate.send("inventory-updated", event);
        }

        return productMapper.toDto(product);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        product.setIsActive(false);
        productRepository.save(product);
        redisTemplate.delete(PRODUCT_CACHE_KEY + id);
    }

    @Transactional
    public ProductDto approveProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        product.setIsApproved(true);
        product = productRepository.save(product);
        redisTemplate.delete(PRODUCT_CACHE_KEY + id);
        return productMapper.toDto(product);
    }

    @Transactional
    public ProductDto updateStock(Long productId, int quantityChange) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        int oldStock = product.getStock();
        product.setStock(Math.max(0, oldStock + quantityChange));
        product = productRepository.save(product);
        redisTemplate.delete(PRODUCT_CACHE_KEY + productId);

        InventoryUpdateEvent event = InventoryUpdateEvent.create(productId, null, product.getSku(), oldStock, product.getStock());
        kafkaTemplate.send("inventory-updated", event);
        return productMapper.toDto(product);
    }

    public List<ProductDto> getProductsBySeller(Long sellerId) {
        return productMapper.toDtoList(productRepository.findBySellerId(sellerId));
    }

    public List<ProductDto> getNewArrivals(int limit) {
        return productMapper.toDtoList(productRepository.findNewArrivals(PageRequest.of(0, limit)));
    }

    private String generateSlug(String name) {
        String slug = name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
        if (productRepository.existsBySlug(slug)) {
            slug += "-" + System.currentTimeMillis();
        }
        return slug;
    }
}