package com.bz.apiratemanager.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.bz.apiratemanager.visualizer.VisualizerService;
import com.bz.apiratemanager.visualizer.VisualizerStepRequest;

@RestController
@RequestMapping("/api/visualizer")
public class VisualizerController {
    private final VisualizerService visualizerService;

    public VisualizerController(VisualizerService visualizerService) {
        this.visualizerService = visualizerService;
    }

    @PostMapping("/step")
    public ResponseEntity<Map<String, Object>> step(@RequestBody VisualizerStepRequest request) {
        return ResponseEntity.ok(visualizerService.step(request));
    }

    @PostMapping("/advance")
    public ResponseEntity<Map<String, Object>> advance(@RequestBody VisualizerStepRequest request) {
        return ResponseEntity.ok(visualizerService.advance(request));
    }

    @DeleteMapping("/{sessionId}")
    public ResponseEntity<Void> reset(@PathVariable String sessionId) {
        visualizerService.reset(sessionId);
        return ResponseEntity.noContent().build();
    }
}