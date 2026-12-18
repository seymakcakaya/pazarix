package com.pazarix.service;

import com.pazarix.entity.Address;
import com.pazarix.repository.AddressRepository;
import com.pazarix.repository.OrderRepository;
import com.pazarix.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;


@Service
public class AddressService {
    private final AddressRepository addresses;
    private final OrderRepository orders;
    private final UserRepository users;

    public AddressService(AddressRepository addresses, OrderRepository orders, UserRepository users) {
        this.addresses = addresses;
        this.orders = orders;
        this.users = users;
    }

    public List<Address> list(Long userId) {
        return addresses.findByUserIdOrderByDefaultAddressDescIdAsc(userId);
    }

    public Address owned(Long id, Long userId) {
        Address a = addresses.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!a.getUser().getId().equals(userId)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return a;
    }

    @Transactional
    public Address save(Long userId, Long id, String title, String city, String district, String full, boolean makeDefault) {
        if (isBlank(title) || isBlank(city) || isBlank(district) || isBlank(full)) {
            throw new BusinessException("Tüm adres alanları zorunludur");
        }
        if (full.trim().length() < 10) throw new BusinessException("Açık adres en az 10 karakter olmalıdır");
        Address a = id == null ? new Address() : owned(id, userId);
        if (id == null) a.setUser(users.getReferenceById(userId));
        // ilk adres otomatik varsayılan olur
        boolean first = id == null && addresses.countByUserId(userId) == 0;
        if (makeDefault || first) {
            addresses.clearDefault(userId);
            a.setDefaultAddress(true);
        }
        a.setTitle(title.trim());
        a.setCity(city.trim());
        a.setDistrict(district.trim());
        a.setFullAddress(full.trim());
        return addresses.save(a);
    }

    @Transactional
    public void setDefault(Long id, Long userId) {
        Address a = owned(id, userId);
        addresses.clearDefault(userId);
        a.setDefaultAddress(true);
    }

    @Transactional
    public void delete(Long id, Long userId) {
        Address a = owned(id, userId);
        if (orders.existsByShippingAddressId(id)) {
            throw new BusinessException("Bu adres geçmiş siparişlerde kullanıldığı için silinemez");
        }
        addresses.delete(a);
    }

    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
}
