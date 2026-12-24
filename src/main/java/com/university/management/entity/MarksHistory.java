package com.university.management.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "marks_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MarksHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "marks_id", nullable = false)
    private Marks marks;

    @Column(name = "previous_internal", precision = 5, scale = 2)
    private BigDecimal previousInternal;

    @Column(name = "new_internal", precision = 5, scale = 2)
    private BigDecimal newInternal;

    @Column(name = "previous_assignment", precision = 5, scale = 2)
    private BigDecimal previousAssignment;

    @Column(name = "new_assignment", precision = 5, scale = 2)
    private BigDecimal newAssignment;

    @Column(name = "previous_mid_sem", precision = 5, scale = 2)
    private BigDecimal previousMidSem;

    @Column(name = "new_mid_sem", precision = 5, scale = 2)
    private BigDecimal newMidSem;

    @Column(name = "previous_final", precision = 5, scale = 2)
    private BigDecimal previousFinal;

    @Column(name = "new_final", precision = 5, scale = 2)
    private BigDecimal newFinal;

    @Column(name = "previous_total", precision = 5, scale = 2)
    private BigDecimal previousTotal;

    @Column(name = "new_total", precision = 5, scale = 2)
    private BigDecimal newTotal;

    @Column(name = "changed_by_email", nullable = false, length = 150)
    private String changedByEmail;

    @Column(name = "reason", length = 255)
    private String reason;

    @Column(name = "changed_at", nullable = false)
    private Instant changedAt;
}
