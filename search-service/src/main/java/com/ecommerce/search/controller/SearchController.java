package com.ecommerce.search.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.search.dto.*;
import com.ecommerce.search.entity.SearchIndex;
import com.ecommerce.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class SearchController {
    private final SearchService service;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<SearchResultDto>>> search(SearchRequest req) {
        return ResponseEntity.ok(ApiResponse.success(service.search(req)));
    }

    @PostMapping("/index")
    public ResponseEntity<ApiResponse<SearchIndex>> indexProduct(@RequestBody SearchIndex index) {
        return ResponseEntity.ok(ApiResponse.success(service.indexProduct(index)));
    }

    @DeleteMapping("/index/{productId}")
    public ResponseEntity<ApiResponse<Void>> removeFromIndex(@PathVariable Long productId) {
        service.removeProduct(productId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}