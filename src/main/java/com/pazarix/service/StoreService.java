package com.pazarix.service;

import com.pazarix.entity.Store;
import com.pazarix.repository.StoreRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class StoreService {
    private final StoreRepository stores;

    public StoreService(StoreRepository stores) {
        this.stores = stores;
    }

    /** Giriş yapan satıcının mağazası */
    public Store ofSeller(Long sellerId) {
        return stores.findBySellerId(sellerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Mağaza bulunamadı"));
    }

    public Store get(Long id) {
        return stores.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public List<Store> all() {
        return stores.findAllByOrderByApprovedAscIdDesc();
    }

    @Transactional
    public Store updateProfile(Long sellerId, String name, String description) {
        Store s = ofSeller(sellerId);
        if (name == null || name.trim().length() < 2) throw new BusinessException("Mağaza adı en az 2 karakter olmalıdır");
        if (stores.existsByStoreNameIgnoreCaseAndIdNot(name.trim(), s.getId())) {
            throw new BusinessException("Bu mağaza adı başka bir satıcı tarafından kullanılıyor");
        }
        s.setStoreName(name.trim());
        s.setDescription(description == null || description.trim().isEmpty() ? null : description.trim());
        return s;
    }

    /** Admin: mağaza onayı aç/kapat */
    @Transactional
    public Store toggleApproved(Long storeId) {
        Store s = get(storeId);
        s.setApproved(!s.isApproved());
        return s;
    }
}
