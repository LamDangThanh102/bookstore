package com.bookstore.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bookstore.dto.user.AddressDTO;
import com.bookstore.entity.Address;
import com.bookstore.entity.User;
import com.bookstore.repository.AddressRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AddressService {

    private final AddressRepository addressRepository;

    @Transactional
    public void saveAddress(User user, AddressDTO dto) {
        Address address;
        
        // Cập nhật hoặc Thêm mới
        if (dto.getId() != null) {
            address = addressRepository.findById(dto.getId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy địa chỉ"));
            if (!address.getUser().getId().equals(user.getId())) {
                throw new RuntimeException("Không có quyền thao tác");
            }
        } else {
            address = new Address();
            address.setUser(user);
        }

        address.setRecipientName(dto.getRecipientName());
        address.setRecipientPhone(dto.getRecipientPhone());
        address.setProvinceCode(dto.getProvinceCode());
        address.setProvinceName(dto.getProvinceName());
        address.setDistrictCode(dto.getDistrictCode());
        address.setDistrictName(dto.getDistrictName());
        address.setWardCode(dto.getWardCode());
        address.setWardName(dto.getWardName());
        address.setStreetAddress(dto.getStreetAddress());

        // Logic xử lý Mặc định
        List<Address> userAddresses = addressRepository.findByUser(user);
        
        if (dto.getIsDefault() != null && dto.getIsDefault()) {
            // Tắt mặc định của tất cả địa chỉ cũ
            for (Address a : userAddresses) {
                a.setIsDefault(false);
            }
            addressRepository.saveAll(userAddresses);
            address.setIsDefault(true);
        } else if (userAddresses.isEmpty() && dto.getId() == null) {
            // Nếu đây là địa chỉ đầu tiên được thêm vào -> Tự động cho làm mặc định
            address.setIsDefault(true);
        } else {
            address.setIsDefault(false);
        }

        addressRepository.save(address);
    }

    @Transactional
    public void deleteAddress(User user, Long addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy địa chỉ"));
        if (!address.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Không có quyền thao tác");
        }
        addressRepository.delete(address);
    }
    
    public List<Address> findByUserId(Long userId) {
        User user = new User();
        user.setId(userId);
        return addressRepository.findByUser(user);
    }

    @Transactional
    public void setDefaultAddress(User user, Long addressId) {
        List<Address> userAddresses = addressRepository.findByUser(user);
        
        for (Address a : userAddresses) {
            if (a.getId().equals(addressId)) {
                a.setIsDefault(true);
            } else {
                a.setIsDefault(false);
            }
        }
        addressRepository.saveAll(userAddresses);
    }
}