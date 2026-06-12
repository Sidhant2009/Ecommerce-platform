package com.ecommerce.ai.service;

import com.ecommerce.ai.dto.*;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class AiServiceImpl {

    public ChatResponse chat(ChatRequest req) {
        String msg = req.getMessage().toLowerCase();
        String intent, response;

        if (msg.contains("order") && (msg.contains("track") || msg.contains("status"))) {
            intent = "ORDER_TRACKING";
            response = "I can help you track your order. Please provide your order number or check the Orders section in your account.";
        } else if (msg.contains("return") || msg.contains("refund")) {
            intent = "RETURN_HELP";
            response = "For returns, go to My Orders > select the item > click Return. Refunds are processed within 5-7 business days after pickup.";
        } else if (msg.contains("product") || msg.contains("recommend")) {
            intent = "PRODUCT_RECOMMENDATION";
            response = "Based on your browsing history, I'd recommend checking our Electronics and Fashion sections for great deals. Would you like personalized suggestions?";
        } else if (msg.contains("payment") || msg.contains("pay")) {
            intent = "PAYMENT_HELP";
            response = "We accept Credit/Debit Cards, UPI, Net Banking, and COD. Is there a specific payment issue I can help with?";
        } else if (msg.contains("coupon") || msg.contains("discount") || msg.contains("offer")) {
            intent = "COUPON_HELP";
            response = "Check our Coupons section for active offers! Use code WELCOME10 for 10% off your first order.";
        } else if (msg.contains("shipping") || msg.contains("delivery")) {
            intent = "SHIPPING_HELP";
            response = "Standard delivery takes 3-5 business days. Express delivery is available for 1-2 days. Free shipping on orders above 499.";
        } else {
            intent = "GENERAL";
            response = "I'm your AI shopping assistant. I can help with order tracking, returns, product recommendations, payments, shipping, and more. How can I help?";
        }

        return ChatResponse.builder()
            .response(response)
            .sessionId(req.getSessionId() != null ? req.getSessionId() : UUID.randomUUID().toString())
            .intent(intent).timestamp(LocalDateTime.now()).build();
    }

    public ProductRecommendation getRecommendations(Long userId) {
        List<RecommendedProduct> products = List.of(
            RecommendedProduct.builder().productId(101L).name("Wireless Earbuds Pro").price(new BigDecimal("2499")).score(0.95).build(),
            RecommendedProduct.builder().productId(102L).name("Smart Watch Ultra").price(new BigDecimal("4999")).score(0.90).build(),
            RecommendedProduct.builder().productId(103L).name("Laptop Stand Adjustable").price(new BigDecimal("1299")).score(0.85).build()
        );
        return ProductRecommendation.builder()
            .userId(userId).products(products)
            .reason("Based on your recent purchases and browsing history").build();
    }

    public GeneratedContent generateProductDescription(ProductDescriptionRequest req) {
        return GeneratedContent.builder()
            .description("Introducing the " + req.getProductName() + " - a premium product in the " + req.getCategory() +
                " category. " + (req.getFeatures() != null ? "Featuring " + req.getFeatures() + "." : "") +
                " Built with quality materials and designed for modern users. Perfect for everyday use with excellent durability and style.")
            .seoTitle("Best " + req.getProductName() + " - Buy Online at Best Price | E-Commerce")
            .seoDescription("Shop " + req.getProductName() + " from " + req.getCategory() + " category. Free shipping, easy returns, and genuine products guaranteed.")
            .tags(req.getCategory() + ", " + req.getProductName().toLowerCase() + ", best buy, online shopping, deal")
            .build();
    }

    public Map<String, Object> getReviewSummary(Long productId) {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("productId", productId);
        summary.put("averageRating", 4.3);
        summary.put("totalReviews", 156);
        summary.put("positiveAspects", List.of("Great quality", "Fast delivery", "Value for money", "Good packaging"));
        summary.put("negativeAspects", List.of("Could be cheaper", "Limited color options"));
        summary.put("aiSummary", "Customers generally love this product for its quality and value. Most praised for build quality and fast shipping. Minor complaints about pricing and color variety.");
        return summary;
    }

    public Map<String, Object> getSellerInsights(Long sellerId) {
        Map<String, Object> insights = new LinkedHashMap<>();
        insights.put("sellerId", sellerId);
        insights.put("totalProducts", 45);
        insights.put("totalOrders", 1234);
        insights.put("revenue", new BigDecimal("567890.00"));
        insights.put("topCategory", "Electronics");
        insights.put("recommendations", List.of(
            "Consider adding products in the Fashion category - high demand",
            "Your return rate is 2.3% - below industry average of 5%",
            "Peak sales hours are 6PM-10PM - consider flash sales during this time"));
        return insights;
    }
}