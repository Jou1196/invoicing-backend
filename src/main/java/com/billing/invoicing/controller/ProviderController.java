package com.billing.invoicing.controller;

import com.billing.invoicing.entity.Provider;
import com.billing.invoicing.repository.IProviderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/proveedores")
@CrossOrigin(origins = "http://localhost:4200")
public class ProviderController {

    @Autowired
    private IProviderRepository providerRepository;

    @GetMapping
    public List<Provider> getAll() { return providerRepository.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<Provider> getById(@PathVariable Long id) {
        return providerRepository.findById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public Provider create(@RequestBody Provider provider) { return providerRepository.save(provider); }

    @PutMapping("/{id}")
    public ResponseEntity<Provider> update(@PathVariable Long id, @RequestBody Provider details) {
        return providerRepository.findById(id).map(provider -> {
            provider.setName(details.getName());
            provider.setTaxId(details.getTaxId());
            provider.setEmail(details.getEmail());
            provider.setAddress(details.getAddress());
            return ResponseEntity.ok(providerRepository.save(provider));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (providerRepository.existsById(id)) {
            providerRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

}
