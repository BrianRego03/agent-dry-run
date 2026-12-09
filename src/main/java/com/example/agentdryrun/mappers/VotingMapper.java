package com.example.agentdryrun.mappers;

import org.mapstruct.Mapper;

import com.example.agentdryrun.dtos.VotingSummaryDto;
import com.example.agentdryrun.repository.ParkingReportRepository.ReportWithVotingDetailsProjection;

@Mapper(componentModel = "spring")
public interface VotingMapper {
    VotingSummaryDto toDto(ReportWithVotingDetailsProjection projection);
    
    
}
