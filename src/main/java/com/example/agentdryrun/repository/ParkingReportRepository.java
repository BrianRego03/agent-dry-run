package com.example.agentdryrun.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.agentdryrun.entity.ClearanceStatus;
import com.example.agentdryrun.entity.ParkingReport;
import com.example.agentdryrun.entity.ReportStatus;
import com.example.agentdryrun.entity.VerificationStatus;
import com.example.agentdryrun.entity.ViolationType;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;

public interface ParkingReportRepository extends JpaRepository<ParkingReport, Long> {
    List<ParkingReport> findByReporterId(int reporterId);

    List<ParkingReport> findByVehicleVehicleId(Long vehicleId);

    List<ParkingReport> findByStatus(ReportStatus status);

    List<ParkingReport> findByVerificationStatus(VerificationStatus verificationStatus);

    List<ParkingReport> findByClearanceStatus(ClearanceStatus clearanceStatus);

    List<ParkingReport> findByViolationType(ViolationType violationType);

    List<ParkingReport> findByVehicleVehicleIdAndStatus(
            Long vehicleId,
            ReportStatus status);


    @Query(value = """
            WITH user_location AS (
                SELECT CAST(
                    ST_SetSRID(
                        ST_MakePoint(:longitude, :latitude),
                        4326
                    ) AS geography
                ) AS location
            )
            SELECT
                p.report_id AS reportId,
                p.latitude AS latitude,
                p.longitude AS longitude,
                p.address AS address,
                p.violation_type AS violationType,
                p.description AS description,
                ST_Distance(p.location, u.location) AS distanceMeters

            FROM parking_report p
            CROSS JOIN user_location u

            WHERE p.location IS NOT NULL
              AND p.status = 'OPEN'
              AND ST_DWithin(
                  p.location,
                  u.location,
                  :radiusMeters
              )

            ORDER BY p.location <-> u.location

            LIMIT :limit
            """, nativeQuery = true)
    List<NearbyParkingReportProjection> findNearbyReports(
            @Param("latitude") double latitude,
            @Param("longitude") double longitude,
            @Param("radiusMeters") double radiusMeters,
            @Param("limit") int limit);


    @Query(value = """
            SELECT ST_Distance(
                p.location,
                CAST(
                    ST_SetSRID(
                        ST_MakePoint(:longitude, :latitude),
                        4326
                    ) AS geography
                )
            )
            FROM parking_report p
            WHERE p.report_id = :reportId
            """, nativeQuery = true)
    Double calculateDistanceFromReport(
            @Param("reportId") Long reportId,
            @Param("latitude") double latitude,
            @Param("longitude") double longitude);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM ParkingReport p WHERE p.reportId = :reportId")
    Optional<ParkingReport> findByIdForUpdate(
            @Param("reportId") Long reportId);


    interface ReportWithVotingDetailsProjection {

        Long getReportId();

        Integer getReporterId();

        Long getVehicleId();

        String getRegistrationNumber();

        String getMake();

        String getModel();

        String getColour();

        Instant getFirstSeenAt();

        Integer getOffenceCount();

        Double getLatitude();

        Double getLongitude();

        Double getReporterLatitude();

        Double getReporterLongitude();

        String getAddress();

        String getViolationType();

        String getDescription();

        Instant getReportedAt();

        Instant getSubmittedAt();

        String getStatus();

        String getVerificationStatus();

        String getClearanceStatus();

        Boolean getVotingOpen();

        Long getLegitVotes();

        Long getBogusVotes();

        String getMyVote();

        Double getDistanceMeters();
    }


    @Query(value = """
            SELECT
                p.report_id AS "reportId",
                p.reporter_id AS "reporterId",

                v.vehicle_id AS "vehicleId",
                v.registration_number AS "registrationNumber",
                v.make AS "make",
                v.model AS "model",
                v.colour AS "colour",
                v.first_seen_at AS "firstSeenAt",
                v.offence_count AS "offenceCount",

                p.latitude AS "latitude",
                p.longitude AS "longitude",
                p.reporter_latitude AS "reporterLatitude",
                p.reporter_longitude AS "reporterLongitude",
                p.address AS "address",
                p.violation_type AS "violationType",
                p.description AS "description",
                p.reported_at AS "reportedAt",
                p.submitted_at AS "submittedAt",
                p.status AS "status",
                p.verification_status AS "verificationStatus",
                p.clearance_status AS "clearanceStatus",

                (p.status = 'OPEN') AS "votingOpen",

                COALESCE(vs.legit_votes, 0) AS "legitVotes",
                COALESCE(vs.bogus_votes, 0) AS "bogusVotes",
                vs.my_vote AS "myVote",

                CAST(NULL AS DOUBLE PRECISION) AS "distanceMeters"

            FROM parking_report p

            LEFT JOIN vehicle v
                ON v.vehicle_id = p.vehicle_id

            LEFT JOIN (
                SELECT
                    report_id,
                    COUNT(*) FILTER (
                        WHERE vote_type = 'LEGIT'
                    ) AS legit_votes,
                    COUNT(*) FILTER (
                        WHERE vote_type = 'BOGUS'
                    ) AS bogus_votes,
                    MAX(
                        CASE
                            WHEN user_id = :userId THEN vote_type
                        END
                    ) AS my_vote
                FROM report_vote
                WHERE vote_status = 'ACTIVE'
                GROUP BY report_id
            ) vs ON vs.report_id = p.report_id

            WHERE p.report_id = :reportId
            """, nativeQuery = true)
    Optional<ReportWithVotingDetailsProjection> findReportWithVotingDetails(
            @Param("reportId") Long reportId,
            @Param("userId") int userId);



