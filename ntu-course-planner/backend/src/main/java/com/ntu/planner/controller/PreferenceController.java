package com.ntu.planner.controller;

import com.ntu.planner.dto.PreferenceDto;
import com.ntu.planner.service.PreferenceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students/{studentId}/preferences")
public class PreferenceController {
    private final PreferenceService preferenceService;

    public PreferenceController(PreferenceService preferenceService) {
        this.preferenceService = preferenceService;
    }

    @GetMapping
    public PreferenceDto getPreferences(@PathVariable Long studentId) {
        return preferenceService.getPreferences(studentId);
    }

    @PutMapping
    public PreferenceDto updatePreferences(@PathVariable Long studentId, @RequestBody PreferenceDto request) {
        return preferenceService.updatePreferences(studentId, request);
    }
}
