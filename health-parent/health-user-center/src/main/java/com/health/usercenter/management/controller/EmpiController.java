package com.health.usercenter.management.controller;

import com.health.usercenter.management.dto.*;
import com.health.usercenter.management.service.EmpiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/empi")
@RequiredArgsConstructor
public class EmpiController {

    private final EmpiService empiService;

    @PostMapping
    public ResponseEntity<EmpiMasterDTO> createEmpi(@RequestBody CreateEmpiRequest request) {
        return ResponseEntity.ok(empiService.createEmpi(request));
    }

    @GetMapping("/{empiId}")
    public ResponseEntity<EmpiMasterDTO> getByEmpiId(@PathVariable String empiId) {
        return empiService.findByEmpiId(empiId)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/by-idcard")
    public ResponseEntity<EmpiMasterDTO> getByIdCard(@RequestParam String idCard) {
        return empiService.findByIdCard(idCard)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/by-phone")
    public ResponseEntity<EmpiMasterDTO> getByPhone(@RequestParam String phone) {
        return empiService.findByPhone(phone)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/match")
    public ResponseEntity<EmpiMasterDTO> matchOrCreate(@RequestBody MatchEmpiRequest request) {
        return ResponseEntity.ok(empiService.matchOrCreate(request));
    }

    @PostMapping("/find-matches")
    public ResponseEntity<List<EmpiMasterDTO>> findPotentialMatches(@RequestBody MatchEmpiRequest request) {
        return ResponseEntity.ok(empiService.findPotentialMatches(request));
    }

    @PostMapping("/merge")
    public ResponseEntity<Void> mergeEmpiRecords(@RequestBody MergeEmpiRequest request) {
        empiService.mergeEmpiRecords(request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/rollback/{mergeLogId}")
    public ResponseEntity<Void> rollbackMerge(@PathVariable Long mergeLogId) {
        empiService.rollbackMerge(mergeLogId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<EmpiMasterDTO>> searchEmpi(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(empiService.searchEmpi(keyword, page, size));
    }

    @GetMapping("/detail/{empiId}")
    public ResponseEntity<EmpiMasterDTO> getEmpiDetail(@PathVariable Long empiId) {
        return ResponseEntity.ok(empiService.getEmpiDetail(empiId));
    }
}

