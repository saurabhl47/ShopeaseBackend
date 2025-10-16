package com.shopease.controller;

import com.shopease.model.AboutInfo;
import com.shopease.repository.AboutInfoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/about")
@CrossOrigin
public class AboutController {

    private final AboutInfoRepository repo;

    public AboutController(AboutInfoRepository repo) {
        this.repo = repo;
    }

    // Get current About info; if none saved yet, return a sensible default
    @GetMapping
    public ResponseEntity<?> get() {
        return repo.findAll().stream().findFirst()
            .<ResponseEntity<AboutInfo>>map(ResponseEntity::ok)
            .orElse(ResponseEntity.ok(defaultInfo()));
    }

    // Create or update About info (id optional; if missing, upsert the first record)
    @PutMapping
    public ResponseEntity<?> upsert(@RequestBody AboutInfo incoming) {
        AboutInfo target = repo.findAll().stream().findFirst().orElse(new AboutInfo());
        if (incoming.getCompany() != null) target.setCompany(incoming.getCompany());
        if (incoming.getHeadOffice() != null) target.setHeadOffice(incoming.getHeadOffice());
        if (incoming.getManagingDirector() != null) target.setManagingDirector(incoming.getManagingDirector());
        if (incoming.getMission() != null) target.setMission(incoming.getMission());
        return ResponseEntity.ok(repo.save(target));
    }

    private AboutInfo defaultInfo() {
        AboutInfo a = new AboutInfo();
        a.setCompany("ShopEase Electronics");
        a.setHeadOffice("Mumbai, India");
        a.setManagingDirector("To be provided");
        a.setMission("Hassle-free online shopping");
        return a;
    }
}