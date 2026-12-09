-- V4: columns required by JPA entities but missing on live DB after V2 checksum lock

ALTER TABLE properties ADD COLUMN IF NOT EXISTS city VARCHAR(100);
ALTER TABLE properties ADD COLUMN IF NOT EXISTS road VARCHAR(255);
CREATE INDEX IF NOT EXISTS idx_properties_city ON properties(city);

ALTER TABLE property_media DROP CONSTRAINT IF EXISTS property_media_media_type_check;
ALTER TABLE property_media ADD CONSTRAINT property_media_media_type_check
    CHECK (media_type IN ('IMAGE', 'VIDEO', 'DOCUMENT', 'OTHER'));

ALTER TABLE tenancy_contracts ALTER COLUMN unit_id DROP NOT NULL;

ALTER TABLE tenants ADD COLUMN IF NOT EXISTS address TEXT;
ALTER TABLE tenants ADD COLUMN IF NOT EXISTS city VARCHAR(100);
ALTER TABLE tenants ADD COLUMN IF NOT EXISTS region VARCHAR(100);
ALTER TABLE tenants ADD COLUMN IF NOT EXISTS emergency_contact VARCHAR(255);
