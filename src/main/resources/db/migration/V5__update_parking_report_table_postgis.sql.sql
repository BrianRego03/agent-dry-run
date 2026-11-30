
-- Install PostGIS
CREATE EXTENSION IF NOT EXISTS postgis;

-- Add geographical column
ALTER TABLE parking_report
ADD COLUMN location geography(Point, 4326);

-- Populate existing reports
UPDATE parking_report
SET location = ST_SetSRID(
    ST_MakePoint(longitude, latitude),
    4326
)::geography;

-- Automatically maintain location when coordinates change
CREATE OR REPLACE FUNCTION update_parking_report_location()
RETURNS TRIGGER AS $$
BEGIN
    NEW.location = ST_SetSRID(
        ST_MakePoint(NEW.longitude, NEW.latitude),
        4326
    )::geography;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_parking_report_location
BEFORE INSERT OR UPDATE OF latitude, longitude
ON parking_report
FOR EACH ROW
EXECUTE FUNCTION update_parking_report_location();

-- Create spatial index
CREATE INDEX idx_parking_report_location
ON parking_report
USING GIST (location);
