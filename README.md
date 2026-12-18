# Pazarix: Çok Satıcılı E-Ticaret Sitesi

Web Programlama dönem projesi. Müşterilerin farklı mağazalardan alışveriş yaptığı, satıcıların kendi mağazasını yönettiği, yöneticinin sistemi denetlediği bir e-ticaret uygulaması.

**Teknolojiler:** Java 17 · Spring Boot 3.3 (MVC, Data JPA, Security) · PostgreSQL · Thymeleaf · Bootstrap 5 · jQuery (AJAX) · Vue 3

## Özellikler

| Rol | Yapabildikleri |
|---|---|
| **Müşteri** | Ürün arama/filtreleme, sepet, kuponla sipariş, sipariş iptali, iade talebi, kargo takibi, favoriler, adres defteri, ürün değerlendirme |
| **Satıcı** | Kayıtta mağaza açma (admin onayıyla), ürün ekleme/düzenleme/silme, stok, gelen siparişlerin durumunu güncelleme, iade taleplerini onaylama/reddetme, mağaza yorumları |
| **Herkes (giriş yapmış)** | Hesap bilgilerini güncelleme: ad soyad, telefon, şifre değiştirme (`/account`) |
| **Yönetici** | Kullanıcıları aktif/pasif yapma, mağaza onayı, kategori ve kupon yönetimi (CRUD), tüm siparişler, yorum moderasyonu |

## Veritabanı (13 tablo)

`roles`, `users`, `stores`, `categories`, `products`, `addresses`, `cart_items`, `favorites`, `reviews`, `coupons`, `orders`, `order_items`, `returns`

## Nasıl çalıştırılır?

**Gerekenler:** JDK 17+, PostgreSQL, IntelliJ IDEA

1. pgAdmin'de `pazarix` adında bir veritabanı oluşturun.
2. Bu veritabanında Query Tool ile önce `database/schema.sql`, sonra `database/seed.sql` dosyasını çalıştırın.
3. Projeyi IntelliJ'de açın. Run ayarlarında *Environment variables* alanına `DB_PASSWORD=postgres_şifreniz` yazın.
4. `PazarixApplication` sınıfını ▶ ile çalıştırın.
5. Tarayıcıda <http://localhost:8080> adresini açın.

Demo hesapların hepsinin şifresi `123456`: `admin@pazarix.com`, `satici@pazarix.com`, `musteri@pazarix.com`