    @Query(value = """
            SELECT
                p.report_id AS "reportId",
                p.reporter_id AS "reporterId",

                v.vehicle_id AS "vehicleId",
                v.registration_number AS "registrationNumber",
                v.make AS "make",
                v.model AS "model",
                v.colour AS "colour",
                v.first_seen_at AS "firstSeenAt",
                v.offence_count AS "offenceCount",

                p.latitude AS "latitude",
                p.longitude AS "longitude",
                p.reporter_latitude AS "reporterLatitude",
                p.reporter_longitude AS "reporterLongitude",
                p.address AS "address",
                p.violation_type AS "violationType",
                p.description AS "description",
                p.reported_at AS "reportedAt",
                p.submitted_at AS "submittedAt",
                p.status AS "status",
                p.verification_status AS "verificationStatus",
                p.clearance_status AS "clearanceStatus",

                (p.status = 'OPEN') AS "votingOpen",

                COALESCE(vs.legit_votes, 0) AS "legitVotes",
                COALESCE(vs.bogus_votes, 0) AS "bogusVotes",
                vs.my_vote AS "myVote",

                CAST(NULL AS DOUBLE PRECISION) AS "distanceMeters"

            FROM parking_report p

            LEFT JOIN vehicle v
                ON v.vehicle_id = p.vehicle_id

            LEFT JOIN (
                SELECT
                    report_id,
                    COUNT(*) FILTER (
                        WHERE vote_type = 'LEGIT'
                    ) AS legit_votes,
                    COUNT(*) FILTER (
                        WHERE vote_type = 'BOGUS'
                    ) AS bogus_votes,
                    MAX(
                        CASE
                            WHEN user_id = :userId THEN vote_type
                        END
                    ) AS my_vote
                FROM report_vote
                WHERE vote_status = 'ACTIVE'
                GROUP BY report_id
            ) vs ON vs.report_id = p.report_id

            WHERE p.reporter_id = :reporterId

            ORDER BY p.submitted_at DESC
            """, nativeQuery = true)
    List<ReportWithVotingDetailsProjection> findMyReportsWithVotingDetails(
            @Param("reporterId") int reporterId,
            @Param("userId") int userId);


    @Query(value = """
            WITH user_location AS (
                SELECT CAST(
                    ST_SetSRID(
                        ST_MakePoint(:longitude, :latitude),
                        4326
                    ) AS geography
                ) AS location
            ),

            vote_summary AS (
                SELECT
                    report_id,
                    COUNT(*) FILTER (
                        WHERE vote_type = 'LEGIT'
                    ) AS legit_votes,
                    COUNT(*) FILTER (
                        WHERE vote_type = 'BOGUS'
                    ) AS bogus_votes,
                    MAX(
                        CASE
                            WHEN user_id = :userId THEN vote_type
                        END
                    ) AS my_vote
                FROM report_vote
                WHERE vote_status = 'ACTIVE'
                GROUP BY report_id
            )

            SELECT
                p.report_id AS "reportId",
                p.reporter_id AS "reporterId",

                v.vehicle_id AS "vehicleId",
                v.registration_number AS "registrationNumber",
                v.make AS "make",
                v.model AS "model",
                v.colour AS "colour",
                v.first_seen_at AS "firstSeenAt",
                v.offence_count AS "offenceCount",

                p.latitude AS "latitude",
                p.longitude AS "longitude",
                p.reporter_latitude AS "reporterLatitude",
                p.reporter_longitude AS "reporterLongitude",
                p.address AS "address",
                p.violation_type AS "violationType",
                p.description AS "description",
                p.reported_at AS "reportedAt",
                p.submitted_at AS "submittedAt",
                p.status AS "status",
                p.verification_status AS "verificationStatus",
                p.clearance_status AS "clearanceStatus",

                (p.status = 'OPEN') AS "votingOpen",

                COALESCE(vs.legit_votes, 0) AS "legitVotes",
                COALESCE(vs.bogus_votes, 0) AS "bogusVotes",
                vs.my_vote AS "myVote",

                ST_Distance(
                    p.location,
                    u.location
                ) AS "distanceMeters"

            FROM parking_report p

            CROSS JOIN user_location u

            LEFT JOIN vehicle v
                ON v.vehicle_id = p.vehicle_id

            LEFT JOIN vote_summary vs
                ON vs.report_id = p.report_id

            WHERE p.location IS NOT NULL
              AND p.status = 'OPEN'
              AND ST_DWithin(
                  p.location,
                  u.location,
                  :radiusMeters
              )

            ORDER BY p.location <-> u.location

            LIMIT :limit
            """, nativeQuery = true)
    List<ReportWithVotingDetailsProjection> findNearbyReportsWithVotingDetails(
            @Param("latitude") double latitude,
            @Param("longitude") double longitude,
            @Param("radiusMeters") double radiusMeters,
            @Param("limit") int limit,
            @Param("userId") int userId);
            
}
