-- Scope assets to the owning user (each account sees only its own data)
ALTER TABLE properties ADD COLUMN IF NOT EXISTS owner_user_id UUID;
ALTER TABLE tenants ADD COLUMN IF NOT EXISTS owner_user_id UUID;
ALTER TABLE tenancy_contracts ADD COLUMN IF NOT EXISTS owner_user_id UUID;

CREATE INDEX IF NOT EXISTS idx_properties_owner_user ON properties (owner_user_id);
CREATE INDEX IF NOT EXISTS idx_tenants_owner_user ON tenants (owner_user_id);
CREATE INDEX IF NOT EXISTS idx_contracts_owner_user ON tenancy_contracts (owner_user_id);
