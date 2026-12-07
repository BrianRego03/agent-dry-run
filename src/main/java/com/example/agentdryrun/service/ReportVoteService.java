
package com.example.agentdryrun.service;

import com.example.agentdryrun.entity.ParkingReport;
import com.example.agentdryrun.entity.User;
import com.example.agentdryrun.repository.ReportVoteRepository;
import com.example.agentdryrun.repository.ParkingReportRepository;
import com.example.agentdryrun.repository.UserRepository;
import com.example.agentdryrun.entity.ReportStatus;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.agentdryrun.dtos.CreateReportVoteRequest;
import com.example.agentdryrun.entity.ReportVote;
import com.example.agentdryrun.entity.VoteStatus;
import org.springframework.transaction.annotation.Transactional;

import com.example.agentdryrun.entity.VerificationStatus;
import com.example.agentdryrun.entity.VoteType;

@Service
public class ReportVoteService {

    private final ReportVoteRepository reportVoteRepository;
    private final ParkingReportRepository parkingReportRepository;
    private final UserRepository userRepository;

    private static final double MAX_VOTING_DISTANCE_METERS = 100.0;

    public ReportVoteService(
            ReportVoteRepository reportVoteRepository,
            ParkingReportRepository parkingReportRepository,
            UserRepository userRepository) {

        this.reportVoteRepository = reportVoteRepository;
        this.parkingReportRepository = parkingReportRepository;
        this.userRepository = userRepository;
    }

    private ParkingReport findEligibleReport(Long reportId, int userId) {

        ParkingReport report = parkingReportRepository.findByIdForUpdate(reportId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Parking report not found"));

        if (report.getStatus() != ReportStatus.OPEN) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Voting is not open for this report");
        }

        if (report.getReporter().getId() == userId) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You cannot vote on your own report");
        }

        return report;
    }

    private User findUserOrThrow(int userId) {

        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));
    }


    private double validateVotingDistance(
            Long reportId,
            double latitude,
            double longitude) {

        Double distance = parkingReportRepository.calculateDistanceFromReport(
                reportId,
                latitude,
                longitude);

        if (distance == null) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Could not calculate distance from report location");
        }

        if (distance > MAX_VOTING_DISTANCE_METERS) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You must be within 100 metres of the incident to vote");
        }

        return distance;
    }



    @Transactional
    public ReportVote submitVote(Long reportId, int userId, CreateReportVoteRequest request) {

        ParkingReport report = findEligibleReport(reportId, userId);

        User user = findUserOrThrow(userId);

        double distance = validateVotingDistance(
                reportId,
                request.getLatitude(),
                request.getLongitude());

        // TODO: Check user's reputation and voting restrictions here.

        var existingVote = reportVoteRepository
                .findByReportReportIdAndUserIdAndVoteStatus(
                        reportId,
                        userId,
                        VoteStatus.ACTIVE);

        if (existingVote.isPresent()) {

            ReportVote oldVote = existingVote.get();

            if (oldVote.getVoteType() == request.getVoteType()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "You have already submitted this vote");
            }

            oldVote.setVoteStatus(VoteStatus.INVALIDATED);
            reportVoteRepository.saveAndFlush(oldVote);
        }

        ReportVote newVote = new ReportVote(
                report,
                user,
                request.getVoteType(),
                request.getLatitude(),
                request.getLongitude(),
                distance);

        ReportVote savedVote = reportVoteRepository.save(newVote);

        updateReportStatusAfterVote(report);

        return savedVote;
    }



    private void updateReportStatusAfterVote(ParkingReport report) {

        Long reportId = report.getReportId();

        long legitVotes = reportVoteRepository
                .countByReportReportIdAndVoteTypeAndVoteStatus(
                        reportId,
                        VoteType.LEGIT,
                        VoteStatus.ACTIVE);

        long bogusVotes = reportVoteRepository
                .countByReportReportIdAndVoteTypeAndVoteStatus(
                        reportId,
                        VoteType.BOGUS,
                        VoteStatus.ACTIVE);

        // Both sides have significant support: moderator review.
        if (legitVotes >= 3 && bogusVotes >= 3) {

            report.setStatus(ReportStatus.PENDING_REVIEW);
            report.setVerificationStatus(VerificationStatus.NEEDS_MODERATOR);
        }

        // Five or more LEGIT votes.
        else if (legitVotes >= 5) {

            report.setStatus(ReportStatus.CLOSED);
            report.setVerificationStatus(VerificationStatus.VERIFIED);
        }

        // Five or more BOGUS votes.
        else if (bogusVotes >= 5) {

            report.setStatus(ReportStatus.CLOSED);
            report.setVerificationStatus(VerificationStatus.REJECTED);
        }

        parkingReportRepository.save(report);
    }



}
