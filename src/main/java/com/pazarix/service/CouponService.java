package com.pazarix.service;

import com.pazarix.entity.Coupon;
import com.pazarix.entity.DiscountType;
import com.pazarix.repository.CouponRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
public class CouponService {
    private final CouponRepository coupons;

    public CouponService(CouponRepository coupons) {
        this.coupons = coupons;
    }


    public Coupon validate(String code, BigDecimal subtotal) {
        if (code == null || code.trim().isEmpty()) throw new BusinessException("Kupon kodu giriniz");
        Coupon c = coupons.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new BusinessException("Geçersiz kupon kodu"));
        if (!c.isActive()) throw new BusinessException("Bu kupon artık geçerli değil");
        if (c.isExpired()) throw new BusinessException("Bu kuponun süresi dolmuş");
        if (subtotal.compareTo(c.getMinOrderAmount()) < 0) {
            throw new BusinessException("Bu kupon en az " + c.getMinOrderAmount().stripTrailingZeros().toPlainString()
                    + " ₺ tutarındaki siparişlerde geçerlidir");
        }
        return c;
    }

    public List<Coupon> all() {
        return coupons.findAllByOrderByIdDesc();
    }

    public Coupon get(Long id) {
        return coupons.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional
    public Coupon save(Long id, String code, String type, BigDecimal value, BigDecimal minAmount,
                       String expiry, boolean active) {
        if (code == null || !code.trim().matches("[A-Za-z0-9]{3,20}")) {
            throw new BusinessException("Kupon kodu 3-20 harf/rakam olmalıdır");
        }
        String c = code.trim().toUpperCase();
        boolean dup = id == null ? coupons.existsByCodeIgnoreCase(c) : coupons.existsByCodeIgnoreCaseAndIdNot(c, id);
        if (dup) throw new BusinessException("Bu kupon kodu zaten var");
        DiscountType t;
        try { t = DiscountType.valueOf(type); } catch (Exception e) { throw new BusinessException("İndirim türü seçiniz"); }
        if (value == null || value.signum() <= 0) throw new BusinessException("İndirim değeri 0'dan büyük olmalıdır");
        if (t == DiscountType.PERCENT && value.compareTo(BigDecimal.valueOf(90)) > 0) {
            throw new BusinessException("Yüzde indirim en fazla %90 olabilir");
        }
        try { LocalDate.parse(expiry); } catch (DateTimeParseException | NullPointerException e) {
            throw new BusinessException("Geçerli bir son kullanma tarihi seçiniz");
        }
        Coupon k = id == null ? new Coupon() : get(id);
        k.setCode(c);
        k.setDiscountType(t);
        k.setDiscountValue(value);
        k.setMinOrderAmount(minAmount == null || minAmount.signum() < 0 ? BigDecimal.ZERO : minAmount);
        k.setExpiryDate(LocalDate.parse(expiry));
        k.setActive(active);
        return coupons.save(k);
    }

    @Transactional
    public void delete(Long id) {
        // orders.coupon_id ON DELETE SET NULL olduğu için geçmiş siparişler bozulmaz
        coupons.delete(get(id));
    }
}
