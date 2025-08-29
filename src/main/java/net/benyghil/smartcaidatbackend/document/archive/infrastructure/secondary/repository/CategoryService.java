package net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.repository;
import net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.entity.CategoryEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class CategoryService {

    private final JpaCategoryRepository jpaCategoryRepository;

    public CategoryService(JpaCategoryRepository jpaCategoryRepository) {
        this.jpaCategoryRepository = jpaCategoryRepository;
    }
    public CategoryEntity getByPublicId(UUID publicId) {
        return jpaCategoryRepository.findByPublicId(publicId)
                .orElseThrow(() -> new RuntimeException("Category non trouvé"));
    }
    public List<CategoryEntity> categories() {
        return jpaCategoryRepository.findAll();
    }

    public CategoryEntity saveCategory(CategoryEntity category) {
        return jpaCategoryRepository.save(category);
    }
    public void delete(Long id) {
        jpaCategoryRepository.deleteById(id);
    }
    public void deleteByPublicId(UUID publicId) {
        jpaCategoryRepository.deleteByPublicId(publicId);
    }
}
