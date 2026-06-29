package com.bookstore.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.bookstore.dto.brand.BrandDTO;
import com.bookstore.entity.Brand;
import com.bookstore.repository.BrandRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BrandService {

	private final BrandRepository brandRepository;
	private final FileUploadService fileUploadService;

	public List<BrandDTO> findAll() {
		return brandRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
	}

	public List<BrandDTO> findAllActive() {
		return brandRepository.findByIsActiveTrueOrderByNameAsc().stream().map(this::toDTO)
				.toList();
	}

	public BrandDTO findById(Long id) {
		Brand brand = brandRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Không tìm thấy thương hiệu!"));
		return toDTO(brand);
	}

	public Page<BrandDTO> getFilteredBrands(String keyword, Boolean status, Pageable pageable) {
		if (keyword != null && keyword.trim().isEmpty()) {
			keyword = null;
		}
		return brandRepository.searchAndFilter(keyword, status, pageable).map(this::toDTO);
	}

	@Transactional
	public void saveBrand(BrandDTO dto, MultipartFile logoFile) throws Exception {
		// Xử lý upload ảnh Logo
		if (logoFile != null && !logoFile.isEmpty()) {
			String logoUrl = fileUploadService.upload(logoFile, "brands");
			dto.setLogo(logoUrl);
		}

		Brand brand;
		if (dto.getId() == null) {
			if (brandRepository.existsBySlug(dto.getSlug())) {
				throw new RuntimeException("Đường dẫn (Slug) đã tồn tại!");
			}
			brand = new Brand();
		} else {
			brand = brandRepository.findById(dto.getId()).orElseThrow();
			if (brandRepository.existsBySlugAndIdNot(dto.getSlug(), dto.getId())) {
				throw new RuntimeException("Đường dẫn (Slug) đã bị trùng với thương hiệu khác!");
			}
		}

		brand.setName(dto.getName());
		brand.setSlug(dto.getSlug());
		brand.setWebsite(dto.getWebsite());
		brand.setDescription(dto.getDescription());
		brand.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);

		if (dto.getLogo() != null) {
			brand.setLogo(dto.getLogo());
		}

		brandRepository.save(brand);
	}

	@Transactional
	public void delete(Long id) {
		Brand brand = brandRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Không tìm thấy thương hiệu!"));
		brandRepository.delete(brand);
	}

	@Transactional
	public boolean toggleStatus(Long id) {
		Brand brand = brandRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Không tìm thấy thương hiệu!"));
		brand.setIsActive(!brand.getIsActive());
		brandRepository.save(brand);
		return brand.getIsActive();
	}

	private BrandDTO toDTO(Brand brand) {
		return BrandDTO.builder().id(brand.getId()).name(brand.getName()).slug(brand.getSlug()).logo(brand.getLogo())
				.website(brand.getWebsite()).description(brand.getDescription()).isActive(brand.getIsActive()).build();
	}
}