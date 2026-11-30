package com.example.agentdryrun.dtos;

public record NearbyParkingReportDto(
        Long reportId,
        Double latitude,
        Double longitude,
        String address,
        String violationType,
        String description,
        Double distanceMeters) {
}