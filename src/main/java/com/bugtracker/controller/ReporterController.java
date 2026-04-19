package com.bugtracker.controller;

import com.bugtracker.model.Reporter;
import com.bugtracker.service.ReporterService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reporters")
public class ReporterController {

    @Autowired
    private ReporterService reporterService;

    @PostMapping
    public ResponseEntity<Reporter> create(@Valid @RequestBody Reporter reporter) {
        return new ResponseEntity<>(reporterService.createReporter(reporter), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Reporter>> getAll() {
        return ResponseEntity.ok(reporterService.getAllReporters());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Reporter> getById(@PathVariable Long id) {
        return ResponseEntity.ok(reporterService.getReporterById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Reporter> update(@PathVariable Long id,
                                            @Valid @RequestBody Reporter reporter) {
        return ResponseEntity.ok(reporterService.updateReporter(id, reporter));
    }
}
