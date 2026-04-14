CREATE SCHEMA IF NOT EXISTS team_service;

CREATE TABLE IF NOT EXISTS team_service.teams (
                                                  id BIGSERIAL PRIMARY KEY,
                                                  name VARCHAR(255) NOT NULL,
    owner_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP
    );

CREATE TABLE IF NOT EXISTS team_service.team_members (
                                                         id BIGSERIAL PRIMARY KEY,
                                                         team_id BIGINT NOT NULL,
                                                         user_id BIGINT NOT NULL,
                                                         created_at TIMESTAMP NOT NULL DEFAULT now(),
    CONSTRAINT uq_team_member UNIQUE (team_id, user_id)
    );