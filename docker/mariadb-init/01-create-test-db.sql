-- Runs once, the first time the container starts with an empty volume.
-- The image already creates `txlab` (for running the app by hand).
-- txlab_test:      used by the integration tests (they delete rows freely)
-- txlab_reporting: a SECOND database, for experiment 20 (multiple transaction managers)
CREATE DATABASE IF NOT EXISTS txlab_test;
CREATE DATABASE IF NOT EXISTS txlab_reporting;
GRANT ALL PRIVILEGES ON txlab_test.* TO 'txlab'@'%';
GRANT ALL PRIVILEGES ON txlab_reporting.* TO 'txlab'@'%';
