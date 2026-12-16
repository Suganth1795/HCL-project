package com.hcl.realestate.api.controller;

import com.hcl.realestate.api.dto.EnquiryRequest;
import com.hcl.realestate.api.dto.EnquiryResponse;
import com.hcl.realestate.api.dto.PropertyPatchRequest;
import com.hcl.realestate.api.dto.PropertyRequest;
import com.hcl.realestate.api.dto.PropertyResponse;
import com.hcl.realestate.api.service.PropertyApiService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(
        value = "/api/v1/properties",
        produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
)
public class PropertyController {

    private final PropertyApiService propertyApiService;

    public PropertyController(PropertyApiService propertyApiService) {
        this.propertyApiService = propertyApiService;
    }

    @GetMapping
    public ResponseEntity<List<PropertyResponse>> getAll(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Double maxRent) {
        return ResponseEntity.ok(propertyApiService.findAll(city, maxRent));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PropertyResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(propertyApiService.findById(id));
    }

    @PostMapping(consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<PropertyResponse> create(@Valid @RequestBody PropertyRequest request) {
        PropertyResponse created = propertyApiService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PropertyResponse> update(@PathVariable Long id,
                                                   @Valid @RequestBody PropertyRequest request) {
        return ResponseEntity.ok(propertyApiService.update(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<PropertyResponse> patch(@PathVariable Long id,
                                                  @RequestBody PropertyPatchRequest request) {
        return ResponseEntity.ok(propertyApiService.patch(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        propertyApiService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/enquiries")
    public ResponseEntity<List<EnquiryResponse>> getEnquiries(@PathVariable Long id) {
        return ResponseEntity.ok(propertyApiService.getEnquiries(id));
    }

    @PostMapping("/{id}/enquiries")
    public ResponseEntity<EnquiryResponse> addEnquiry(@PathVariable Long id,
                                                      @Valid @RequestBody EnquiryRequest request) {
        EnquiryResponse created = propertyApiService.addEnquiry(id, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{enquiryId}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }
}
