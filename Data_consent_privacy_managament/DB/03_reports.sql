USE data_privacy_consent;

-- R1: Consent rate per purpose.
-- Rate = active consents / all consent records for that purpose * 100.
SELECT
    p.purpose_id,
    p.purpose_name,
    COUNT(c.consent_id) AS total_consents,
    SUM(CASE WHEN c.consent_status = 'ACTIVE'
              AND (c.expiry_date IS NULL OR c.expiry_date >= NOW())
             THEN 1 ELSE 0 END) AS active_consents,
    ROUND(
        100.0 * SUM(CASE WHEN c.consent_status = 'ACTIVE'
                          AND (c.expiry_date IS NULL OR c.expiry_date >= NOW())
                         THEN 1 ELSE 0 END)
        / NULLIF(COUNT(c.consent_id), 0), 2
    ) AS consent_rate_percentage
FROM processing_purpose p
LEFT JOIN consent_record c ON p.purpose_id = c.purpose_id
GROUP BY p.purpose_id, p.purpose_name;

-- R2: Requests completed within the 30-day deadline.
SELECT
    r.request_id,
    dp.full_name,
    r.request_type,
    r.request_date,
    r.due_date,
    r.completed_date,
    CASE
        WHEN r.completed_date IS NOT NULL AND r.completed_date <= r.due_date
        THEN 'Completed within deadline'
        ELSE 'Not completed within deadline'
    END AS deadline_result
FROM rights_request r
JOIN data_principal dp ON r.principal_id = dp.principal_id
WHERE r.request_status = 'COMPLETED';

-- R3: Records past their retention period.
-- This report uses consent records as the identifiable records in this Sprint 1 schema.
SELECT
    c.consent_id,
    dp.full_name,
    p.purpose_name,
    c.consent_date,
    rp.retention_days,
    DATE_ADD(c.consent_date, INTERVAL rp.retention_days DAY) AS retention_end_date
FROM consent_record c
JOIN data_principal dp ON c.principal_id = dp.principal_id
JOIN purpose_data_category pdc ON c.purpose_id = pdc.purpose_id
JOIN retention_policy rp ON pdc.category_id = rp.category_id
JOIN processing_purpose p ON c.purpose_id = p.purpose_id
WHERE DATE_ADD(c.consent_date, INTERVAL rp.retention_days DAY) < NOW()
  AND rp.legal_hold = FALSE;
