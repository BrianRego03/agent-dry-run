
package com.example.agentdryrun.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "report_vote")
public class ReportVote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "vote_id")
    private Long voteId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "report_id", nullable = false)
    private ParkingReport report;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "vote_type", nullable = false, length = 16)
    private VoteType voteType;

    @Column(name = "latitude", nullable = false)
    private Double latitude;

    @Column(name = "longitude", nullable = false)
    private Double longitude;

    @Column(name = "distance_from_report", nullable = false)
    private Double distanceFromReport;

    @Column(name = "voted_at", nullable = false, updatable = false)
    private Instant votedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "vote_status", nullable = false, length = 16)
    private VoteStatus voteStatus = VoteStatus.ACTIVE;

    public ReportVote() {
    }

    public ReportVote(
            ParkingReport report,
            User user,
            VoteType voteType,
            Double latitude,
            Double longitude,
            Double distanceFromReport
    ) {
        this.report = report;
        this.user = user;
        this.voteType = voteType;
        this.latitude = latitude;
        this.longitude = longitude;
        this.distanceFromReport = distanceFromReport;
        this.votedAt = Instant.now();
        this.voteStatus = VoteStatus.ACTIVE;
    }

    public Long getVoteId() {
        return voteId;
    }

    public ParkingReport getReport() {
        return report;
    }

    public User getUser() {
        return user;
    }

    public VoteType getVoteType() {
        return voteType;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public Double getDistanceFromReport() {
        return distanceFromReport;
    }

    public Instant getVotedAt() {
        return votedAt;
    }

    public VoteStatus getVoteStatus() {
        return voteStatus;
    }

    public void setVoteStatus(VoteStatus voteStatus) {
        this.voteStatus = voteStatus;
    }
}
