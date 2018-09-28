
CREATE DATABASE cpsportal;
CREATE USER cpsportal WITH ENCRYPTED PASSWORD 'Portal4me';
GRANT ALL PRIVILEGES ON DATABASE cpsportal TO cpsportal;

CREATE DATABASE cpsentitlements;
CREATE USER cpsentitlements WITH ENCRYPTED PASSWORD 'Entitlements4you';
GRANT ALL PRIVILEGES ON DATABASE cpsentitlements TO cpsentitlements;

