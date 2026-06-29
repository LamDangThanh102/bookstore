package com.bookstore.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bookstore.dto.coupon.CouponDTO;
import com.bookstore.entity.Coupon;
import com.bookstore.repository.CouponRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;

    public Page<CouponDTO> getFilteredCoupons(String keyword, Boolean status, Pageable pageable) {
        if (keyword != null && keyword.trim().isEmpty()) keyword = null;
        return couponRepository.searchAndFilter(keyword, status, pageable).map(this::toDTO);
    }

    public CouponDTO findById(Long id) {
        Coupon coupon = couponRepository.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy mã giảm giá!"));
        return toDTO(coupon);
    }

    @Transactional
    public void saveCoupon(CouponDTO dto) {
        // Kiểm tra thời gian hợp lệ
        if (dto.getEndDate().isBefore(dto.getStartDate())) {
            throw new RuntimeException("Ngày kết thúc phải lớn hơn ngày bắt đầu!");
        }
        
        // Chuẩn hóa Code: Chữ hoa, không dấu cách
        String normalizedCode = dto.getCode().trim().toUpperCase().replaceAll("\\s+", "");

        Coupon coupon;
        if (dto.getId() == null) {
            if (couponRepository.existsByCode(normalizedCode)) {
                throw new RuntimeException("Mã Code này đã tồn tại!");
            }
            coupon = new Coupon();
            coupon.setUsageCount(0); // Luôn bằng 0 khi tạo mới
        } else {
            if (couponRepository.existsByCodeAndIdNot(normalizedCode, dto.getId())) {
                throw new RuntimeException("Mã Code này đã bị trùng với voucher khác!");
            }
            coupon = couponRepository.findById(dto.getId()).orElseThrow();
        }

        coupon.setCode(normalizedCode);
        coupon.setName(dto.getName());
        coupon.setDiscountType(dto.getDiscountType());
        coupon.setDiscountValue(dto.getDiscountValue());
        coupon.setMaxDiscountAmount(dto.getMaxDiscountAmount());
        coupon.setMinOrderAmount(dto.getMinOrderAmount() != null ? dto.getMinOrderAmount() : 0L);
        coupon.setUsageLimit(dto.getUsageLimit());
        coupon.setStartDate(dto.getStartDate());
        coupon.setEndDate(dto.getEndDate());
        coupon.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);

        couponRepository.save(coupon);
    }

    @Transactional
    public boolean toggleStatus(Long id) {
        Coupon coupon = couponRepository.findById(id).orElseThrow();
        coupon.setIsActive(!coupon.getIsActive());
        couponRepository.save(coupon);
        return coupon.getIsActive();
    }

    @Transactional
    public void delete(Long id) {
        couponRepository.deleteById(id);
    }

    private CouponDTO toDTO(Coupon coupon) {
        return CouponDTO.builder()
                .id(coupon.getId())
                .code(coupon.getCode())
                .name(coupon.getName())
                .discountType(coupon.getDiscountType())
                .discountValue(coupon.getDiscountValue())
                .maxDiscountAmount(coupon.getMaxDiscountAmount())
                .minOrderAmount(coupon.getMinOrderAmount())
                .usageLimit(coupon.getUsageLimit())
                .usageCount(coupon.getUsageCount())
                .startDate(coupon.getStartDate())
                .endDate(coupon.getEndDate())
                .isActive(coupon.getIsActive())
                .build();
    }
}