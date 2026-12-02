CREATE TABLE organization (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    organization_type VARCHAR(20) NOT NULL
        CHECK (organization_type IN ('SOLO', 'AGENCY')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE app_user (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organization (id) ON DELETE RESTRICT,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(254) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'AGENT')),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX app_user_email_lower_uq ON app_user (LOWER(email));
CREATE INDEX app_user_organization_id_idx ON app_user (organization_id);

CREATE TABLE property (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organization (id) ON DELETE RESTRICT,
    agent_id UUID REFERENCES app_user (id) ON DELETE RESTRICT,
    title VARCHAR(120) NOT NULL,
    description VARCHAR(2000) NOT NULL,
    property_type VARCHAR(20) NOT NULL
        CHECK (property_type IN ('HOUSE', 'APARTMENT', 'LAND', 'COMMERCIAL')),
    operation_type VARCHAR(10) NOT NULL CHECK (operation_type IN ('SALE', 'RENT')),
    price NUMERIC(14, 2) NOT NULL CHECK (price > 0),
    currency VARCHAR(3) NOT NULL CHECK (currency ~ '^[A-Z]{3}$'),
    city VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL
        CHECK (status IN ('AVAILABLE', 'RESERVED', 'SOLD', 'RENTED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX property_organization_id_idx ON property (organization_id);
CREATE INDEX property_agent_id_idx ON property (agent_id);
CREATE INDEX property_status_idx ON property (status);

CREATE TABLE client (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organization (id) ON DELETE RESTRICT,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(254),
    phone VARCHAR(40),
    notes VARCHAR(2000) NOT NULL DEFAULT '',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX client_organization_id_idx ON client (organization_id);

CREATE TABLE inquiry (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organization (id) ON DELETE RESTRICT,
    property_id UUID NOT NULL REFERENCES property (id) ON DELETE RESTRICT,
    client_id UUID NOT NULL REFERENCES client (id) ON DELETE RESTRICT,
    assigned_agent_id UUID REFERENCES app_user (id) ON DELETE RESTRICT,
    status VARCHAR(24) NOT NULL DEFAULT 'NEW'
        CHECK (status IN ('NEW', 'CONTACTED', 'VISIT_SCHEDULED', 'CLOSED')),
    notes VARCHAR(2000) NOT NULL DEFAULT '',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX inquiry_organization_id_idx ON inquiry (organization_id);
CREATE INDEX inquiry_property_id_idx ON inquiry (property_id);
CREATE INDEX inquiry_client_id_idx ON inquiry (client_id);
CREATE INDEX inquiry_status_idx ON inquiry (status);

INSERT INTO organization (id, name, organization_type)
VALUES ('00000000-0000-0000-0000-000000000001', 'Inmobiliaria Demo', 'AGENCY');
