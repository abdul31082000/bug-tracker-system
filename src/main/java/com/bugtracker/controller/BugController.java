package com.bugtracker.controller;

import com.bugtracker.model.Bug;
import com.bugtracker.model.Bug.BugStatus;
import com.bugtracker.model.Bug.Severity;
import com.bugtracker.service.BugService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bugs")
public class BugController {

    @Autowired
    private BugService bugService;

    // POST /api/bugs/report/{reporterId}
    @PostMapping("/report/{reporterId}")
    public ResponseEntity<Bug> reportBug(@PathVariable Long reporterId,
                                          @Valid @RequestBody Bug bug) {
        return new ResponseEntity<>(bugService.reportBug(reporterId, bug), HttpStatus.CREATED);
    }

    // GET /api/bugs
    @GetMapping
    public ResponseEntity<List<Bug>> getAllBugs() {
        return ResponseEntity.ok(bugService.getAllBugs());
    }

    // GET /api/bugs/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Bug> getBug(@PathVariable Long id) {
        return ResponseEntity.ok(bugService.getBugById(id));
    }

    // GET /api/bugs/status/{status}
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Bug>> getByStatus(@PathVariable BugStatus status) {
        return ResponseEntity.ok(bugService.getBugsByStatus(status));
    }

    // GET /api/bugs/severity/{severity}
    @GetMapping("/severity/{severity}")
    public ResponseEntity<List<Bug>> getBySeverity(@PathVariable Severity severity) {
        return ResponseEntity.ok(bugService.getBugsBySeverity(severity));
    }

    // GET /api/bugs/module/{module}
    @GetMapping("/module/{module}")
    public ResponseEntity<List<Bug>> getByModule(@PathVariable String module) {
        return ResponseEntity.ok(bugService.getBugsByModule(module));
    }

    // GET /api/bugs/active
    @GetMapping("/active")
    public ResponseEntity<List<Bug>> getActiveBugs() {
        return ResponseEntity.ok(bugService.getActiveBugs());
    }

    // GET /api/bugs/critical
    @GetMapping("/critical")
    public ResponseEntity<List<Bug>> getCriticalBugs() {
        return ResponseEntity.ok(bugService.getCriticalUnresolvedBugs());
    }

    // GET /api/bugs/search?keyword=login
    @GetMapping("/search")
    public ResponseEntity<List<Bug>> search(@RequestParam String keyword) {
        return ResponseEntity.ok(bugService.searchBugs(keyword));
    }

    // GET /api/bugs/summary
    @GetMapping("/summary")
    public ResponseEntity<Map<String, Long>> getSummary() {
        return ResponseEntity.ok(bugService.getBugStatusSummary());
    }

    // PUT /api/bugs/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Bug> updateBug(@PathVariable Long id,
                                          @Valid @RequestBody Bug bug) {
        return ResponseEntity.ok(bugService.updateBugDetails(id, bug));
    }

    // PATCH /api/bugs/{id}/assign
    @PatchMapping("/{id}/assign")
    public ResponseEntity<Bug> assignBug(@PathVariable Long id,
                                          @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(bugService.assignBug(id, body.get("developerName")));
    }

    // PATCH /api/bugs/{id}/resolve
    @PatchMapping("/{id}/resolve")
    public ResponseEntity<Bug> resolveBug(@PathVariable Long id,
                                           @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(bugService.resolveBug(id, body.get("resolutionComment")));
    }

    // PATCH /api/bugs/{id}/close
    @PatchMapping("/{id}/close")
    public ResponseEntity<Bug> closeBug(@PathVariable Long id) {
        return ResponseEntity.ok(bugService.closeBug(id));
    }

    // PATCH /api/bugs/{id}/reject
    @PatchMapping("/{id}/reject")
    public ResponseEntity<Bug> rejectBug(@PathVariable Long id,
                                          @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(bugService.rejectBug(id, body.get("reason")));
    }

    // PATCH /api/bugs/{id}/reopen
    @PatchMapping("/{id}/reopen")
    public ResponseEntity<Bug> reopenBug(@PathVariable Long id,
                                          @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(bugService.reopenBug(id, body.get("reason")));
    }
}
