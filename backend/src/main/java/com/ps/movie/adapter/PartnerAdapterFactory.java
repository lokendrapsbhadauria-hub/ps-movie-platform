package com.ps.movie.adapter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class PartnerAdapterFactory {

    private final Map<String, PartnerAdapter> adapterMap = new ConcurrentHashMap<>();

    @Autowired
    public PartnerAdapterFactory(List<PartnerAdapter> adapters) {
        for (PartnerAdapter adapter : adapters) {
            adapterMap.put(adapter.getPartnerType().toUpperCase(), adapter);
            log.info("Registered partner adapter: {}", adapter.getPartnerType());
        }
    }

    public PartnerAdapter getAdapter(String partnerType) {
        return Optional.ofNullable(adapterMap.get(partnerType.toUpperCase()))
                .orElseThrow(() -> new IllegalArgumentException(
                        "No adapter found for partner type: " + partnerType));
    }

    public PartnerAdapter getManagedAdapter() {
        return adapterMap.get("MANAGED");
    }

    public boolean hasAdapter(String partnerType) {
        return adapterMap.containsKey(partnerType.toUpperCase());
    }

    public Map<String, String> getRegisteredAdapters() {
        Map<String, String> result = new ConcurrentHashMap<>();
        adapterMap.forEach((type, adapter) -> result.put(type, adapter.getClass().getSimpleName()));
        return result;
    }
}
