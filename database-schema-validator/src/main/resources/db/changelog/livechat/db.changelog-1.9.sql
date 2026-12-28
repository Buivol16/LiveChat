START TRANSACTION ;
CREATE TABLE "private".user_extra(user_id varchar(36) NOT NULL REFERENCES "keycloak".user_entity(id) PRIMARY KEY, bio varchar(300));
COMMIT;