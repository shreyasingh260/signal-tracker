package com.zuvomo.signal_tracker.controller;

import com.zuvomo.signal_tracker.dto.SignalRequest;
import com.zuvomo.signal_tracker.dto.SignalResponse;
import com.zuvomo.signal_tracker.service.SignalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/signals")
@RequiredArgsConstructor
@Tag(name = "Trading Signals", description = "Manage and track trading signals")
public class SignalController {

    private final SignalService signalService;

    @PostMapping
    @Operation(summary = "Create a new trading signal")
    public ResponseEntity<SignalResponse> createSignal(
            @Valid @RequestBody SignalRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(signalService.createSignal(request));
    }

    @GetMapping
    @Operation(summary = "Get all trading signals with live status")
    public ResponseEntity<List<SignalResponse>> getAllSignals() {
        return ResponseEntity.ok(signalService.getAllSignals());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a signal by ID with live status")
    public ResponseEntity<SignalResponse> getSignalById(@PathVariable String id) {
        return ResponseEntity.ok(signalService.getSignalById(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a signal by ID")
    public ResponseEntity<Void> deleteSignal(@PathVariable String id) {
        signalService.deleteSignal(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/status")
    @Operation(summary = "Get live status and ROI for a signal")
    public ResponseEntity<SignalResponse> getSignalStatus(@PathVariable String id) {
        return ResponseEntity.ok(signalService.getSignalById(id));
    }
}