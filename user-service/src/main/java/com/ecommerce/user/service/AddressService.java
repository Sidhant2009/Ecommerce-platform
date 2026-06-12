package com.ecommerce.user.service;

import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.user.dto.AddressDto;
import com.ecommerce.user.dto.AddressRequest;
import com.ecommerce.user.entity.Address;
import com.ecommerce.user.mapper.AddressMapper;
import com.ecommerce.user.repository.AddressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressService {

    private final AddressRepository addressRepository;
    private final AddressMapper addressMapper;

    public List<AddressDto> getUserAddresses(Long userId) {
        return addressMapper.toDtoList(addressRepository.findByUserId(userId));
    }

    public AddressDto getAddress(Long userId, Long addressId) {
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", "id", addressId));
        return addressMapper.toDto(address);
    }

    @Transactional
    public AddressDto createAddress(Long userId, AddressRequest request) {
        Address address = addressMapper.toEntity(request);
        address.setUserId(userId);

        if (Boolean.TRUE.equals(request.getIsDefault())) {
            addressRepository.clearDefaults(userId);
        }
        address = addressRepository.save(address);
        return addressMapper.toDto(address);
    }

    @Transactional
    public AddressDto updateAddress(Long userId, Long addressId, AddressRequest request) {
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", "id", addressId));

        if (Boolean.TRUE.equals(request.getIsDefault())) {
            addressRepository.clearDefaults(userId);
        }

        address.setAddressType(request.getAddressType());
        address.setLabel(request.getLabel());
        address.setFullName(request.getFullName());
        address.setStreet(request.getStreet());
        address.setStreet2(request.getStreet2());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setZipCode(request.getZipCode());
        address.setCountry(request.getCountry());
        address.setPhone(request.getPhone());
        address.setIsDefault(request.getIsDefault());

        address = addressRepository.save(address);
        return addressMapper.toDto(address);
    }

    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", "id", addressId));
        addressRepository.delete(address);
    }
}