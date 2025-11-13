CREATE TABLE IF NOT EXISTS resource (
    id SERIAL PRIMARY KEY,
    storage_id bigint,
    s3key VARCHAR NOT NULL UNIQUE,
    uploaded_at TIMESTAMP NOT NULL,
    storage_type VARCHAR NOT NULL,
    path VARCHAR NOT NULL
);
