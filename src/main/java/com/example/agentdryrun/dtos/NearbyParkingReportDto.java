package com.example.agentdryrun.dtos;

public record NearbyParkingReportDto(
        Long reportId,
        VehicleDto vehicle,
        Double latitude,
        Double longitude,
        String address,
        String violationType,
        String description,
        Double distanceMeters,
        VotingSummaryDto voting) {
}