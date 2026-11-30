package com.example.agentdryrun.repository;

public interface NearbyParkingReportProjection {
    Long getReportId();

    Double getLatitude();

    Double getLongitude();

    String getAddress();

    String getViolationType();

    String getDescription();

    Double getDistanceMeters();
}
