
package com.example.agentdryrun.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.agentdryrun.dtos.CreateReportVoteRequest;
import com.example.agentdryrun.dtos.ReportVoteDto;
import com.example.agentdryrun.entity.ReportVote;
import com.example.agentdryrun.service.ReportVoteService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Report Votes", description = "Vote on parking violation reports")
@RestController
@RequestMapping("/report-votes")
public class ReportVoteController {

    private final ReportVoteService reportVoteService;

    public ReportVoteController(ReportVoteService reportVoteService) {
        this.reportVoteService = reportVoteService;
    }

    @Operation(
            summary = "Submit or change a report vote",
            description = "Submits a LEGIT or BOGUS vote, or changes an existing active vote"
    )
    @ApiResponse(responseCode = "200", description = "Vote submitted successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "403", description = "Voting not permitted")
    @ApiResponse(responseCode = "404", description = "Report not found")
    @ApiResponse(responseCode = "409", description = "Voting is closed or duplicate vote")

    @PostMapping("/{reportId}")
    public ResponseEntity<ReportVoteDto> submitVote(
            @PathVariable Long reportId,
            @Valid @RequestBody CreateReportVoteRequest request,
            Authentication authentication) {

        int userId = resolveUserId(authentication);

        ReportVote vote = reportVoteService.submitVote(
                reportId,
                userId,
                request
        );

        ReportVoteDto response = new ReportVoteDto(
                vote.getVoteId(),
                vote.getReport().getReportId(),
                vote.getVoteType(),
                vote.getVoteStatus(),
                vote.getDistanceFromReport(),
                vote.getVotedAt()
        );

        return ResponseEntity.ok(response);
    }

    private int resolveUserId(Authentication authentication) {

        if (authentication != null &&
                authentication.getPrincipal() instanceof Integer) {

            return (Integer) authentication.getPrincipal();
        }

        throw new IllegalArgumentException(
                "Authenticated user ID not available"
        );
    }
}
