package com.pazarix.entity;

import jakarta.persistence.*;

/** roles tablosu: ADMIN, SELLER, CUSTOMER */
@Entity
@Table(name = "roles")
public class Role {

    // Rol adları sabit: kodda "ADMIN" yazmak yerine Role.ADMIN (yazım hatasını derleyici yakalar)
    public static final String ADMIN = "ADMIN";
    public static final String SELLER = "SELLER";
    public static final String CUSTOMER = "CUSTOMER";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String name;

    public Role() {}

    /** Ekranda gösterilecek Türkçe ad (admin/users.html: ${u.role.displayName}) */
    public String getDisplayName() {
        if (ADMIN.equals(name)) return "Yönetici";
        if (SELLER.equals(name)) return "Satıcı (Üretici)";
        return "Müşteri (Tüketici)";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
