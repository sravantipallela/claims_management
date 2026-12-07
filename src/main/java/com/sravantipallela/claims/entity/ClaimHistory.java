package com.sravantipallela.claims.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.CreationTimestamp;

/** Append-only audit record of a change to a claim. Rows are never updated. */
@Entity
@Table(name = "claim_history")
public class ClaimHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "claim_id", nullable = false, updatable = false)
    private Claim claim;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 30, updatable = false)
    private HistoryEventType eventType;

    @Column(name = "old_value", length = 100, updatable = false)
    private String oldValue;

    @Column(name = "new_value", length = 100, updatable = false)
    private String newValue;

    @Column(name = "notes", columnDefinition = "text", updatable = false)
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected ClaimHistory() {
        // for JPA
    }

    public ClaimHistory(Claim claim, HistoryEventType eventType,
                        String oldValue, String newValue, String notes) {
        this.claim = claim;
        this.eventType = eventType;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.notes = notes;
    }

    public Long getId() { return id; }
    public Claim getClaim() { return claim; }
    public HistoryEventType getEventType() { return eventType; }
    public String getOldValue() { return oldValue; }
    public String getNewValue() { return newValue; }
    public String getNotes() { return notes; }
    public Instant getCreatedAt() { return createdAt; }
}
