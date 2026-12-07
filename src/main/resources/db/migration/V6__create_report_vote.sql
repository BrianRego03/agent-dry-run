CREATE TABLE report_vote (
    vote_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    report_id BIGINT NOT NULL REFERENCES parking_report(report_id),
    user_id INT NOT NULL REFERENCES users(id),

    vote_type VARCHAR(16) NOT NULL
        CHECK (vote_type IN ('LEGIT', 'BOGUS')),

    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,

    distance_from_report DOUBLE PRECISION NOT NULL,

    voted_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    vote_status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE'
        CHECK (vote_status IN ('ACTIVE', 'INVALIDATED', 'REVERSED'))
);

-- A user can have only one ACTIVE vote per report.
-- Historical votes remain in the table.
CREATE UNIQUE INDEX uq_report_vote_active_user
ON report_vote(report_id, user_id)
WHERE vote_status = 'ACTIVE';

-- Helps retrieve and count active votes for a report.
CREATE INDEX idx_report_vote_report_status
ON report_vote(report_id, vote_status);