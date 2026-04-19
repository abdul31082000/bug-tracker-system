package com.bugtracker.service;

import com.bugtracker.exception.BugTrackerException;
import com.bugtracker.exception.ResourceNotFoundException;
import com.bugtracker.model.Bug;
import com.bugtracker.model.Bug.BugStatus;
import com.bugtracker.model.Reporter;
import com.bugtracker.repository.BugRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class BugService {

    @Autowired
    private BugRepository bugRepository;

    @Autowired
    private ReporterService reporterService;

    // ── CRUD ─────────────────────────────────────────────────────────────────

    @Transactional
    public Bug reportBug(Long reporterId, Bug bug) {
        Reporter reporter = reporterService.getReporterById(reporterId);
        bug.setReportedBy(reporter);
        bug.setStatus(BugStatus.OPEN);
        bug.setReportedOn(LocalDateTime.now());
        return bugRepository.save(bug);
    }

    public Bug getBugById(Long id) {
        return bugRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bug not found with ID: " + id));
    }

    public List<Bug> getAllBugs() {
        return bugRepository.findAll();
    }

    public List<Bug> getBugsByStatus(BugStatus status) {
        return bugRepository.findByStatus(status);
    }

    public List<Bug> getBugsBySeverity(Bug.Severity severity) {
        return bugRepository.findBySeverity(severity);
    }

    public List<Bug> getBugsByModule(String module) {
        return bugRepository.findByModule(module);
    }

    public List<Bug> getActiveBugs() {
        return bugRepository.findActiveBugs();
    }

    public List<Bug> getCriticalUnresolvedBugs() {
        return bugRepository.findUnresolvedCriticalBugs();
    }

    public List<Bug> searchBugs(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new BugTrackerException("Search keyword cannot be empty.");
        }
        return bugRepository.searchByKeyword(keyword.trim());
    }

    // ── Defect Lifecycle Transitions ─────────────────────────────────────────

    @Transactional
    public Bug assignBug(Long bugId, String developerName) {
        Bug bug = getBugById(bugId);

        if (bug.getStatus() == BugStatus.CLOSED || bug.getStatus() == BugStatus.REJECTED) {
            throw new BugTrackerException("Cannot assign a " + bug.getStatus() + " bug.");
        }
        if (developerName == null || developerName.trim().isEmpty()) {
            throw new BugTrackerException("Developer name cannot be empty.");
        }

        bug.setAssignedTo(developerName.trim());
        bug.setStatus(BugStatus.IN_PROGRESS);
        bug.setUpdatedOn(LocalDateTime.now());
        return bugRepository.save(bug);
    }

    @Transactional
    public Bug resolveBug(Long bugId, String resolutionComment) {
        Bug bug = getBugById(bugId);

        if (bug.getStatus() != BugStatus.IN_PROGRESS && bug.getStatus() != BugStatus.REOPENED) {
            throw new BugTrackerException(
                "Only IN_PROGRESS or REOPENED bugs can be resolved. Current status: " + bug.getStatus());
        }
        if (resolutionComment == null || resolutionComment.trim().isEmpty()) {
            throw new BugTrackerException("Resolution comment is required when resolving a bug.");
        }

        bug.setStatus(BugStatus.RESOLVED);
        bug.setResolutionComment(resolutionComment.trim());
        bug.setResolvedOn(LocalDateTime.now());
        bug.setUpdatedOn(LocalDateTime.now());
        return bugRepository.save(bug);
    }

    @Transactional
    public Bug closeBug(Long bugId) {
        Bug bug = getBugById(bugId);

        if (bug.getStatus() != BugStatus.RESOLVED) {
            throw new BugTrackerException(
                "Only RESOLVED bugs can be closed. Current status: " + bug.getStatus());
        }

        bug.setStatus(BugStatus.CLOSED);
        bug.setUpdatedOn(LocalDateTime.now());
        return bugRepository.save(bug);
    }

    @Transactional
    public Bug rejectBug(Long bugId, String reason) {
        Bug bug = getBugById(bugId);

        if (bug.getStatus() == BugStatus.CLOSED || bug.getStatus() == BugStatus.REJECTED) {
            throw new BugTrackerException("Bug is already " + bug.getStatus() + ".");
        }
        if (reason == null || reason.trim().isEmpty()) {
            throw new BugTrackerException("Rejection reason is required.");
        }

        bug.setStatus(BugStatus.REJECTED);
        bug.setResolutionComment(reason.trim());
        bug.setUpdatedOn(LocalDateTime.now());
        return bugRepository.save(bug);
    }

    @Transactional
    public Bug reopenBug(Long bugId, String reason) {
        Bug bug = getBugById(bugId);

        if (bug.getStatus() != BugStatus.RESOLVED && bug.getStatus() != BugStatus.CLOSED) {
            throw new BugTrackerException(
                "Only RESOLVED or CLOSED bugs can be reopened. Current status: " + bug.getStatus());
        }
        if (reason == null || reason.trim().isEmpty()) {
            throw new BugTrackerException("Reason for reopening is required.");
        }

        bug.setStatus(BugStatus.REOPENED);
        bug.setResolutionComment("Reopened: " + reason.trim());
        bug.setResolvedOn(null);
        bug.setUpdatedOn(LocalDateTime.now());
        return bugRepository.save(bug);
    }

    @Transactional
    public Bug updateBugDetails(Long bugId, Bug updated) {
        Bug existing = getBugById(bugId);

        if (existing.getStatus() == BugStatus.CLOSED || existing.getStatus() == BugStatus.REJECTED) {
            throw new BugTrackerException("Cannot edit a " + existing.getStatus() + " bug.");
        }

        existing.setTitle(updated.getTitle());
        existing.setDescription(updated.getDescription());
        existing.setStepsToReproduce(updated.getStepsToReproduce());
        existing.setSeverity(updated.getSeverity());
        existing.setPriority(updated.getPriority());
        existing.setBugType(updated.getBugType());
        existing.setModule(updated.getModule());
        existing.setEnvironment(updated.getEnvironment());
        existing.setBuildVersion(updated.getBuildVersion());
        existing.setUpdatedOn(LocalDateTime.now());
        return bugRepository.save(existing);
    }

    public Map<String, Long> getBugStatusSummary() {
        List<Object[]> rows = bugRepository.countBugsByStatus();
        Map<String, Long> summary = new java.util.LinkedHashMap<>();
        for (Object[] row : rows) {
            summary.put(row[0].toString(), (Long) row[1]);
        }
        return summary;
    }
}
