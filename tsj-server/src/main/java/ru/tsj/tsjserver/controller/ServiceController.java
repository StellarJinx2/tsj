package ru.tsj.tsjserver.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.tsj.tsjserver.entity.Service;
import ru.tsj.tsjserver.repository.ServiceRepository;

import java.util.List;

@RestController
@RequestMapping("/api/services")
@RequiredArgsConstructor
public class ServiceController {

    private final ServiceRepository serviceRepository;

    @GetMapping
    public List<Service> getAll() {
        return serviceRepository.findAll();
    }

    @PostMapping
    public Service create(@RequestBody Service service) {
        return serviceRepository.save(service);
    }

    @PutMapping("/{id}")
    public Service update(@PathVariable Long id, @RequestBody Service updated) {
        Service existing = serviceRepository.findById(id).orElseThrow();

        existing.setName(updated.getName());
        existing.setUnit(updated.getUnit());
        existing.setTariffRate(updated.getTariffRate());
        existing.setMandatory(updated.isMandatory());
        existing.setDescription(updated.getDescription());

        return serviceRepository.save(existing);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        serviceRepository.deleteById(id);
    }
}
