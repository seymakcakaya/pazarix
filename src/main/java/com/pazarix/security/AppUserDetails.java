package com.pazarix.security;

import com.pazarix.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/** Oturumdaki kullanıcı. Rol adı "ROLE_" önekiyle yetki (authority) olarak verilir: ROLE_ADMIN, ROLE_SELLER, ROLE_CUSTOMER */
public class AppUserDetails implements UserDetails {
    private final Long id;
    private final String email;
    private final String password;
    private final String fullName;
    private final String roleName;
    private final boolean active;

    public AppUserDetails(User u) {
        this.id = u.getId();
        this.email = u.getEmail();
        this.password = u.getPasswordHash();
        this.fullName = u.getFullName();
        this.roleName = u.getRole().getName();
        this.active = u.isActive();
    }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getRoleName() { return roleName; }
    public boolean isCustomer() { return "CUSTOMER".equals(roleName); }
    public boolean isSeller() { return "SELLER".equals(roleName); }
    public boolean isAdmin() { return "ADMIN".equals(roleName); }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + roleName));
    }

    @Override public String getPassword() { return password; }
    @Override public String getUsername() { return email; }
    @Override public boolean isEnabled() { return active; }
}
