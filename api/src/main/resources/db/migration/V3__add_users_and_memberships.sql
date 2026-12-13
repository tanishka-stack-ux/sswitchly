CREATE TABLE app_user (
                          id              UUID PRIMARY KEY,
                          email           TEXT NOT NULL,
                          password_hash   TEXT NOT NULL,
                          name            TEXT NOT NULL,
                          platform_owner  BOOLEAN NOT NULL DEFAULT false,
                          CONSTRAINT uq_user_email UNIQUE (email)
);

CREATE TABLE membership (
                            id               UUID PRIMARY KEY,
                            user_id          UUID NOT NULL REFERENCES app_user(id),
                            organization_id  UUID NOT NULL REFERENCES organization(id),
                            role             TEXT NOT NULL,
                            CONSTRAINT uq_membership_user_org UNIQUE (user_id, organization_id)
);