package com.shopease.config;

import com.shopease.model.Category;
import com.shopease.repository.CategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedCategories(CategoryRepository categoryRepository) {
        return args -> {
            List<String> names = List.of(
                "Grocery", "Mobiles", "Fashion", "Electronics", "Furniture", "Medicines"
            );
            for (String n : names) {
                categoryRepository.findByNameIgnoreCase(n)
                    .orElseGet(() -> categoryRepository.save(new Category(n)));
            }
        };
    }
}
