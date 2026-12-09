package com.example.agentdryrun.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.example.agentdryrun.dtos.BaseParkingReportRequest;
import com.example.agentdryrun.dtos.OpenParkingReportDto;
import com.example.agentdryrun.dtos.ParkingReportDto;
import com.example.agentdryrun.entity.ParkingReport;

import com.example.agentdryrun.dtos.NearbyParkingReportDto;
import com.example.agentdryrun.repository.ParkingReportRepository.ReportWithVotingDetailsProjection;

@Mapper(
        componentModel = "spring",
        uses = {VehicleMapper.class,VotingMapper.class},
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface ParkingReportMapper {
    @Mapping(source = "reporter.id", target = "reporterId")
    ParkingReportDto toDto(ParkingReport parkingReport);

    @Mapping(target = "reporter", ignore = true)
    @Mapping(target = "vehicle", ignore = true)
    @Mapping(target = "submittedAt", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "verificationStatus", ignore = true)
    @Mapping(target = "clearanceStatus", ignore = true)
    ParkingReport toEntity(BaseParkingReportRequest request);

    OpenParkingReportDto toOpenParkingReportDto(ParkingReport report);

    @Mapping(target = "vehicle", source = "projection")
    @Mapping(target = "voting", source = "projection")
    ParkingReportDto toParkingReportDto(
            ReportWithVotingDetailsProjection projection);


    @Mapping(target = "vehicle", source = "projection")
    @Mapping(target = "voting", source = "projection")
    NearbyParkingReportDto toNearbyParkingReportDto(
            ReportWithVotingDetailsProjection projection);
}
