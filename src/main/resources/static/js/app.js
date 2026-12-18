/* =====================================================================
 *  Pazarix - ortak istemci kodu (jQuery + AJAX + DOM)
 *  Sayfaya özel kodlar ilgili şablonun sonunda yer alır.
 * ===================================================================== */
(function ($) {
    "use strict";


    const csrfToken = $('meta[name="_csrf"]').attr("content");
    const csrfHeader = $('meta[name="_csrf_header"]').attr("content");
    $.ajaxSetup({
        beforeSend: function (xhr) {
            if (csrfToken) xhr.setRequestHeader(csrfHeader, csrfToken);
        }
    });

    function toast(message, type) {
        const el = document.createElement("div");
        el.className = "pz-toast " + (type || "success");
        const icon = document.createElement("i");
        icon.className = "bi me-2 " + (type === "error" ? "bi-x-circle" : "bi-check-circle");
        el.appendChild(icon);
        el.appendChild(document.createTextNode(message));
        document.getElementById("toastArea").appendChild(el);
        setTimeout(() => $(el).fadeOut(300, () => el.remove()), 2800);
    }

    function handleError(xhr) {
        if (xhr.status === 401) {
            toast("Lütfen önce giriş yapın", "error");
            setTimeout(() => (window.location.href = "/login"), 900);
            return;
        }
        const msg = xhr.responseJSON && xhr.responseJSON.message ? xhr.responseJSON.message : "Bir hata oluştu";
        toast(msg, "error");
    }

    function sendJson(method, url, data) {
        return $.ajax({ url: url, method: method, contentType: "application/json",
                        data: data ? JSON.stringify(data) : null, dataType: "json" });
    }

    function money(v) {
        return Number(v).toLocaleString("tr-TR", { minimumFractionDigits: 2, maximumFractionDigits: 2 }) + " ₺";
    }

    function updateCartBadge(count) {
        const $b = $("#cartBadge");
        $b.text(count).toggleClass("d-none", count === 0);
        $b.removeClass("badge-bump");
        void $b[0]?.offsetWidth; // animasyonu yeniden başlat
        $b.addClass("badge-bump");
    }

    $(document).on("click", ".js-add-cart", function () {
        const $btn = $(this);
        const qty = parseInt($($btn.data("qty-input")).val() || "1", 10);
        const original = $btn.html();
        $btn.prop("disabled", true).html('<span class="spinner-border spinner-border-sm"></span>');
        sendJson("POST", "/api/cart/add", { productId: $btn.data("id"), quantity: qty })
            .done(res => { updateCartBadge(res.cartCount); toast(res.message); })
            .fail(handleError)
            .always(() => $btn.prop("disabled", false).html(original));
    });


    $(document).on("click", ".js-fav", function (e) {
        e.preventDefault();
        const $btn = $(this);
        sendJson("POST", "/api/favorites/" + $btn.data("id") + "/toggle")
            .done(res => {
                // aynı ürüne ait tüm kalp butonlarını güncelle
                $('.js-fav[data-id="' + $btn.data("id") + '"]').each(function () {
                    $(this).toggleClass("active", res.favorited)
                        .find("i").toggleClass("bi-heart-fill", res.favorited).toggleClass("bi-heart", !res.favorited);
                });
                $btn.addClass("pop");
                setTimeout(() => $btn.removeClass("pop"), 300);
                toast(res.message);
                // Favoriler sayfasındaysak kartı DOM'dan kaldır
                if (!res.favorited && $btn.closest(".fav-col").length) {
                    $btn.closest(".fav-col").fadeOut(300, function () {
                        $(this).remove();
                        if ($(".fav-col").length === 0) $("#favEmpty").removeClass("d-none");
                    });
                }
            })
            .fail(handleError);
    });

    let searchTimer = null, focusIndex = -1;
    const $search = $("#liveSearch"), $results = $("#liveResults");

    $search.on("input", function () {
        clearTimeout(searchTimer);
        const q = $(this).val().trim();
        if (q.length < 2) { $results.addClass("d-none").empty(); return; }
        searchTimer = setTimeout(() => {
            $.getJSON("/api/public/search", { q: q }).done(list => renderResults(list, q));
        }, 250);
    });

    function renderResults(list, q) {
        $results.empty();
        focusIndex = -1;
        if (list.length === 0) {
            $results.append($("<div class='p-3 text-muted small'>").text('"' + q + '" için sonuç yok'));
        }
        list.forEach(p => {
            const $a = $("<a>").attr("href", "/product/" + p.id);
            const $thumb = $("<span class='thumb'>").append($("<i>").addClass("bi " + p.categoryIcon));
            const $info = $("<span class='flex-grow-1'>")
                .append($("<div class='fw-semibold small'>").text(p.name))
                .append($("<div class='text-muted small'>").text(p.category + " · " + (p.store || "")));
            $a.append($thumb, $info, $("<span class='fw-bold text-brand small'>").text(money(p.price)));
            $results.append($a);
        });
        $results.append($("<a class='justify-content-center small text-brand'>")
            .attr("href", "/?q=" + encodeURIComponent(q)).text("Tüm sonuçları gör →"));
        $results.removeClass("d-none");
    }


    $search.on("keydown", function (e) {
        const $items = $results.find("a");
        if (!$items.length || $results.hasClass("d-none")) return;
        if (e.key === "ArrowDown" || e.key === "ArrowUp") {
            e.preventDefault();
            focusIndex = (focusIndex + (e.key === "ArrowDown" ? 1 : -1) + $items.length) % $items.length;
            $items.removeClass("focused").eq(focusIndex).addClass("focused");
        } else if (e.key === "Enter" && focusIndex >= 0) {
            e.preventDefault();
            window.location.href = $items.eq(focusIndex).attr("href");
        } else if (e.key === "Escape") {
            $results.addClass("d-none");
        }
    });
    $(document).on("click", e => { if (!$(e.target).closest(".search-box").length) $results.addClass("d-none"); });


    window.Pz = {
        toast: toast,
        money: money,
        handleError: handleError,
        sendJson: sendJson,
        updateCartBadge: updateCartBadge,

        request: async function (method, url, body) {
            const headers = { "Accept": "application/json" };
            if (body !== undefined) headers["Content-Type"] = "application/json";
            if (csrfToken) headers[csrfHeader] = csrfToken;
            const res = await fetch(url, { method: method, headers: headers,
                                           body: body !== undefined ? JSON.stringify(body) : undefined });
            const data = await res.json().catch(() => ({}));
            if (res.status === 401) { window.location.href = "/login"; }
            if (!res.ok) throw new Error(data.message || "Bir hata oluştu");
            return data;
        }
    };
})(jQuery);
