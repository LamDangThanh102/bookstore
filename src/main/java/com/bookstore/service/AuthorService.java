package com.bookstore.service;

import com.bookstore.dto.product.AuthorDTO;
import com.bookstore.entity.Author;
import com.bookstore.repository.AuthorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class AuthorService {

    private final AuthorRepository authorRepository;
    private final FileUploadService fileUploadService;

    public Page<AuthorDTO> getFilteredAuthors(String keyword, Pageable pageable) {
        if (keyword != null && keyword.trim().isEmpty()) {
            keyword = null;
        }
        return authorRepository.searchAdmin(keyword != null ? keyword : "", pageable).map(this::toDTO);
    }

    public AuthorDTO findById(Long id) {
        Author author = authorRepository.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy tác giả"));
        return toDTO(author);
    }

    @Transactional
    public void saveAuthor(AuthorDTO dto, MultipartFile avatarFile) throws Exception {
        if (avatarFile != null && !avatarFile.isEmpty()) {
            String avatarUrl = fileUploadService.upload(avatarFile, "authors");
            dto.setAvatarUrl(avatarUrl);
        }

        Author author;
        if (dto.getId() == null) {
            if (authorRepository.existsBySlug(dto.getSlug())) throw new RuntimeException("Slug đã tồn tại!");
            author = new Author();
        } else {
            author = authorRepository.findById(dto.getId()).orElseThrow();
        }

        author.setName(dto.getName());
        author.setPenName(dto.getPenName());
        author.setSlug(dto.getSlug());
        author.setBiography(dto.getBiography());
        author.setBirthDate(dto.getBirthDate());
        author.setDeathDate(dto.getDeathDate());
        author.setNationality(dto.getNationality());
        author.setWebsiteUrl(dto.getWebsiteUrl());
        author.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        
        if (dto.getAvatarUrl() != null) {
            author.setAvatarUrl(dto.getAvatarUrl());
        }

        authorRepository.save(author);
    }

    @Transactional
    public boolean toggleStatus(Long id) {
        Author author = authorRepository.findById(id).orElseThrow();
        author.setIsActive(!author.getIsActive());
        authorRepository.save(author);
        return author.getIsActive();
    }

    @Transactional
    public void delete(Long id) {
        authorRepository.deleteById(id);
    }

    private AuthorDTO toDTO(Author author) {
        AuthorDTO dto = new AuthorDTO();
        dto.setId(author.getId());
        dto.setName(author.getName());
        dto.setPenName(author.getPenName());
        dto.setSlug(author.getSlug());
        dto.setBiography(author.getBiography());
        dto.setAvatarUrl(author.getAvatarUrl());
        dto.setBirthDate(author.getBirthDate());
        dto.setDeathDate(author.getDeathDate());
        dto.setNationality(author.getNationality());
        dto.setWebsiteUrl(author.getWebsiteUrl());
        dto.setIsActive(author.getIsActive());
        dto.setProductCount(author.getProducts() != null ? author.getProducts().size() : 0);
        return dto;
    }
}