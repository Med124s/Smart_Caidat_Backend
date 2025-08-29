package net.benyghil.smartcaidatbackend.shared.conf;

import net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.entity.CategoryEntity;
import net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.repository.JpaCategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class DataInitializer {

    private final JpaCategoryRepository categoryRepository;

    public DataInitializer(JpaCategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Bean
    CommandLineRunner initCategories() {
        return args -> {
            if (categoryRepository.count() == 0) {
                List<String> defaultCategories = List.of(
                        "Administration",
                        "Correspondance",
                        "collectivité territoriale",
                        "préfecture"
                );

                defaultCategories.forEach(name -> {
                    CategoryEntity category = new CategoryEntity();
                    category.setName(name);
                    category.setPublicId(UUID.randomUUID());
                    category.setDescription("Catégorie par défaut : " + name);
                    categoryRepository.save(category);
                });

                System.out.println("✅ Catégories par défaut insérées avec succès !");
            }
        };
    }
}
