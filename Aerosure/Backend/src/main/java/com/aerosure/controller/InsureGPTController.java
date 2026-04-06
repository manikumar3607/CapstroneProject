package com.aerosure.controller;

import com.aerosure.service.InsureGPTService;
import com.aerosure.service.PolicyIndexingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class InsureGPTController {

    @Autowired
    private InsureGPTService insureGPTService;

    @Autowired
    private PolicyIndexingService indexingService;

    @PostMapping("/chat")
    public ResponseEntity<Map<String, String>> chat(@RequestBody Map<String, String> request, java.security.Principal principal) {
        String query = request.get("query");
        if (query == null || query.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("response", "Please provide a valid query."));
        }
        
        String username = (principal != null) ? principal.getName() : "Anonymous";
        String response = insureGPTService.ask(query, username);
        
        return ResponseEntity.ok(Map.of("response", response));
    }

    @PostMapping("/index/{claimId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> indexPolicy(@PathVariable Long claimId, @RequestBody Map<String, String> request) {
        String filePath = request.get("filePath");
        if (filePath == null || filePath.isBlank()) {
            return ResponseEntity.badRequest().body("File path is required.");
        }
        try {
            indexingService.indexPolicy(filePath, claimId);
            return ResponseEntity.ok("Policy document successfully indexed in the AI memory.");
        } catch (IOException e) {
            return ResponseEntity.status(500).body("Indexing failed: " + e.getMessage());
        }
    }
}
