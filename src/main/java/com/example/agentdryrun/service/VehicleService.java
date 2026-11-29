package com.example.agentdryrun.service;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.example.agentdryrun.dtos.OpenParkingReportDto;
import com.example.agentdryrun.dtos.VehicleLookupDto;
import com.example.agentdryrun.entity.ParkingReport;
import com.example.agentdryrun.entity.ReportStatus;
import com.example.agentdryrun.entity.Vehicle;
import com.example.agentdryrun.mappers.ParkingReportMapper;
import com.example.agentdryrun.mappers.VehicleMapper;
import com.example.agentdryrun.repository.ParkingReportRepository;
import com.example.agentdryrun.repository.VehicleRepository;

import jakarta.transaction.Transactional;

@Service
public class VehicleService {
    private final VehicleRepository vehicleRepository;
    private final ParkingReportRepository parkingReportRepository;
    private final VehicleMapper vehicleMapper;
    private final ParkingReportMapper parkingReportMapper;

    public VehicleService(VehicleRepository vehicleRepository,ParkingReportRepository parkingReportRepository,
        VehicleMapper vehicleMapper, ParkingReportMapper parkingReportMapper
    ) {
        this.vehicleRepository = vehicleRepository;
        this.parkingReportRepository=parkingReportRepository;
        this.parkingReportMapper = parkingReportMapper;
        this.vehicleMapper = vehicleMapper;
    }

    @Transactional
    public Vehicle registerVehicle(String registrationNumber, String make, String model, String colour, String occurredAt) {
        String normalized = normalizeRegistrationNumber(registrationNumber);
        if (vehicleRepository.existsByRegistrationNumber(normalized)) {
            throw new IllegalArgumentException("Vehicle with registration number already exists: " + normalized);
        }
        Instant firstSeenAt = parseOccurredAt(occurredAt);
        Vehicle vehicle = new Vehicle(normalized, make, model, colour, firstSeenAt);
        return vehicleRepository.save(vehicle);
    }

    public Vehicle getById(Long vehicleId) {
        return findVehicleOrThrow(vehicleId);
    }

    public Optional<Vehicle> getByRegistrationNumber(String registrationNumber) {
        return vehicleRepository.findByRegistrationNumber(normalizeRegistrationNumber(registrationNumber));
    }

    public List<Vehicle> getAllVehicles(String sort) {
        if (sort == null || sort.isBlank()) {
            return vehicleRepository.findAll();
        }
        return vehicleRepository.findAll(Sort.by(sort));
    }

    @Transactional
    public Vehicle updateVehicleDetails(Long vehicleId, String make, String model, String colour) {
        Vehicle vehicle = findVehicleOrThrow(vehicleId);
        vehicle.setMake(make);
        vehicle.setModel(model);
        vehicle.setColour(colour);
        return vehicleRepository.save(vehicle);
    }

    @Transactional
    public Vehicle incrementOffenceCount(Long vehicleId) {
        Vehicle vehicle = findVehicleOrThrow(vehicleId);
        vehicle.setOffenceCount(vehicle.getOffenceCount() + 1);
        return vehicleRepository.save(vehicle);
    }

    @Transactional
    public void deleteVehicle(Long vehicleId) {
        if (!vehicleRepository.existsById(vehicleId)) {
            throw new IllegalArgumentException("Vehicle not found: " + vehicleId);
        }
        vehicleRepository.deleteById(vehicleId);
    }

    private Vehicle findVehicleOrThrow(Long vehicleId) {
        return vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found: " + vehicleId));
    }

    private String normalizeRegistrationNumber(String registrationNumber) {
        if (registrationNumber == null || registrationNumber.isBlank()) {
            throw new IllegalArgumentException("Registration number must not be blank");
        }
        return registrationNumber.trim().replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
    }

    private Instant parseOccurredAt(String occurredAt) {
        if (occurredAt == null || occurredAt.isBlank()) {
            throw new IllegalArgumentException("Occurred timestamp must not be blank");
        }
        try {
            return OffsetDateTime.parse(occurredAt.trim()).toInstant();
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Invalid ISO-8601 timestamp for occurredAt: " + occurredAt, ex);
        }
    }

    public Optional<VehicleLookupDto> getVehicleLookup(String registrationNumber) {

        Optional<Vehicle> vehicleOptional = getByRegistrationNumber(registrationNumber);

        if (vehicleOptional.isEmpty()) {
            return Optional.empty();
        }

        Vehicle vehicle = vehicleOptional.get();

        List<OpenParkingReportDto> openReports = getOpenReports(vehicle.getVehicleId());

        VehicleLookupDto dto = vehicleMapper.toLookupDto(vehicle);
        dto.setOpenReports(openReports);

        return Optional.of(dto);
    }

    private List<OpenParkingReportDto> getOpenReports(Long vehicleId) {

        List<ParkingReport> reports = parkingReportRepository.findByVehicleVehicleIdAndStatus(
                vehicleId,
                ReportStatus.OPEN);

        return reports.stream()
                .map(parkingReportMapper::toOpenParkingReportDto)
                .toList();
    }
}
