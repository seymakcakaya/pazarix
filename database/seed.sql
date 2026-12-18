-- =====================================================================
--  PAZARIX - Demo verileri (INSERT script'leri) - PostgreSQL
--  Tüm demo kullanıcıların şifresi: 123456 (BCrypt ile şifrelenmiş hali yazılı)

--
--  INSERT'ler yabancı anahtar sırasına göre dizilmiştir: bir satırın işaret ettiği
--  satır (ör. users.role_id -> roles.id) her zaman daha önce eklenir.
--  Dosya tekrar tekrar çalıştırılabilir: en baştaki TRUNCATE tabloları boşaltır.
--
--  Demo hesaplar:
--    admin@pazarix.com   ADMIN
--    satici@pazarix.com  SELLER   (TeknoDünya)
--    moda@pazarix.com    SELLER   (Elif Butik)
--    yeni@pazarix.com    SELLER   (Doğa Organik, admin onayı bekliyor)
--    musteri@pazarix.com CUSTOMER (Ayşe)
--    mehmet@pazarix.com  CUSTOMER (Mehmet)
-- =====================================================================

-- Önce tabloları boşalt ve id sayaçlarını 1'e döndür (CASCADE: bağlı tablolar da boşalır)
TRUNCATE roles, users, stores, categories, products, addresses, cart_items, favorites,
         reviews, coupons, orders, order_items, returns
RESTART IDENTITY CASCADE;

-- Roller ve kullanıcılar ----------------------------------------------------
INSERT INTO roles (id, name) VALUES (1,'ADMIN'), (2,'SELLER'), (3,'CUSTOMER');

INSERT INTO users (id, role_id, full_name, email, password_hash, phone, is_active, created_at) VALUES
 (1, 1, 'Sistem Yöneticisi', 'admin@pazarix.com',   '$2b$10$DxEbmSEdgxIy8OrFf32nM.neR2Fgmrt5C.qRwCbGcZJ7T3QX9R67.', NULL, TRUE, '2026-10-01 09:00:00'),
 (2, 2, 'Ahmet Yılmaz',      'satici@pazarix.com',  '$2b$10$DxEbmSEdgxIy8OrFf32nM.neR2Fgmrt5C.qRwCbGcZJ7T3QX9R67.', NULL, TRUE, '2026-10-02 10:00:00'),
 (3, 2, 'Elif Demir',        'moda@pazarix.com',    '$2b$10$DxEbmSEdgxIy8OrFf32nM.neR2Fgmrt5C.qRwCbGcZJ7T3QX9R67.', NULL, TRUE, '2026-10-03 11:00:00'),
 (4, 3, 'Ayşe Kaya',         'musteri@pazarix.com', '$2b$10$DxEbmSEdgxIy8OrFf32nM.neR2Fgmrt5C.qRwCbGcZJ7T3QX9R67.', '0532 111 22 33', TRUE, '2026-10-04 12:00:00'),
 (5, 3, 'Mehmet Can',        'mehmet@pazarix.com',  '$2b$10$DxEbmSEdgxIy8OrFf32nM.neR2Fgmrt5C.qRwCbGcZJ7T3QX9R67.', '0533 444 55 66', TRUE, '2026-10-05 13:00:00'),
 (6, 2, 'Zeynep Arslan',     'yeni@pazarix.com',    '$2b$10$DxEbmSEdgxIy8OrFf32nM.neR2Fgmrt5C.qRwCbGcZJ7T3QX9R67.', NULL, TRUE, '2026-11-26 14:00:00');

INSERT INTO stores (id, seller_id, store_name, description, is_approved, created_at) VALUES
 (1, 2, 'TeknoDünya',   'Elektronik ve ev aletlerinde uygun fiyat.', TRUE, '2026-10-02 10:05:00'),
 (2, 3, 'Elif Butik',   'Günlük şık giyim ve kozmetik.',              TRUE, '2026-10-03 11:05:00'),
 (3, 6, 'Doğa Organik', 'Köyden doğal ürünler.',                       FALSE, '2026-11-26 14:05:00');

INSERT INTO categories (id, name, description, icon) VALUES
 (1, 'Elektronik',     'Telefon, bilgisayar, kulaklık ve aksesuarlar', 'bi-laptop'),
 (2, 'Moda',           'Kadın, erkek ve çocuk giyim',                 'bi-bag-heart'),
 (3, 'Ev & Yaşam',     'Mutfak, dekorasyon ve ev tekstili',           'bi-house-heart'),
 (4, 'Kozmetik',       'Bakım ve kişisel ürünler',                     'bi-droplet-half'),
 (5, 'Spor & Outdoor', 'Spor giyim, ekipman ve kamp malzemeleri',      'bi-bicycle'),
 (6, 'Gıda',           'Doğal ve organik gıda ürünleri',               'bi-basket');

INSERT INTO products (id, store_id, category_id, name, description, price, stock, image_url, is_active) VALUES
 (1,  1, 1, 'Kablosuz Bluetooth Kulaklık', 'Aktif gürültü engelleme, 30 saat pil ömrü, hızlı şarj.',         899.90, 40, NULL, TRUE),
 (2,  1, 1, 'Akıllı Saat Pro',            'Nabız, uyku ve adım takibi. 1.4" AMOLED ekran, suya dayanıklı.', 1749.00, 25, NULL, TRUE),
 (3,  1, 1, 'Mekanik Oyuncu Klavyesi',    'RGB aydınlatma, kırmızı switch, Türkçe Q düzen.',               1299.50, 15, NULL, TRUE),
 (4,  1, 1, '20.000 mAh Powerbank',       'Çift USB-C çıkış, 22.5W hızlı şarj desteği.',                    549.00, 60, NULL, TRUE),
 (5,  1, 1, 'Kablosuz Oyuncu Mouse',      '16000 DPI, 70 saat pil, 6 programlanabilir tuş.',                 699.00,  0, NULL, TRUE),
 (6,  2, 2, 'Oversize Basic Tişört',      '%100 pamuk, unisex kalıp, 6 farklı renk.',                       249.90,120, NULL, TRUE),
 (7,  2, 2, 'Yüksek Bel Mom Jean',        'Esnek denim kumaş, açık mavi yıkama.',                            599.00, 45, NULL, TRUE),
 (8,  2, 2, 'Örme Kazak',                 'Yumuşak dokulu triko, kış sezonu.',                               449.00, 30, NULL, TRUE),
 (9,  2, 4, 'Nemlendirici Yüz Kremi 50ml','Hyaluronik asit içerir, tüm cilt tipleri için.',                  189.90, 80, NULL, TRUE),
 (10, 2, 3, 'Dekoratif Kırlent Seti (2li)','Kadife kumaş, 45x45 cm, fermuarlı.',                             299.00, 35, NULL, TRUE),
 (11, 1, 3, 'Türk Kahvesi Makinesi',      'Köpük ayarlı, 4 fincan kapasiteli, sesli uyarı.',                1099.00, 20, NULL, TRUE),
 (12, 1, 5, 'Yoga Matı 6mm',              'Kaymaz yüzey, taşıma askılı.',                                    279.00, 50, NULL, TRUE),
 (13, 1, 5, 'Kamp Sandalyesi',            'Katlanabilir, alüminyum gövde, 120 kg taşıma.',                   489.00, 12, NULL, TRUE),
 (14, 2, 2, 'Deri Sırt Çantası',          'Suni deri, laptop bölmeli.',                                      799.00, 10, NULL, TRUE),
 (15, 2, 4, 'Deneme Parfüm (Moderasyon)', 'Admin tarafından yayından kaldırılmış örnek ürün.',               99.00,  5, NULL, FALSE),
 (16, 3, 6, 'Organik Çiçek Balı 850g',    'Mağaza onayı beklediği için vitrinde görünmez.',                 420.00, 30, NULL, TRUE);

INSERT INTO addresses (id, user_id, title, city, district, full_address, is_default) VALUES
 (1, 4, 'Ev', 'İstanbul', 'Esenler',  'Davutpaşa Mah. Kampüs Cad. No:10 D:5', TRUE),
 (2, 4, 'İş', 'İstanbul', 'Beşiktaş', 'Yıldız Mah. Barbaros Bulvarı No:34',     FALSE),
 (3, 5, 'Ev', 'Ankara',   'Çankaya',  'Kızılay Mah. Atatürk Bulvarı No:100 D:12', TRUE);

INSERT INTO coupons (id, code, discount_type, discount_value, min_order_amount, expiry_date, is_active) VALUES
 (1, 'HOSGELDIN10', 'PERCENT', 10,  200, '2027-12-31', TRUE),
 (2, 'INDIRIM50',   'FIXED',   50,  500, '2027-06-30', TRUE),
 (3, 'KIS25',       'PERCENT', 25, 1500, '2027-03-01', TRUE),
 (4, 'ESKI20',      'PERCENT', 20,    0, '2026-01-01', TRUE);

-- Siparişler -------------------------------------------------------------
-- #1 Ayşe: 899.90 + 2x249.90 = 1399.70 · HOSGELDIN10 (-139.97) · final 1259.73 · TESLİM
-- #2 Mehmet: 1749.00 · INDIRIM50 (-50) · final 1699.00 · KARGODA
-- #3 Ayşe: 1099 + 449 = 1548.00 · kuponsuz · final 1548.00 · HAZIRLANIYOR
INSERT INTO orders (id, customer_id, shipping_address_id, coupon_id, total_amount, final_amount, status, created_at) VALUES
 (1, 4, 1, 1,    1399.70, 1259.73, 'DELIVERED', '2026-11-01 14:30:00'),
 (2, 5, 3, 2,    1749.00, 1699.00, 'SHIPPED',   '2026-11-15 16:45:00'),
 (3, 4, 1, NULL, 1548.00, 1548.00, 'PREPARING', '2026-11-25 09:15:00');

INSERT INTO order_items (order_id, product_id, quantity, unit_price, status) VALUES
 (1, 1,  1,  899.90, 'DELIVERED'),
 (1, 6,  2,  249.90, 'DELIVERED'),
 (2, 2,  1, 1749.00, 'SHIPPED'),
 (3, 11, 1, 1099.00, 'PREPARING'),
 (3, 8,  1,  449.00, 'PREPARING');

INSERT INTO reviews (user_id, product_id, rating, comment, created_at) VALUES
 (4, 1, 5, 'Ses kalitesi harika, gürültü engelleme çok başarılı.', '2026-11-05 18:00:00'),
 (5, 1, 4, 'Fiyatına göre çok iyi, kutu biraz hasarlı geldi.',      '2026-11-06 19:00:00'),
 (4, 6, 5, 'Kumaşı kaliteli, tam kalıp.',                          '2026-11-07 20:00:00'),
 (5, 2, 4, 'Pil ömrü beklediğimden iyi.',                          '2026-11-18 21:00:00');

-- İade talepleri ------------------------------------------------------------
-- Ayşe, 1 nolu siparişteki 2 tişört için iade talebi açtı (Elif Butik onay bekliyor).
-- İade tutarı = kalem tutarı × (ödenen / ara toplam) = 499.80 × 1259.73 / 1399.70 = 449.82
INSERT INTO returns (order_item_id, customer_id, reason, status, refund_amount, created_at) VALUES
 (2, 4, 'Beden küçük geldi', 'REQUESTED', 449.82, '2026-11-10 11:30:00');

INSERT INTO favorites (user_id, product_id) VALUES (4, 2), (4, 7), (5, 1);
INSERT INTO cart_items (user_id, product_id, quantity) VALUES (4, 3, 1), (4, 9, 2);

-- Kimlik (identity) sayaçlarını, id'si elle verilen satırlardan sonrasına taşı;
-- yoksa uygulamanın ilk INSERT'i "duplicate key" hatası verir.
DO $$
DECLARE t TEXT;
BEGIN
  FOREACH t IN ARRAY ARRAY['roles','users','stores','categories','products','addresses','coupons',
                           'orders','order_items','reviews','returns','favorites','cart_items'] LOOP
    EXECUTE format('SELECT setval(pg_get_serial_sequence(%L, ''id''), COALESCE((SELECT MAX(id) FROM %I), 0) + 1, false)', t, t);
  END LOOP;
END $$;
