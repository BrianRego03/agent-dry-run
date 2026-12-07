package com.example.agentdryrun.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.agentdryrun.entity.ReportVote;
import com.example.agentdryrun.entity.VoteStatus;
import com.example.agentdryrun.entity.VoteType;

public interface ReportVoteRepository extends JpaRepository<ReportVote, Long> {

    Optional<ReportVote> findByReportReportIdAndUserIdAndVoteStatus(
            Long reportId,
            int userId,
            VoteStatus voteStatus
    );

    List<ReportVote> findByReportReportIdAndVoteStatus(
            Long reportId,
            VoteStatus voteStatus
    );

    long countByReportReportIdAndVoteTypeAndVoteStatus(
            Long reportId,
            VoteType voteType,
            VoteStatus voteStatus
    );
}