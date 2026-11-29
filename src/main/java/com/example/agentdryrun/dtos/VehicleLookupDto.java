package com.example.agentdryrun.dtos;

import java.util.List;

public class VehicleLookupDto {

    private Long vehicleId;
    private String registrationNumber;
    private String make;
    private String model;
    private String colour;
    private int offenceCount;
    private List<OpenParkingReportDto> openReports;

    public VehicleLookupDto() {
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getMake() {
        return make;
    }

    public void setMake(String make) {
        this.make = make;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getColour() {
        return colour;
    }

    public void setColour(String colour) {
        this.colour = colour;
    }

    public int getOffenceCount() {
        return offenceCount;
    }

    public void setOffenceCount(int offenceCount) {
        this.offenceCount = offenceCount;
    }

    public List<OpenParkingReportDto> getOpenReports() {
        return openReports;
    }

    public void setOpenReports(List<OpenParkingReportDto> openReports) {
        this.openReports = openReports;
    }
}
