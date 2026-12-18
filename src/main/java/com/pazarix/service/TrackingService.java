package com.pazarix.service;

import com.pazarix.dto.TrackingEvent;
import com.pazarix.dto.Tracking;
import com.pazarix.entity.Order;
import com.pazarix.entity.OrderStatus;
import com.pazarix.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * KARGO TAKİBİ (MOCK)
 * Gerçek bir kargo firmasına bağlanılmaz. Takip numarası, firma ve kargo hareketleri
 * siparişin numarası, tarihi, adresi ve durumundan her seferinde aynı şekilde üretilir.
 * Bu yüzden veritabanında ek tablo gerekmez; sipariş durumu değiştikçe takip ekranı da ilerler.
 */
@Service
public class TrackingService {

    private static final String[] CARRIERS = {"HızlıKargo (demo)", "Anadolu Lojistik (demo)", "Martı Express (demo)"};
    private static final long BASE = 7_340_000L, FACTOR = 7_919L;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final OrderRepository orders;

    public TrackingService(OrderRepository orders) {
        this.orders = orders;
    }

    /** Sipariş id'sinden geri çözülebilen sahte takip numarası: PZK + 10 hane */
    public static String trackingNo(Long orderId) {
        return "PZK" + String.format("%010d", BASE + orderId * FACTOR);
    }

    /** Herkese açık sorgu: takip numarasından siparişi bulur (bulamazsa null). */
    public Tracking lookup(String trackingNo) {
        if (trackingNo == null) return null;
        String t = trackingNo.trim().toUpperCase();
        if (!t.matches("PZK\\d{10}")) return null;
        long n = Long.parseLong(t.substring(3)) - BASE;
        if (n <= 0 || n % FACTOR != 0) return null;
        Order order = orders.findById(n / FACTOR).orElse(null);
        if (order == null) return null;
        return track(order);
    }

    public Tracking track(Order o) {
        LocalDateTime t0 = o.getCreatedAt(), now = LocalDateTime.now();
        String city = o.getShippingAddress().getCity(), district = o.getShippingAddress().getDistrict();
        List<TrackingEvent> ev = new ArrayList<>();
        OrderStatus s = o.getStatus();

        ev.add(new TrackingEvent(fmt(t0, t0, now,0), "Sipariş alındı", "Pazarix", "bi-bag-check"));
        if (s == OrderStatus.CANCELLED) {
            ev.add(new TrackingEvent(fmt(t0.plusHours(1), t0, now,0), "Sipariş iptal edildi, kargoya verilmedi", "Pazarix", "bi-x-circle"));
        } else {
            ev.add(new TrackingEvent(fmt(t0.plusHours(2), t0, now,50), "Satıcı siparişi hazırlıyor", "Satıcı deposu", "bi-box-seam"));
            if (s == OrderStatus.SHIPPED || s == OrderStatus.DELIVERED) {
                ev.add(new TrackingEvent(fmt(t0.plusDays(1).withHour(10).withMinute(5), t0, now,40), "Kargoya verildi", "Çıkış şubesi", "bi-truck"));
                ev.add(new TrackingEvent(fmt(t0.plusDays(1).withHour(22).withMinute(30), t0, now,30), "Transfer merkezinde", "Aktarma merkezi", "bi-building"));
                ev.add(new TrackingEvent(fmt(t0.plusDays(2).withHour(8).withMinute(20), t0, now,20), "Varış şubesine ulaştı", district + " şubesi, " + city, "bi-geo-alt"));
            }
            if (s == OrderStatus.DELIVERED) {
                ev.add(new TrackingEvent(fmt(t0.plusDays(2).withHour(9).withMinute(10), t0, now,10), "Dağıtıma çıktı", district + ", " + city, "bi-scooter"));
                ev.add(new TrackingEvent(fmt(t0.plusDays(2).withHour(14).withMinute(45), t0, now,0), "Teslim edildi", district + ", " + city, "bi-house-check"));
            }
        }
        java.util.Collections.reverse(ev); // en yeni hareket en üstte

        int step;
        switch (s) {
            case PREPARING: step = 1; break;
            case SHIPPED:   step = 2; break;
            case DELIVERED:
            case RETURNED:  step = 4; break;
            default:        step = 0; // CANCELLED
        }
        // Tahmini teslim: siparişten 2 gün sonra, ama geçmiş bir tarih gösterilmez (en erken yarın)
        LocalDateTime etaDate = t0.plusDays(2).isBefore(now.plusDays(1)) ? now.plusDays(1) : t0.plusDays(2);
        String eta = s == OrderStatus.DELIVERED || s == OrderStatus.CANCELLED ? null : etaDate.format(DAY);
        String carrier = CARRIERS[(int) (o.getId() % CARRIERS.length)];
        return new Tracking(trackingNo(o.getId()), carrier, o.getOrderNo(), s.name(), s.getLabel(), step,
                district + " / " + city, eta, ev);
    }

    /**
     * Gelecekte kalan sahte zamanları "şimdi"den biraz öncesine çeker (yeni siparişte tarih ileri gitmesin),
     * ama hiçbir hareket sipariş zamanından önceye düşmez.
     */
    private static String fmt(LocalDateTime t, LocalDateTime t0, LocalDateTime now, int minutesBeforeNow) {
        LocalDateTime cap = now.minusMinutes(minutesBeforeNow);
        LocalDateTime v = t.isAfter(cap) ? cap : t;
        return (v.isBefore(t0) ? t0 : v).format(FMT);
    }
}
