
package com.example.agentdryrun.service;

import com.example.agentdryrun.repository.ReportVoteRepository;
import com.example.agentdryrun.repository.ParkingReportRepository;
import com.example.agentdryrun.repository.UserRepository;
import org.springframework.stereotype.Service;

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
}
