package com.pazarix.dto;

import jakarta.validation.constraints.*;


public class RegisterForm {
    @NotBlank(message = "Ad soyad zorunludur")
    @Size(min = 3, max = 80, message = "Ad soyad 3-80 karakter olmalıdır")
    private String fullName;

    @NotBlank(message = "E-posta zorunludur")
    @Email(message = "Geçerli bir e-posta giriniz")
    private String email;

    @NotBlank(message = "Şifre zorunludur")
    @Size(min = 6, max = 64, message = "Şifre en az 6 karakter olmalıdır")
    private String password;

    @NotBlank(message = "Şifre tekrarı zorunludur")
    private String passwordConfirm;

    @NotBlank(message = "Hesap türü seçiniz")
    @Pattern(regexp = "CUSTOMER|SELLER", message = "Geçersiz hesap türü")
    private String role = "CUSTOMER";

    @Size(max = 60, message = "Mağaza adı en fazla 60 karakter olabilir")
    private String storeName;

    @AssertTrue(message = "Kullanım koşullarını kabul etmelisiniz")
    private boolean terms;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getPasswordConfirm() { return passwordConfirm; }
    public void setPasswordConfirm(String passwordConfirm) { this.passwordConfirm = passwordConfirm; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getStoreName() { return storeName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }
    public boolean isTerms() { return terms; }
    public void setTerms(boolean terms) { this.terms = terms; }
}
