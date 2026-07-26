-- Creates one database per service. Each service also uses ddl-auto: update,
-- so Hibernate creates its own tables on first startup — this script only
-- needs to make sure the databases themselves exist.
CREATE DATABASE productdb;
CREATE DATABASE orderdb;
CREATE DATABASE paymentdb;
