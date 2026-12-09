package com.example.agentdryrun.dtos;

import com.example.agentdryrun.entity.VoteType;

public record VotingSummaryDto(
        long legitVotes,
        long bogusVotes,
        VoteType myVote,
        boolean votingOpen) {
}