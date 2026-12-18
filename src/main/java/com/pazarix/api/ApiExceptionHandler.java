package com.pazarix.api;

import com.pazarix.service.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

/** AJAX uç noktalarındaki hataları her zaman {success:false, message} JSON'u olarak döndürür. */
@RestControllerAdvice(basePackages = "com.pazarix.api")
public class ApiExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, Object>> business(BusinessException e) {
        return ResponseEntity.badRequest().body(error(e.getMessage()));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> status(ResponseStatusException e) {
        String msg;
        int code = e.getStatusCode().value();
        if (code == 403) {
            msg = "Bu işlem için yetkiniz yok";
        } else if (code == 404) {
            msg = "Kayıt bulunamadı";
        } else {
            msg = "İşlem yapılamadı";
        }
        return ResponseEntity.status(e.getStatusCode()).body(error(msg));
    }

    /** Bozuk / okunamayan JSON gövdesi: yığın izi (stack trace) yerine sade mesaj */
    @ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> unreadable(Exception e) {
        return ResponseEntity.badRequest().body(error("İstek verisi okunamadı"));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> bad(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error("Geçersiz istek"));
    }

    /** {success:false, message:"..."} cevabını hazırlar */
    private Map<String, Object> error(String message) {
        Map<String, Object> m = new HashMap<>();
        m.put("success", false);
        m.put("message", message);
        return m;
    }
}
