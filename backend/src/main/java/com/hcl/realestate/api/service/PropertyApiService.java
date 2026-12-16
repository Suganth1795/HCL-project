package com.hcl.realestate.api.service;

import com.hcl.realestate.api.config.PlatformProperties;
import com.hcl.realestate.api.dto.EnquiryRequest;
import com.hcl.realestate.api.dto.EnquiryResponse;
import com.hcl.realestate.api.dto.PropertyPatchRequest;
import com.hcl.realestate.api.dto.PropertyRequest;
import com.hcl.realestate.api.dto.PropertyResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class PropertyApiService {

    private final PlatformProperties platformProperties;
    private final Map<Long, PropertyResponse> store = new ConcurrentHashMap<>();
    private final Map<Long, List<EnquiryResponse>> enquiries = new ConcurrentHashMap<>();
    private final AtomicLong propertyIdSeq = new AtomicLong(100L);
    private final AtomicLong enquiryIdSeq = new AtomicLong(500L);

    public PropertyApiService(PlatformProperties platformProperties) {
        this.platformProperties = platformProperties;
        seedDefaults();
    }

    private void seedDefaults() {
        create(new PropertyRequest(1L, "Marina Bay 3BHK", "Luxury sea view apartment",
                "APARTMENT", "Chennai", "Besant Nagar", 3, 45000.0, 90000.0));
        create(new PropertyRequest(2L, "Prestige Tech Park Studio", "Near IT corridor",
                "STUDIO", "Bangalore", "Whitefield", 1, 18000.0, 36000.0));
    }

    public List<PropertyResponse> findAll(String city, Double maxRent) {
        return store.values().stream()
                .filter(p -> city == null || city.isBlank() || p.city().equalsIgnoreCase(city.trim()))
                .filter(p -> maxRent == null || p.monthlyRent() <= maxRent)
                .toList();
    }

    public PropertyResponse findById(Long id) {
        PropertyResponse found = store.get(id);
        if (found == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Property not found: " + id);
        }
        return found;
    }

    public PropertyResponse create(PropertyRequest req) {
        validateRentBounds(req.monthlyRent());
        Long id = propertyIdSeq.incrementAndGet();
        PropertyResponse created = new PropertyResponse(
                id, req.ownerId(), req.title(), req.description(),
                req.propertyType(), req.city(), req.locality(),
                req.bhk(), req.monthlyRent(), req.depositAmount(), "APPROVED"
        );
        store.put(id, created);
        return created;
    }

    public PropertyResponse update(Long id, PropertyRequest req) {
        PropertyResponse existing = findById(id);
        validateRentBounds(req.monthlyRent());
        PropertyResponse updated = new PropertyResponse(
                existing.id(), req.ownerId(), req.title(), req.description(),
                req.propertyType(), req.city(), req.locality(),
                req.bhk(), req.monthlyRent(), req.depositAmount(), existing.status()
        );
        store.put(id, updated);
        return updated;
    }

    public PropertyResponse patch(Long id, PropertyPatchRequest patch) {
        PropertyResponse existing = findById(id);
        double rent = (patch.monthlyRent() != null) ? patch.monthlyRent() : existing.monthlyRent();
        validateRentBounds(rent);

        PropertyResponse updated = new PropertyResponse(
                existing.id(),
                existing.ownerId(),
                patch.title() != null ? patch.title() : existing.title(),
                patch.description() != null ? patch.description() : existing.description(),
                existing.propertyType(),
                existing.city(),
                existing.locality(),
                existing.bhk(),
                rent,
                patch.depositAmount() != null ? patch.depositAmount() : existing.depositAmount(),
                patch.status() != null ? patch.status() : existing.status()
        );
        store.put(id, updated);
        return updated;
    }

    public void delete(Long id) {
        if (store.remove(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Property not found: " + id);
        }
    }

    public List<EnquiryResponse> getEnquiries(Long propertyId) {
        findById(propertyId);
        return List.copyOf(enquiries.getOrDefault(propertyId, List.of()));
    }

    public EnquiryResponse addEnquiry(Long propertyId, EnquiryRequest req) {
        findById(propertyId);
        EnquiryResponse created = new EnquiryResponse(
                enquiryIdSeq.incrementAndGet(),
                propertyId,
                req.seekerId(),
                req.message(),
                LocalDateTime.now()
        );
        enquiries.computeIfAbsent(propertyId, k -> new ArrayList<>()).add(created);
        return created;
    }

    private void validateRentBounds(double rent) {
        if (rent < platformProperties.getMinMonthlyRent() || rent > platformProperties.getMaxMonthlyRent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Rent must be between " + platformProperties.getMinMonthlyRent() + " and " + platformProperties.getMaxMonthlyRent());
        }
    }
}
