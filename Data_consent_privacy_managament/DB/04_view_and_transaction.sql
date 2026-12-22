USE data_privacy_consent;

CREATE OR REPLACE VIEW vw_consent_summary AS
SELECT c.consent_id, dp.principal_id, dp.full_name, p.purpose_name,
       c.consent_status, c.consent_date, c.expiry_date,
       CASE WHEN c.consent_status='ACTIVE'
             AND (c.expiry_date IS NULL OR c.expiry_date >= NOW())
            THEN 'PERMITTED' ELSE 'NOT PERMITTED' END AS processing_permission
FROM consent_record c
JOIN data_principal dp ON dp.principal_id=c.principal_id
JOIN processing_purpose p ON p.purpose_id=c.purpose_id;

-- Multi-table transaction example: create a rights request and withdraw consent.
-- This demonstrates a single business operation changing two related tables.
START TRANSACTION;

INSERT INTO rights_request
    (principal_id, request_type, request_status, request_date, due_date)
VALUES
    (1, 'ACCESS', 'RECEIVED', CURRENT_DATE, DATE_ADD(CURRENT_DATE, INTERVAL 30 DAY));

UPDATE consent_record
SET consent_status = 'WITHDRAWN'
WHERE principal_id = 1 AND purpose_id = 1;

COMMIT;

-- If a statement fails before COMMIT, execute ROLLBACK.
