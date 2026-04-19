package com.bugtracker.service;

import com.bugtracker.exception.BugTrackerException;
import com.bugtracker.exception.ResourceNotFoundException;
import com.bugtracker.model.Reporter;
import com.bugtracker.repository.ReporterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReporterService {

    @Autowired
    private ReporterRepository reporterRepository;

    public Reporter createReporter(Reporter reporter) {
        if (reporterRepository.existsByEmail(reporter.getEmail())) {
            throw new BugTrackerException("Reporter with email '" + reporter.getEmail() + "' already exists.");
        }
        return reporterRepository.save(reporter);
    }

    public Reporter getReporterById(Long id) {
        return reporterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reporter not found with ID: " + id));
    }

    public List<Reporter> getAllReporters() {
        return reporterRepository.findAll();
    }

    public Reporter updateReporter(Long id, Reporter updated) {
        Reporter existing = getReporterById(id);
        if (!existing.getEmail().equals(updated.getEmail())
                && reporterRepository.existsByEmail(updated.getEmail())) {
            throw new BugTrackerException("Email '" + updated.getEmail() + "' is already in use.");
        }
        existing.setName(updated.getName());
        existing.setEmail(updated.getEmail());
        existing.setTeam(updated.getTeam());
        existing.setRole(updated.getRole());
        return reporterRepository.save(existing);
    }
}
