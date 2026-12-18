package com.pazarix.service;

import com.pazarix.dto.RegisterForm;
import com.pazarix.entity.Role;
import com.pazarix.entity.Store;
import com.pazarix.entity.User;
import com.pazarix.repository.RoleRepository;
import com.pazarix.repository.StoreRepository;
import com.pazarix.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UserService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final StoreRepository stores;
    private final PasswordEncoder encoder;

    public UserService(UserRepository users, RoleRepository roles, StoreRepository stores,
                       PasswordEncoder encoder) {
        this.users = users;
        this.roles = roles;
        this.stores = stores;
        this.encoder = encoder;
    }

    public boolean emailExists(String email) {
        return email != null && users.existsByEmailIgnoreCase(email.trim());
    }

    public boolean storeNameExists(String name) {
        return name != null && stores.existsByStoreNameIgnoreCase(name.trim());
    }

    public User get(Long id) {
        return users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public List<User> list(String roleName) {
        return (roleName == null || roleName.trim().isEmpty())
                ? users.findAllByOrderByIdDesc()
                : users.findByRole_NameOrderByIdDesc(roleName);
    }

    /**
     * Kayıt: sadece MÜŞTERİ veya SATICI olunabilir (ADMIN kayıtla oluşturulamaz).
     *  - Satıcı  -> onay bekleyen (is_approved = 0) mağaza açılır
     */
    @Transactional
    public User register(RegisterForm f) {
        if (!Role.CUSTOMER.equals(f.getRole()) && !Role.SELLER.equals(f.getRole())) {
            throw new BusinessException("Geçersiz hesap türü");
        }
        if (emailExists(f.getEmail())) throw new BusinessException("Bu e-posta adresi zaten kayıtlı");

        User u = new User();
        u.setFullName(f.getFullName().trim());
        u.setEmail(f.getEmail().trim().toLowerCase());
        u.setPasswordHash(encoder.encode(f.getPassword()));
        u.setRole(roles.findByName(f.getRole()).orElseThrow(() -> new BusinessException("Rol bulunamadı")));
        u.setActive(true);
        u = users.save(u);

        if (Role.SELLER.equals(f.getRole())) {
            if (storeNameExists(f.getStoreName())) throw new BusinessException("Bu mağaza adı kullanılıyor");
            Store s = new Store();
            s.setSeller(u);
            s.setStoreName(f.getStoreName().trim());
            s.setApproved(false);
            stores.save(s);
        }
        return u;
    }

    /** Hesap bilgileri: ad soyad ve telefon güncellenir (e-posta giriş adı olduğu için değişmez). */
    @Transactional
    public User updateProfile(Long userId, String fullName, String phone) {
        if (fullName == null || fullName.trim().length() < 3) throw new BusinessException("Ad soyad en az 3 karakter olmalıdır");
        if (fullName.trim().length() > 80) throw new BusinessException("Ad soyad en fazla 80 karakter olabilir");
        String p = phone == null ? "" : phone.trim();
        if (!p.isEmpty() && !p.matches("[0-9 +()-]{10,20}")) throw new BusinessException("Geçerli bir telefon numarası giriniz");
        User u = get(userId);
        u.setFullName(fullName.trim());
        u.setPhone(p.isEmpty() ? null : p);
        return u;
    }

    /** Şifre değiştirme: önce mevcut şifre BCrypt ile doğrulanır, yeni şifre BCrypt ile saklanır. */
    @Transactional
    public void changePassword(Long userId, String current, String newPassword, String confirm) {
        User u = get(userId);
        if (current == null || !encoder.matches(current, u.getPasswordHash())) throw new BusinessException("Mevcut şifreniz hatalı");
        if (newPassword == null || newPassword.length() < 6) throw new BusinessException("Yeni şifre en az 6 karakter olmalıdır");
        if (!newPassword.equals(confirm)) throw new BusinessException("Yeni şifreler eşleşmiyor");
        u.setPasswordHash(encoder.encode(newPassword));
    }

    @Transactional
    public User toggleActive(Long id, Long currentUserId) {
        if (id.equals(currentUserId)) throw new BusinessException("Kendi hesabınızı pasif yapamazsınız");
        User u = get(id);
        u.setActive(!u.isActive());
        return u;
    }
}
