package com.example.agentdryrun.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.agentdryrun.entity.ReportVote;
import com.example.agentdryrun.entity.VoteStatus;
import com.example.agentdryrun.entity.VoteType;

import java.util.Collection;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    interface VoteSummaryProjection {
            Long getReportId();

            Long getLegitVotes();

            Long getBogusVotes();

            String getMyVote();
    }

    @Query(value = """
                    SELECT
                        p.report_id AS reportId,

                        COUNT(rv.vote_id) FILTER (
                            WHERE rv.vote_type = 'LEGIT'
                        ) AS legitVotes,

                        COUNT(rv.vote_id) FILTER (
                            WHERE rv.vote_type = 'BOGUS'
                        ) AS bogusVotes,

                        MAX(
                            CASE
                                WHEN rv.user_id = :userId
                                THEN rv.vote_type
                            END
                        ) AS myVote

                    FROM parking_report p

                    LEFT JOIN report_vote rv
                        ON rv.report_id = p.report_id
                        AND rv.vote_status = 'ACTIVE'

                    WHERE p.report_id IN (:reportIds)

                    GROUP BY p.report_id
                    """, nativeQuery = true)
    List<VoteSummaryProjection> findVoteSummariesByReportIds(
                    @Param("reportIds") Collection<Long> reportIds,
                    @Param("userId") int userId);


}