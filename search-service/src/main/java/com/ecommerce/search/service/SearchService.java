package com.ecommerce.search.service;

import com.ecommerce.search.dto.*;
import com.ecommerce.search.entity.SearchIndex;
import com.ecommerce.search.repository.SearchIndexRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SearchService {
    private final SearchIndexRepository repo;

    public Page<SearchResultDto> search(SearchRequest req) {
        String sortField = req.getSortBy() != null ? req.getSortBy() : "name";
        Sort sort = "desc".equalsIgnoreCase(req.getSortOrder()) ? Sort.by(sortField).descending() : Sort.by(sortField).ascending();
        PageRequest pr = PageRequest.of(req.getPage(), req.getSize() > 0 ? req.getSize() : 20, sort);
        return repo.search(req.getQuery(), req.getCategory(), req.getBrand(),
                req.getMinPrice(), req.getMaxPrice(), req.getMinRating(), pr)
            .map(this::toDto);
    }

    @Transactional
    public SearchIndex indexProduct(SearchIndex index) {
        return repo.findByProductId(index.getProductId())
            .map(existing -> {
                existing.setName(index.getName());
                existing.setDescription(index.getDescription());
                existing.setBrand(index.getBrand());
                existing.setCategory(index.getCategory());
                existing.setPrice(index.getPrice());
                existing.setRating(index.getRating());
                existing.setImageUrl(index.getImageUrl());
                existing.setTags(index.getTags());
                existing.setIsActive(index.getIsActive());
                return repo.save(existing);
            })
            .orElseGet(() -> repo.save(index));
    }

    @Transactional
    public void removeProduct(Long productId) {
        repo.findByProductId(productId).ifPresent(idx -> {
            idx.setIsActive(false);
            repo.save(idx);
        });
    }

    private SearchResultDto toDto(SearchIndex s) {
        return SearchResultDto.builder()
            .productId(s.getProductId()).name(s.getName())
            .description(s.getDescription()).brand(s.getBrand())
            .category(s.getCategory()).price(s.getPrice())
            .rating(s.getRating()).imageUrl(s.getImageUrl()).build();
    }
}