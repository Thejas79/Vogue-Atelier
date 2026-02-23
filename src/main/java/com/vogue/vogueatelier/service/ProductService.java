package com.vogue.vogueatelier.service;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vogue.vogueatelier.model.Product;

@Service
public class ProductService {

    private static final String API_BASE = "https://fashion-iota-plum.vercel.app/api/products";
    private static final String IMAGE_BASE = "https://fashion-iota-plum.vercel.app/";

    @Cacheable(value = "products")   // ← Cache the result in memory
    public List<Product> getProducts() {
        List<Product> list = fetchProducts(API_BASE);
        System.out.println("PRODUCTS FETCHED FROM API: " + list.size());
        return list;
    }

    // Auto-refresh cache every 30 minutes so products stay fresh
    @Scheduled(fixedRate = 30 * 60 * 1000)
    @CacheEvict(value = "products", allEntries = true)
    public void refreshProductCache() {
        System.out.println(">>> Product cache cleared — will re-fetch on next request");
    }

    private List<Product> fetchProducts(String endpoint) {
        List<Product> list = new ArrayList<>();
        try {
            java.net.HttpURLConnection conn = (java.net.HttpURLConnection) new URL(endpoint).openConnection();
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            conn.setRequestProperty("Accept", "application/json");
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(conn.getInputStream());
            for (JsonNode node : root) {
                Product p = new Product();
                p.setId(node.get("id").asInt());
                p.setTitle(node.get("title").asText());
                p.setPrice(node.get("price").asDouble());
                p.setCategory(node.get("category").asText());
                p.setDescription(node.get("description").asText());
                String imagePath = node.get("image").asText().replace(" ", "%20");
                p.setThumbnail(IMAGE_BASE + imagePath);
                list.add(p);
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("FETCH ERROR: " + e.getMessage());
        }
        return list;
    }
}