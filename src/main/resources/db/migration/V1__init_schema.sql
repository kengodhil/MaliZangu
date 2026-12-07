-- Mali Zangu initial schema
-- Ownership and management are modeled as separate relationships.

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE users (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email           VARCHAR(255) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    full_name       VARCHAR(255) NOT NULL,
    phone           VARCHAR(50),
    status          VARCHAR(30) NOT NULL DEFAULT 'ACTIVE'
                    CHECK (status IN ('ACTIVE', 'INACTIVE', 'PENDING', 'SUSPENDED')),
    email_verified  BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE roles (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code        VARCHAR(50) NOT NULL UNIQUE,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(255)
);

CREATE TABLE user_roles (
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE organizations (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name            VARCHAR(255) NOT NULL,
    registration_no VARCHAR(100),
    type            VARCHAR(50) NOT NULL DEFAULT 'AGENCY'
                    CHECK (type IN ('AGENCY', 'INSTITUTIONAL', 'CORPORATE')),
    email           VARCHAR(255),
    phone           VARCHAR(50),
    address         TEXT,
    status          VARCHAR(30) NOT NULL DEFAULT 'ACTIVE'
                    CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED')),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE organization_members (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    user_id         UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    member_role     VARCHAR(50) NOT NULL DEFAULT 'PROPERTY_MANAGER'
                    CHECK (member_role IN ('AGENCY_ADMIN', 'PROPERTY_MANAGER', 'VIEWER')),
    status          VARCHAR(30) NOT NULL DEFAULT 'ACTIVE'
                    CHECK (status IN ('ACTIVE', 'INACTIVE', 'INVITED')),
    joined_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (organization_id, user_id)
);

CREATE TABLE property_owners (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id         UUID REFERENCES users(id) ON DELETE SET NULL,
    full_name       VARCHAR(255) NOT NULL,
    email           VARCHAR(255),
    phone           VARCHAR(50),
    id_type         VARCHAR(50),
    id_number       VARCHAR(100),
    notes           TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_property_owners_user ON property_owners(user_id);

CREATE TABLE properties (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reference_number    VARCHAR(50) NOT NULL UNIQUE,
    name                VARCHAR(255) NOT NULL,
    description         TEXT,
    category            VARCHAR(50) NOT NULL
                        CHECK (category IN (
                            'RESIDENTIAL', 'COMMERCIAL', 'INDUSTRIAL',
                            'MIXED_USE', 'LAND', 'APARTMENT_BUILDING',
                            'OFFICE', 'SHOPPING_COMPLEX', 'OTHER'
                        )),
    region              VARCHAR(100),
    district            VARCHAR(100),
    ward                VARCHAR(100),
    street              VARCHAR(255),
    physical_address    TEXT,
    latitude            DOUBLE PRECISION,
    longitude           DOUBLE PRECISION,
    size_value          NUMERIC(14, 2),
    size_unit           VARCHAR(20) DEFAULT 'SQM',
    status              VARCHAR(30) NOT NULL DEFAULT 'ACTIVE'
                        CHECK (status IN ('ACTIVE', 'INACTIVE', 'ARCHIVED', 'UNDER_DEVELOPMENT')),
    registered_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_properties_region ON properties(region);
CREATE INDEX idx_properties_district ON properties(district);
CREATE INDEX idx_properties_category ON properties(category);
CREATE INDEX idx_properties_coords ON properties(latitude, longitude);

CREATE TABLE property_ownerships (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    property_id     UUID NOT NULL REFERENCES properties(id) ON DELETE CASCADE,
    owner_id        UUID NOT NULL REFERENCES property_owners(id) ON DELETE CASCADE,
    ownership_share NUMERIC(5, 2) DEFAULT 100.00,
    is_primary      BOOLEAN NOT NULL DEFAULT TRUE,
    effective_from  DATE,
    effective_to    DATE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (property_id, owner_id)
);

CREATE INDEX idx_ownerships_property ON property_ownerships(property_id);
CREATE INDEX idx_ownerships_owner ON property_ownerships(owner_id);

CREATE TABLE property_management_assignments (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    property_id     UUID NOT NULL REFERENCES properties(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    effective_from  DATE NOT NULL DEFAULT CURRENT_DATE,
    effective_to    DATE,
    status          VARCHAR(30) NOT NULL DEFAULT 'ACTIVE'
                    CHECK (status IN ('ACTIVE', 'ENDED', 'SUSPENDED')),
    notes           TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (property_id, organization_id, effective_from)
);

CREATE INDEX idx_mgmt_property ON property_management_assignments(property_id);
CREATE INDEX idx_mgmt_org ON property_management_assignments(organization_id);

CREATE TABLE units (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    property_id     UUID NOT NULL REFERENCES properties(id) ON DELETE CASCADE,
    unit_code       VARCHAR(50) NOT NULL,
    unit_type       VARCHAR(50) NOT NULL
                    CHECK (unit_type IN (
                        'APARTMENT', 'OFFICE', 'SHOP', 'WAREHOUSE',
                        'HOUSE', 'ROOM', 'LAND_PLOT', 'OTHER'
                    )),
    floor_label     VARCHAR(50),
    description     TEXT,
    rental_price    NUMERIC(14, 2),
    currency        VARCHAR(3) NOT NULL DEFAULT 'TZS',
    occupancy_status VARCHAR(30) NOT NULL DEFAULT 'VACANT'
                    CHECK (occupancy_status IN ('VACANT', 'OCCUPIED', 'RESERVED', 'MAINTENANCE')),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (property_id, unit_code)
);

CREATE INDEX idx_units_property ON units(property_id);
CREATE INDEX idx_units_occupancy ON units(occupancy_status);

CREATE TABLE tenants (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    full_name       VARCHAR(255) NOT NULL,
    email           VARCHAR(255),
    phone           VARCHAR(50),
    id_type         VARCHAR(50),
    id_number       VARCHAR(100),
    status          VARCHAR(30) NOT NULL DEFAULT 'ACTIVE'
                    CHECK (status IN ('ACTIVE', 'INACTIVE', 'BLACKLISTED')),
    notes           TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE tenancy_contracts (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    contract_reference  VARCHAR(50) NOT NULL UNIQUE,
    tenant_id           UUID NOT NULL REFERENCES tenants(id),
    unit_id             UUID NOT NULL REFERENCES units(id),
    property_id         UUID NOT NULL REFERENCES properties(id),
    start_date          DATE NOT NULL,
    end_date            DATE,
    monthly_rent        NUMERIC(14, 2) NOT NULL,
    security_deposit    NUMERIC(14, 2),
    currency            VARCHAR(3) NOT NULL DEFAULT 'TZS',
    payment_frequency   VARCHAR(30) NOT NULL DEFAULT 'MONTHLY'
                        CHECK (payment_frequency IN ('MONTHLY', 'QUARTERLY', 'ANNUALLY', 'OTHER')),
    status              VARCHAR(30) NOT NULL DEFAULT 'ACTIVE'
                        CHECK (status IN (
                            'DRAFT', 'ACTIVE', 'EXPIRING', 'EXPIRED',
                            'TERMINATED', 'RENEWED'
                        )),
    terms_summary       TEXT,
    document_public_id  VARCHAR(255),
    document_url        VARCHAR(500),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_contracts_tenant ON tenancy_contracts(tenant_id);
CREATE INDEX idx_contracts_unit ON tenancy_contracts(unit_id);
CREATE INDEX idx_contracts_property ON tenancy_contracts(property_id);
CREATE INDEX idx_contracts_status ON tenancy_contracts(status);
CREATE INDEX idx_contracts_end_date ON tenancy_contracts(end_date);

CREATE TABLE property_media (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    property_id     UUID REFERENCES properties(id) ON DELETE CASCADE,
    unit_id         UUID REFERENCES units(id) ON DELETE CASCADE,
    cloudinary_id   VARCHAR(255) NOT NULL,
    url             VARCHAR(500) NOT NULL,
    secure_url      VARCHAR(500),
    media_type      VARCHAR(30) NOT NULL DEFAULT 'IMAGE'
                    CHECK (media_type IN ('IMAGE', 'DOCUMENT', 'OTHER')),
    caption         VARCHAR(255),
    sort_order      INT NOT NULL DEFAULT 0,
    is_primary      BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CHECK (property_id IS NOT NULL OR unit_id IS NOT NULL)
);

CREATE INDEX idx_media_property ON property_media(property_id);

CREATE TABLE audit_logs (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    actor_user_id   UUID REFERENCES users(id) ON DELETE SET NULL,
    action          VARCHAR(100) NOT NULL,
    entity_type     VARCHAR(100),
    entity_id       UUID,
    details         JSONB,
    ip_address      VARCHAR(45),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_audit_actor ON audit_logs(actor_user_id);
CREATE INDEX idx_audit_entity ON audit_logs(entity_type, entity_id);
CREATE INDEX idx_audit_created ON audit_logs(created_at);

INSERT INTO roles (code, name, description) VALUES
    ('PLATFORM_SUPER_ADMIN', 'Platform Super Administrator', 'Full platform control'),
    ('AGENCY_ADMIN', 'Agency Administrator', 'Manages agency organization and staff'),
    ('PROPERTY_MANAGER', 'Property Manager', 'Operational property management'),
    ('PROPERTY_OWNER', 'Property Owner', 'Owns one or more properties'),
    ('TENANT', 'Tenant', 'Limited tenant access');
