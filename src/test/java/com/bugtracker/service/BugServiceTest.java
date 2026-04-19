package com.bugtracker.service;

import com.bugtracker.exception.BugTrackerException;
import com.bugtracker.exception.ResourceNotFoundException;
import com.bugtracker.model.Bug;
import com.bugtracker.model.Bug.*;
import com.bugtracker.model.Reporter;
import com.bugtracker.repository.BugRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BugService Unit Tests")
class BugServiceTest {

    @Mock private BugRepository bugRepository;
    @Mock private ReporterService reporterService;

    @InjectMocks private BugService bugService;

    private Reporter tester;
    private Bug openBug;
    private Bug inProgressBug;
    private Bug resolvedBug;
    private Bug closedBug;

    @BeforeEach
    void setUp() {
        tester = Reporter.builder()
                .id(1L).name("Abdul Basith").email("basith@test.com")
                .team("QA").role(Reporter.Role.TESTER).build();

        openBug = Bug.builder()
                .id(1L).title("Login button not responding on mobile")
                .description("The login button does not respond to tap events on Android devices")
                .stepsToReproduce("1. Open app on Android\n2. Enter credentials\n3. Tap Login")
                .severity(Severity.HIGH).priority(Priority.HIGH)
                .status(BugStatus.OPEN).bugType(BugType.FUNCTIONAL)
                .module("Authentication").reportedBy(tester).build();

        inProgressBug = Bug.builder()
                .id(2L).title("Dashboard loads slowly")
                .description("Dashboard takes more than 10 seconds to load on first visit")
                .stepsToReproduce("1. Login\n2. Navigate to Dashboard\n3. Observe load time")
                .severity(Severity.MEDIUM).priority(Priority.MEDIUM)
                .status(BugStatus.IN_PROGRESS).bugType(BugType.PERFORMANCE)
                .module("Dashboard").assignedTo("Dev Team").reportedBy(tester).build();

        resolvedBug = Bug.builder()
                .id(3L).title("Password reset email not sent")
                .description("Password reset email is not delivered to user inbox")
                .stepsToReproduce("1. Click Forgot Password\n2. Enter email\n3. Check inbox")
                .severity(Severity.CRITICAL).priority(Priority.CRITICAL)
                .status(BugStatus.RESOLVED).bugType(BugType.FUNCTIONAL)
                .module("Auth").resolutionComment("Fixed SMTP configuration").reportedBy(tester).build();

        closedBug = Bug.builder()
                .id(4L).title("UI alignment issue on profile page")
                .description("Profile image is misaligned on screen sizes below 768px")
                .stepsToReproduce("1. Login\n2. Go to Profile\n3. View on mobile")
                .severity(Severity.LOW).priority(Priority.LOW)
                .status(BugStatus.CLOSED).bugType(BugType.UI)
                .module("Profile").reportedBy(tester).build();
    }

