USE data_privacy_consent;

INSERT INTO data_principal (full_name, email, phone) VALUES
('Arun Kumar', 'arun@example.com', '9876500001'),
('Priya Sharma', 'priya@example.com', '9876500002'),
('Rahul Verma', 'rahul@example.com', '9876500003'),
('Sneha Raj', 'sneha@example.com', '9876500004'),
('Karthik S', 'karthik@example.com', '9876500005');

INSERT INTO processing_purpose (purpose_name, description) VALUES
('Marketing', 'Send promotional messages and offers'),
('Order Processing', 'Process and deliver customer orders'),
('Customer Support', 'Provide customer assistance'),
('Analytics', 'Analyse usage and service performance'),
('Account Management', 'Maintain customer accounts');

INSERT INTO data_category (category_name, description) VALUES
('Contact Details', 'Email address and phone number'),
('Identity Data', 'Name and identity information'),
('Payment Data', 'Payment and transaction information'),
('Usage Data', 'Application and website usage information'),
('Location Data', 'Customer location information');

INSERT INTO purpose_data_category (purpose_id, category_id) VALUES
(1,1), (1,2), (2,1), (2,3), (3,1),
(3,2), (4,4), (4,5), (5,1), (5,2);

INSERT INTO retention_policy
(category_id, retention_days, legal_hold, policy_description) VALUES
(1,365,FALSE,'Contact details retained for one year'),
(2,730,FALSE,'Identity data retained for two years'),
(3,2555,TRUE,'Payment records retained for legal compliance'),
(4,180,FALSE,'Usage data retained for six months'),
(5,365,FALSE,'Location data retained for one year');

INSERT INTO consent_record
(principal_id, purpose_id, consent_status, consent_date, expiry_date) VALUES
(1,1,'ACTIVE','2026-01-01 10:00:00','2027-01-01 10:00:00'),
(2,1,'WITHDRAWN','2026-01-02 10:00:00',NULL),
(3,1,'ACTIVE','2026-01-03 10:00:00','2027-01-03 10:00:00'),
(4,1,'ACTIVE','2026-01-04 10:00:00','2027-01-04 10:00:00'),
(5,1,'ACTIVE','2026-01-05 10:00:00','2027-01-05 10:00:00'),
(1,2,'ACTIVE','2026-01-06 10:00:00','2027-01-06 10:00:00'),
(2,2,'ACTIVE','2026-01-07 10:00:00','2027-01-07 10:00:00'),
(3,2,'ACTIVE','2026-01-08 10:00:00','2027-01-08 10:00:00'),
(4,2,'WITHDRAWN','2026-01-09 10:00:00',NULL),
(5,2,'ACTIVE','2026-01-10 10:00:00','2027-01-10 10:00:00'),
(1,3,'ACTIVE','2026-01-11 10:00:00','2027-01-11 10:00:00'),
(2,3,'ACTIVE','2026-01-12 10:00:00','2027-01-12 10:00:00'),
(3,3,'WITHDRAWN','2026-01-13 10:00:00',NULL),
(4,3,'ACTIVE','2026-01-14 10:00:00','2027-01-14 10:00:00'),
(5,3,'ACTIVE','2026-01-15 10:00:00','2027-01-15 10:00:00');

INSERT INTO rights_request
(principal_id, request_type, request_status, request_date, due_date, completed_date, rejection_reason) VALUES
(1,'ACCESS','COMPLETED','2026-01-01','2026-01-31','2026-01-20',NULL),
(2,'ERASURE','REJECTED','2026-01-05','2026-02-04',NULL,'Payment records are under legal retention'),
(3,'ACCESS','IN_PROGRESS','2026-01-10','2026-02-09',NULL,NULL),
(4,'ERASURE','COMPLETED','2026-01-15','2026-02-14','2026-01-25',NULL),
(5,'ACCESS','ESCALATED','2026-01-01','2026-01-31',NULL,NULL);
