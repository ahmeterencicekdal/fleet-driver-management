package com.sau.backend.controller;

import com.sau.backend.model.Vehicle;
import com.sau.backend.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@CrossOrigin(origins = "*")
public class VehicleController {

    @Autowired
    VehicleRepository repo;

    @GetMapping
    @Cacheable(value = "vehicles")
    public List<Vehicle> getAll() {
        System.out.println("--- VEHICLES: POSTGRESQL'DEN ÇEKİLİYOR VE REDIS'E YAZILIYOR ---");
        return repo.findAll();
    }

    @PostMapping
    @CacheEvict(value = {"vehicles", "assignments"}, allEntries = true)
    public Vehicle create(@RequestBody Vehicle v) {
        return repo.save(v);
    }

    @PutMapping("/{id}")
    @CacheEvict(value = {"vehicles", "assignments"}, allEntries = true)
    public Vehicle update(@PathVariable Integer id, @RequestBody Vehicle v) {
        v.setId(id);
        return repo.save(v);
    }

    @DeleteMapping("/{id}")
    @CacheEvict(value = {"vehicles", "assignments"}, allEntries = true)
    public void delete(@PathVariable Integer id) {
        repo.deleteById(id);
    }
}