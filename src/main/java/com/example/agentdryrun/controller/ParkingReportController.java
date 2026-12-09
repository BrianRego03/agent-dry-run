package com.example.agentdryrun.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.example.agentdryrun.dtos.CreateParkingReportRequest;
import com.example.agentdryrun.dtos.CreateParkingReportWithVehicleRequest;
import com.example.agentdryrun.dtos.NearbyParkingReportDto;
import com.example.agentdryrun.dtos.ParkingReportDto;
import com.example.agentdryrun.service.ParkingReportService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;

@Tag(name = "Parking Reports", description = "Submit and retrieve parking violation reports")
@RestController
@RequestMapping("/parking-reports")
public class ParkingReportController {
    private final ParkingReportService parkingReportService;

    public ParkingReportController(ParkingReportService parkingReportService) {
        this.parkingReportService = parkingReportService;
    }

    @Operation(summary = "Submit report — existing vehicle",
            description = "Creates a parking violation report linked to a vehicle already in the system")
    @ApiResponse(responseCode = "201", description = "Report created")
    @ApiResponse(responseCode = "400", description = "Invalid request or vehicle not found")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @PostMapping("/existing-vehicle")
    public ResponseEntity<ParkingReportDto> registerWithExistingVehicle(
            @Valid @RequestBody CreateParkingReportRequest request,
            Authentication authentication,
            UriComponentsBuilder uriBuilder
    ) {
        int reporterId = resolveReporterId(authentication);
        ParkingReportDto created = parkingReportService.registerReportWithExistingVehicle(reporterId, request);
        return createdResponse(created, uriBuilder);
    }

    @Operation(summary = "Submit report — new vehicle",
            description = "Creates a parking violation report and registers a new vehicle in a single request")
    @ApiResponse(responseCode = "201", description = "Report and vehicle created")
    @ApiResponse(responseCode = "400", description = "Invalid request or vehicle registration already exists")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @PostMapping("/new-vehicle")
    public ResponseEntity<ParkingReportDto> registerWithNewVehicle(
            @Valid @RequestBody CreateParkingReportWithVehicleRequest request,
            Authentication authentication,
            UriComponentsBuilder uriBuilder
    ) {
        int reporterId = resolveReporterId(authentication);
        ParkingReportDto created = parkingReportService.registerReportWithNewVehicle(reporterId, request);
        return createdResponse(created, uriBuilder);
    }

    @Operation(summary = "Get report by ID", description = "Fetches a single parking report by its ID")
    @ApiResponse(responseCode = "200", description = "Report found")
    @ApiResponse(responseCode = "404", description = "Report not found")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @GetMapping("/{id}")
    public ResponseEntity<ParkingReportDto> getReportById(@PathVariable Long id,
        Authentication authentication) {
        int userId = resolveReporterId(authentication);
        return ResponseEntity.ok(parkingReportService.getByIdWithVotingDetails(id,userId));
    }

    @Operation(summary = "Get my reports", description = "Returns all parking reports submitted by the currently authenticated user")
    @ApiResponse(responseCode = "200", description = "List of reports returned (may be empty)")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @GetMapping("/my")
    public ResponseEntity<List<ParkingReportDto>> getMyReports(Authentication authentication) {
        int reporterId = resolveReporterId(authentication);
        return ResponseEntity.ok(parkingReportService.getReportsByReporterWithVotingDetails(reporterId,reporterId));
    }


    @Operation(summary = "Get nearby parking reports", description = "Returns open parking reports ordered by proximity to supplied coordinates")
    @ApiResponse(responseCode = "200", description = "Nearby reports returned")
    @GetMapping("/nearby")
    public ResponseEntity<List<NearbyParkingReportDto>> getNearbyReports(
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam(defaultValue = "5000") double radiusMeters,
            @RequestParam(defaultValue = "20") int limit,
            Authentication authentication) {
                int userId = resolveReporterId(authentication);
        return ResponseEntity.ok(
                parkingReportService.getNearbyReportsWithVotingDetails(
                        latitude,
                        longitude,
                        radiusMeters,
                        limit,userId));
    }



    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleEntityNotFound(EntityNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }

    private ResponseEntity<ParkingReportDto> createdResponse(ParkingReportDto created, UriComponentsBuilder uriBuilder) {
        URI uri = uriBuilder.path("/parking-reports/{id}")
                .buildAndExpand(created.getReportId())
                .toUri();
        return ResponseEntity.created(uri).body(created);
    }

    private int resolveReporterId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof Integer) {
            return (Integer) authentication.getPrincipal();
        }
        throw new IllegalArgumentException("Authenticated user ID not available");
    }
}
