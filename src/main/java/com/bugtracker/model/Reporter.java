package com.bugtracker.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "reporters")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reporter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name is required")
    @Column(nullable = false)
    private String name;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    @Column(nullable = false, unique = true)
    private String email;

    @NotBlank(message = "Team is required")
    private String team;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.TESTER;

    public enum Role {
        TESTER, DEVELOPER, MANAGER
    }
}
