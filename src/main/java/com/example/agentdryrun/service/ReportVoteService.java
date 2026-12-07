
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

        ParkingReport report = parkingReportRepository.findById(reportId)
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

}
