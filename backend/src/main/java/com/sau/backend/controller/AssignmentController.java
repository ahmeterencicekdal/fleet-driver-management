package com.sau.backend.controller;

import com.sau.backend.model.Assignment;
import com.sau.backend.repository.AssignmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
@CrossOrigin(origins = "*")
public class AssignmentController {

    @Autowired
    AssignmentRepository repo;

    @GetMapping
    @Cacheable(value = "assignments")
    public List<Assignment> getAll() {
        System.out.println("--- ASSIGNMENTS (JOIN): POSTGRESQL'DEN ÇEKİLİYOR VE REDIS'E YAZILIYOR ---");
        return repo.findAll();
    }

    @PostMapping
    @CacheEvict(value = "assignments", allEntries = true)
    public Assignment create(@RequestBody Assignment a) {
        Assignment saved = repo.save(a);
        return repo.findById(saved.getId()).orElse(saved);
    }

    @PutMapping("/{id}")
    @CacheEvict(value = "assignments", allEntries = true)
    public Assignment update(@PathVariable Integer id, @RequestBody Assignment a) {
        a.setId(id);
        return repo.save(a);
    }

    @DeleteMapping("/{id}")
    @CacheEvict(value = "assignments", allEntries = true)
    public void delete(@PathVariable Integer id) {
        repo.deleteById(id);
    }
}