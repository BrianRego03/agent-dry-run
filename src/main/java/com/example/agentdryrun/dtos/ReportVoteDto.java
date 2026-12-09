
package com.example.agentdryrun.dtos;

import java.time.Instant;

import com.example.agentdryrun.entity.VoteStatus;
import com.example.agentdryrun.entity.VoteType;

public class ReportVoteDto {

    private Long voteId;
    private Long reportId;
    private VoteType voteType;
    private VoteStatus voteStatus;
    private Double distanceFromReport;
    private Instant votedAt;

    public ReportVoteDto(
            Long voteId,
            Long reportId,
            VoteType voteType,
            VoteStatus voteStatus,
            Double distanceFromReport,
            Instant votedAt) {

        this.voteId = voteId;
        this.reportId = reportId;
        this.voteType = voteType;
        this.voteStatus = voteStatus;
        this.distanceFromReport = distanceFromReport;
        this.votedAt = votedAt;
    }

    public Long getVoteId() {
        return voteId;
    }

    public Long getReportId() {
        return reportId;
    }

    public VoteType getVoteType() {
        return voteType;
    }

    public VoteStatus getVoteStatus() {
        return voteStatus;
    }

    public Double getDistanceFromReport() {
        return distanceFromReport;
    }

    public Instant getVotedAt() {
        return votedAt;
    } 
}
