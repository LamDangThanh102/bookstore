package com.bookstore.service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bookstore.entity.Setting;
import com.bookstore.repository.SettingRepository;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SettingService {

    private final SettingRepository settingRepository;

    // ── In-memory cache ───────────────────────────────────────
    private final Map<String, String> cache = new ConcurrentHashMap<>();

    // ── Default values (dùng khi chưa có trong DB) ───────────
    private static final Map<String, String> DEFAULTS = Map.ofEntries(
        // General
        Map.entry("store_name",            "Fahasa Tech"),
        Map.entry("store_email",           ""),
        Map.entry("store_phone",           ""),
        Map.entry("store_address",         ""),
        Map.entry("store_logo",            ""),
        Map.entry("store_description",     ""),
        Map.entry("social_facebook",       ""),
        Map.entry("social_zalo",           ""),
        Map.entry("social_instagram",      ""),
        // Shipping
        Map.entry("shipping_fee_default",  "30000"),
        Map.entry("shipping_free_from",    "300000"),
        Map.entry("shipping_provider",     "GHTK"),
        Map.entry("shipping_days_min",     "2"),
        Map.entry("shipping_days_max",     "5"),
        Map.entry("shipping_note",         ""),
        // Payment
        Map.entry("payment_cod_enabled",   "1"),
        Map.entry("payment_bank_enabled",  "1"),
        Map.entry("payment_bank_number",   ""),
        Map.entry("payment_bank_name",     ""),
        Map.entry("payment_bank_owner",    ""),
        Map.entry("payment_bank_qr",       ""),
        Map.entry("payment_bank_note",     ""),
        // Email
        Map.entry("mail_from_address",     ""),
        Map.entry("mail_from_name",        "Fahasa Tech"),
        Map.entry("notify_order_confirmed","1"),
        Map.entry("notify_order_delivered","1"),
        // SEO
        Map.entry("seo_meta_title",        "Fahasa Tech - Nhà sách công nghệ"),
        Map.entry("seo_meta_description",  "Mua sách online giá tốt tại Fahasa Tech"),
        Map.entry("seo_google_analytics",  "")
    );

    // ── Load cache khi khởi động ──────────────────────────────
    @PostConstruct
    public void init() {
        reload();
    }

    public void reload() {
        cache.clear();
        cache.putAll(DEFAULTS);
        settingRepository.findAll()
                .forEach(s -> cache.put(s.getKeyName(), s.getValue() != null ? s.getValue() : ""));
    }

    // ── GET ───────────────────────────────────────────────────

    /** Lấy giá trị, trả "" nếu không có */
    public String get(String key) {
        return cache.getOrDefault(key, DEFAULTS.getOrDefault(key, ""));
    }

    /** Lấy giá trị, trả defaultValue nếu không có */
    public String get(String key, String defaultValue) {
        String val = cache.get(key);
        return (val != null && !val.isBlank()) ? val : defaultValue;
    }

    /** Lấy boolean (1 = true) */
    public boolean getBool(String key) {
        return "1".equals(get(key));
    }

    /** Lấy Long */
    public long getLong(String key, long defaultValue) {
        try { return Long.parseLong(get(key)); }
        catch (NumberFormatException e) { return defaultValue; }
    }

    /** Lấy tất cả settings theo group — dùng cho form */
    public Map<String, String> getGroup(String groupName) {
        Map<String, String> result = new HashMap<>();
        // Lấy defaults của group
        DEFAULTS.forEach((k, v) -> {
            if (k.startsWith(groupPrefix(groupName))) result.put(k, v);
        });
        // Override bằng cache
        cache.forEach((k, v) -> {
            if (k.startsWith(groupPrefix(groupName))) result.put(k, v);
        });
        return result;
    }

    /** Lấy tất cả settings — dùng cho form đầy đủ */
    public Map<String, String> getAll() {
        Map<String, String> all = new HashMap<>(DEFAULTS);
        all.putAll(cache);
        return all;
    }

    // ── SET / SAVE ────────────────────────────────────────────

    @Transactional
    public void set(String key, String value) {
        Setting setting = settingRepository.findByKeyName(key)
                .orElseGet(() -> Setting.builder()
                        .keyName(key)
                        .groupName(detectGroup(key))
                        .build());
        setting.setValue(value);
        settingRepository.save(setting);
        cache.put(key, value != null ? value : "");
    }

    /** Lưu nhiều setting cùng lúc — dùng khi submit form */
    @Transactional
    public void saveAll(Map<String, String> data) {
        data.forEach((key, value) -> {
            if (DEFAULTS.containsKey(key) || settingRepository.existsByKeyName(key)) {
                set(key, value != null ? value.trim() : "");
            }
        });
    }

    // ── HELPERS ───────────────────────────────────────────────

    private String groupPrefix(String groupName) {
        return switch (groupName) {
            case "general"  -> "store_";
            case "shipping" -> "shipping_";
            case "payment"  -> "payment_";
            case "email"    -> "mail_|notify_";
            case "seo"      -> "seo_";
            default         -> groupName + "_";
        };
    }

    private String detectGroup(String key) {
        if (key.startsWith("store_") || key.startsWith("social_")) return "general";
        if (key.startsWith("shipping_"))                             return "shipping";
        if (key.startsWith("payment_"))                              return "payment";
        if (key.startsWith("mail_") || key.startsWith("notify_"))   return "email";
        if (key.startsWith("seo_"))                                  return "seo";
        return "general";
    }
}