    // ── TC-001: Report a new bug successfully ────────────────────────────────
    @Test
    @DisplayName("TC-001: Should report a new bug successfully with OPEN status")
    void reportBug_Success() {
        when(reporterService.getReporterById(1L)).thenReturn(tester);
        when(bugRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Bug result = bugService.reportBug(1L, openBug);

        assertThat(result.getStatus()).isEqualTo(BugStatus.OPEN);
        assertThat(result.getReportedBy()).isEqualTo(tester);
        verify(bugRepository).save(openBug);
    }

    // ── TC-002: Reporter not found ───────────────────────────────────────────
    @Test
    @DisplayName("TC-002: Should throw exception when reporter ID does not exist")
    void reportBug_ReporterNotFound() {
        when(reporterService.getReporterById(99L))
                .thenThrow(new ResourceNotFoundException("Reporter not found with ID: 99"));

        assertThatThrownBy(() -> bugService.reportBug(99L, openBug))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Reporter not found");
    }

    // ── TC-003: Assign OPEN bug to developer ─────────────────────────────────
    @Test
    @DisplayName("TC-003: Should assign OPEN bug and set status to IN_PROGRESS")
    void assignBug_Success() {
        when(bugRepository.findById(1L)).thenReturn(Optional.of(openBug));
        when(bugRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Bug result = bugService.assignBug(1L, "Ravi Kumar");

        assertThat(result.getStatus()).isEqualTo(BugStatus.IN_PROGRESS);
        assertThat(result.getAssignedTo()).isEqualTo("Ravi Kumar");
    }

    // ── TC-004: Cannot assign CLOSED bug ─────────────────────────────────────
    @Test
    @DisplayName("TC-004: Should throw exception when assigning a CLOSED bug")
    void assignBug_ClosedBug_ThrowsException() {
        when(bugRepository.findById(4L)).thenReturn(Optional.of(closedBug));

        assertThatThrownBy(() -> bugService.assignBug(4L, "Dev"))
                .isInstanceOf(BugTrackerException.class)
                .hasMessageContaining("Cannot assign a CLOSED bug");
    }

    // ── TC-005: Assign with empty developer name ──────────────────────────────
    @Test
    @DisplayName("TC-005: Should throw exception when developer name is empty")
    void assignBug_EmptyDeveloperName_ThrowsException() {
        when(bugRepository.findById(1L)).thenReturn(Optional.of(openBug));

        assertThatThrownBy(() -> bugService.assignBug(1L, "  "))
                .isInstanceOf(BugTrackerException.class)
                .hasMessageContaining("Developer name cannot be empty");
    }

    // ── TC-006: Resolve IN_PROGRESS bug ──────────────────────────────────────
    @Test
    @DisplayName("TC-006: Should resolve IN_PROGRESS bug with resolution comment")
    void resolveBug_Success() {
        when(bugRepository.findById(2L)).thenReturn(Optional.of(inProgressBug));
        when(bugRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Bug result = bugService.resolveBug(2L, "Fixed the performance query with index optimization");

        assertThat(result.getStatus()).isEqualTo(BugStatus.RESOLVED);
        assertThat(result.getResolutionComment()).contains("index optimization");
        assertThat(result.getResolvedOn()).isNotNull();
    }

    // ── TC-007: Resolve without comment fails ─────────────────────────────────
    @Test
    @DisplayName("TC-007: Should throw exception when resolving without a comment")
    void resolveBug_NoComment_ThrowsException() {
        when(bugRepository.findById(2L)).thenReturn(Optional.of(inProgressBug));

        assertThatThrownBy(() -> bugService.resolveBug(2L, ""))
                .isInstanceOf(BugTrackerException.class)
                .hasMessageContaining("Resolution comment is required");
    }

    // ── TC-008: Cannot resolve OPEN bug ───────────────────────────────────────
    @Test
    @DisplayName("TC-008: Should throw exception when resolving an OPEN bug directly")
    void resolveBug_OpenStatus_ThrowsException() {
        when(bugRepository.findById(1L)).thenReturn(Optional.of(openBug));

        assertThatThrownBy(() -> bugService.resolveBug(1L, "Fixed it"))
                .isInstanceOf(BugTrackerException.class)
                .hasMessageContaining("Only IN_PROGRESS or REOPENED bugs can be resolved");
    }

    // ── TC-009: Close RESOLVED bug ────────────────────────────────────────────
    @Test
    @DisplayName("TC-009: Should close a RESOLVED bug successfully")
    void closeBug_Success() {
        when(bugRepository.findById(3L)).thenReturn(Optional.of(resolvedBug));
        when(bugRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Bug result = bugService.closeBug(3L);

        assertThat(result.getStatus()).isEqualTo(BugStatus.CLOSED);
    }

    // ── TC-010: Cannot close non-RESOLVED bug ─────────────────────────────────
    @Test
    @DisplayName("TC-010: Should throw exception when closing a non-RESOLVED bug")
    void closeBug_NotResolved_ThrowsException() {
        when(bugRepository.findById(1L)).thenReturn(Optional.of(openBug));

        assertThatThrownBy(() -> bugService.closeBug(1L))
                .isInstanceOf(BugTrackerException.class)
                .hasMessageContaining("Only RESOLVED bugs can be closed");
    }

    // ── TC-011: Reject OPEN bug ───────────────────────────────────────────────
    @Test
    @DisplayName("TC-011: Should reject an OPEN bug with a reason")
    void rejectBug_Success() {
        when(bugRepository.findById(1L)).thenReturn(Optional.of(openBug));
        when(bugRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Bug result = bugService.rejectBug(1L, "Could not reproduce on any device");

        assertThat(result.getStatus()).isEqualTo(BugStatus.REJECTED);
        assertThat(result.getResolutionComment()).contains("Could not reproduce");
    }

    // ── TC-012: Reopen RESOLVED bug ───────────────────────────────────────────
    @Test
    @DisplayName("TC-012: Should reopen a RESOLVED bug when fix did not work")
    void reopenBug_FromResolved_Success() {
        when(bugRepository.findById(3L)).thenReturn(Optional.of(resolvedBug));
        when(bugRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Bug result = bugService.reopenBug(3L, "Fix did not work — issue still present in build 2.1.3");

        assertThat(result.getStatus()).isEqualTo(BugStatus.REOPENED);
        assertThat(result.getResolvedOn()).isNull(); // resolved date cleared
    }

    // ── TC-013: Cannot reopen IN_PROGRESS bug ─────────────────────────────────
    @Test
    @DisplayName("TC-013: Should throw exception when reopening an IN_PROGRESS bug")
    void reopenBug_InProgress_ThrowsException() {
        when(bugRepository.findById(2L)).thenReturn(Optional.of(inProgressBug));

        assertThatThrownBy(() -> bugService.reopenBug(2L, "reason"))
                .isInstanceOf(BugTrackerException.class)
                .hasMessageContaining("Only RESOLVED or CLOSED bugs can be reopened");
    }

    // ── TC-014: Bug not found ─────────────────────────────────────────────────
    @Test
    @DisplayName("TC-014: Should throw ResourceNotFoundException for invalid bug ID")
    void getBugById_NotFound_ThrowsException() {
        when(bugRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bugService.getBugById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Bug not found with ID: 999");
    }
}
