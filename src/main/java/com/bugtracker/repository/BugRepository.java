package com.bugtracker.repository;

import com.bugtracker.model.Bug;
import com.bugtracker.model.Bug.BugStatus;
import com.bugtracker.model.Bug.Severity;
import com.bugtracker.model.Bug.Priority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BugRepository extends JpaRepository<Bug, Long> {

    List<Bug> findByStatus(BugStatus status);

    List<Bug> findBySeverity(Severity severity);

    List<Bug> findByPriority(Priority priority);

    List<Bug> findByModule(String module);

    List<Bug> findByAssignedTo(String assignedTo);

    List<Bug> findByReportedById(Long reporterId);

    // Find all open + in-progress bugs (active bugs)
    @Query("SELECT b FROM Bug b WHERE b.status IN ('OPEN', 'IN_PROGRESS', 'REOPENED')")
    List<Bug> findActiveBugs();

    // Find critical bugs that are still open
    @Query("SELECT b FROM Bug b WHERE b.severity = 'CRITICAL' AND b.status NOT IN ('CLOSED', 'REJECTED')")
    List<Bug> findUnresolvedCriticalBugs();

    // Count bugs by status for dashboard
    @Query("SELECT b.status, COUNT(b) FROM Bug b GROUP BY b.status")
    List<Object[]> countBugsByStatus();

    // Search bugs by keyword in title or description
    @Query("SELECT b FROM Bug b WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(b.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Bug> searchByKeyword(@Param("keyword") String keyword);
}
