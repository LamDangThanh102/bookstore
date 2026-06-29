package com.bookstore.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bookstore.dto.category.CategoryDTO;
import com.bookstore.entity.Category;
import com.bookstore.repository.CategoryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    // Lấy tất cả danh mục
    public List<CategoryDTO> findAll() {
        return categoryRepository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    // Lấy danh mục đang active
    public List<CategoryDTO> findAllActive() {
        return categoryRepository.findByIsActiveTrueOrderByDisplayOrderAsc()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    // Lấy danh mục gốc
    public List<CategoryDTO> findRootCategories() {
        return categoryRepository
                .findByParentIsNullAndIsActiveTrueOrderByDisplayOrderAsc()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    // Tìm theo ID
    public CategoryDTO findById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục!"));
        return toDTO(category);
    }

    // Tạo mới
    @Transactional
    public CategoryDTO create(CategoryDTO dto) {
        if (categoryRepository.existsBySlug(dto.getSlug())) {
            throw new RuntimeException("Slug đã tồn tại!");
        }

        Category category = Category.builder()
                .name(dto.getName())
                .slug(dto.getSlug())
                .image(dto.getImage())
                .icon(dto.getIcon())
                .displayOrder(dto.getDisplayOrder())
                .isActive(dto.getIsActive())
                .build();

        // Set danh mục cha nếu có
        if (dto.getParentId() != null) {
            Category parent = categoryRepository.findById(dto.getParentId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục cha!"));
            category.setParent(parent);
        }

        return toDTO(categoryRepository.save(category));
    }

 // Cập nhật
    @Transactional
    public CategoryDTO update(Long id, CategoryDTO dto) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục!"));

        if (categoryRepository.existsBySlugAndIdNot(dto.getSlug(), id)) {
            throw new RuntimeException("Slug đã tồn tại!");
        }

        category.setName(dto.getName());
        category.setSlug(dto.getSlug());
        category.setImage(dto.getImage());
        category.setIcon(dto.getIcon());
        category.setDisplayOrder(dto.getDisplayOrder());
        category.setIsActive(dto.getIsActive());

        if (dto.getParentId() != null) {
            Category parent = categoryRepository.findById(dto.getParentId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục cha!"));
            category.setParent(parent);
        } else {
            category.setParent(null);
        }

        return toDTO(categoryRepository.save(category));
    }

    // Xóa
    @Transactional
    public void delete(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục!"));
                
        // 1. Ràng buộc: Không thể xóa nếu đang có sản phẩm thuộc danh mục này
        if (category.getProducts() != null && !category.getProducts().isEmpty()) {
            throw new RuntimeException("Không thể xóa! Danh mục này đang chứa " + category.getProducts().size() + " sản phẩm. Vui lòng chuyển sản phẩm sang danh mục khác trước.");
        }
        
        // 2. Ràng buộc: Không thể xóa nếu danh mục con của nó đang chứa sản phẩm
        if (category.getChildren() != null && !category.getChildren().isEmpty()) {
            for (Category child : category.getChildren()) {
                if (child.getProducts() != null && !child.getProducts().isEmpty()) {
                    throw new RuntimeException("Không thể xóa! Danh mục con '" + child.getName() + "' đang chứa sản phẩm.");
                }
            }
        }

        categoryRepository.delete(category);
    }
    
    public boolean toggleStatus(Long id) {
        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy category"));
        
        boolean newStatus = !category.getIsActive();
        category.setIsActive(newStatus);
        categoryRepository.save(category);
        
        return newStatus;
    }
    
    public List<Category> search(String keyword) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return categoryRepository.findByNameContainingIgnoreCaseOrSlugContainingIgnoreCase(keyword, keyword);
        }
        return categoryRepository.findAll(); 
    }
    
    public List<CategoryDTO> searchAndFilter(String keyword, Boolean status) {
    	return categoryRepository.searchAndFilter(keyword, status)
    			.stream()
    			.map(this::toDTO)
    			.toList();
    }

    // Convert Entity → DTO
    public CategoryDTO toDTO(Category category) {
        return CategoryDTO.builder()
                .id(category.getId())
                .name(category.getName())
                .slug(category.getSlug())
                .image(category.getImage())
                .icon(category.getIcon())
                .displayOrder(category.getDisplayOrder())
                .isActive(category.getIsActive())
                .parentId(category.getParent() != null ? category.getParent().getId() : null)
                .parentName(category.getParent() != null ? category.getParent().getName() : null)
                .build();
    }
}