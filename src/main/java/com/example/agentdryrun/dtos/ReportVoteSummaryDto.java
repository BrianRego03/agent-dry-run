
package com.example.agentdryrun.dtos;

import com.example.agentdryrun.entity.VoteType;

public class ReportVoteSummaryDto {

    private Long reportId;
    private long legitVotes;
    private long bogusVotes;
    private VoteType myVote;
    private boolean votingOpen;

    public ReportVoteSummaryDto(
            Long reportId,
            long legitVotes,
            long bogusVotes,
            VoteType myVote,
            boolean votingOpen) {

        this.reportId = reportId;
        this.legitVotes = legitVotes;
        this.bogusVotes = bogusVotes;
        this.myVote = myVote;
        this.votingOpen = votingOpen;
    }

    public Long getReportId() {
        return reportId;
    }

    public long getLegitVotes() {
        return legitVotes;
    }

    public long getBogusVotes() {
        return bogusVotes;
    }

    public VoteType getMyVote() {
        return myVote;
    }

    public boolean isVotingOpen() {
        return votingOpen;
    }
}
