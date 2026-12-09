
-- =========================================================
-- RIDESYNC - REAL-TIME RIDE HAILING SYSTEM
-- SPRINT 1: DATABASE DESIGN AND IMPLEMENTATION
-- Technology: MySQL 8
-- =========================================================


-- =========================================================
-- STEP 1: CREATE DATABASE
-- =========================================================

CREATE DATABASE IF NOT EXISTS RideSyncDB;

USE RideSyncDB;


-- =========================================================
-- STEP 2: DROP TABLES IF THEY ALREADY EXIST
-- =========================================================

DROP TABLE IF EXISTS Rating;
DROP TABLE IF EXISTS Trip;
DROP TABLE IF EXISTS LocationPing;
DROP TABLE IF EXISTS Driver;
DROP TABLE IF EXISTS Vehicle;
DROP TABLE IF EXISTS Rider;


-- =========================================================
-- STEP 3: CREATE RIDER TABLE
-- =========================================================

CREATE TABLE Rider (
    RiderID INT AUTO_INCREMENT PRIMARY KEY,
    FirstName VARCHAR(50) NOT NULL,
    LastName VARCHAR(50) NOT NULL,
    Phone VARCHAR(20) NOT NULL
);


-- =========================================================
-- STEP 4: CREATE VEHICLE TABLE
-- =========================================================

CREATE TABLE Vehicle (
    VehicleID INT AUTO_INCREMENT PRIMARY KEY,
    PlateNumber VARCHAR(20) NOT NULL UNIQUE,
    Model VARCHAR(50) NOT NULL
);


-- =========================================================
-- STEP 5: CREATE DRIVER TABLE
-- =========================================================

CREATE TABLE Driver (
    DriverID INT AUTO_INCREMENT PRIMARY KEY,
    FirstName VARCHAR(50) NOT NULL,
    LastName VARCHAR(50) NOT NULL,
    VehicleID INT,
    Status VARCHAR(20) DEFAULT 'Offline'
);


-- =========================================================
-- STEP 6: CREATE LOCATIONPING TABLE
-- =========================================================

CREATE TABLE LocationPing (
    PingID BIGINT AUTO_INCREMENT PRIMARY KEY,
    DriverID INT NOT NULL,
    Latitude DECIMAL(9,6) NOT NULL,
    Longitude DECIMAL(9,6) NOT NULL,
    RecordedAt DATETIME(6) NOT NULL,

    CONSTRAINT fk_ping_driver
    FOREIGN KEY (DriverID)
    REFERENCES Driver(DriverID),

    INDEX idx_driver_recorded (DriverID, RecordedAt)
);


-- =========================================================
-- STEP 7: CREATE TRIP TABLE
-- =========================================================

CREATE TABLE Trip (
    TripID INT AUTO_INCREMENT PRIMARY KEY,
    RiderID INT NOT NULL,
    DriverID INT,
    RequestedAt DATETIME(6) NOT NULL,
    MatchedAt DATETIME(6),
    Status VARCHAR(20) DEFAULT 'Requested',
    Fare DECIMAL(10,2),

    CONSTRAINT fk_trip_rider
    FOREIGN KEY (RiderID)
    REFERENCES Rider(RiderID),

    CONSTRAINT fk_trip_driver
    FOREIGN KEY (DriverID)
    REFERENCES Driver(DriverID)
);


-- =========================================================
-- STEP 8: CREATE RATING TABLE
-- =========================================================

CREATE TABLE Rating (
    RatingID INT AUTO_INCREMENT PRIMARY KEY,
    TripID INT NOT NULL,
    Stars INT NOT NULL,
    Comment VARCHAR(200),

    CONSTRAINT fk_rating_trip
    FOREIGN KEY (TripID)
    REFERENCES Trip(TripID),

    CONSTRAINT chk_rating_stars
    CHECK (Stars BETWEEN 1 AND 5)
);


-- =========================================================
-- STEP 9: INSERT RIDER DATA (10 RECORDS)
-- =========================================================

INSERT INTO Rider (FirstName, LastName, Phone)
VALUES
('Rahul','Kumar','9876543210'),
('Arun','Raj','9876543211'),
('Vijay','Kumar','9876543212'),
('Karthik','Raja','9876543213'),
('Ajay','Kumar','9876543214'),
('Suresh','Babu','9876543215'),
('Praveen','Raj','9876543216'),
('Manoj','Kumar','9876543217'),
('Hari','Krishnan','9876543218'),
('Dinesh','Raj','9876543219');


-- =========================================================
-- STEP 10: INSERT VEHICLE DATA (10 RECORDS)
-- =========================================================

INSERT INTO Vehicle (PlateNumber, Model)
VALUES
('TN01AB1001','Swift Dzire'),
('TN01AB1002','Hyundai Aura'),
('TN01AB1003','Honda City'),
('TN01AB1004','Toyota Etios'),
('TN01AB1005','Maruti Baleno'),
('TN01AB1006','Hyundai i20'),
('TN01AB1007','Tata Nexon'),
('TN01AB1008','Honda Amaze'),
('TN01AB1009','Toyota Innova'),
('TN01AB1010','Maruti Swift');


-- =========================================================
-- STEP 11: INSERT DRIVER DATA (10 RECORDS)
-- =========================================================

INSERT INTO Driver
(FirstName, LastName, VehicleID, Status)
VALUES
('Arun','Raj',1,'Online'),
('Bala','Kumar',2,'Online'),
('Chandru','Raj',3,'Offline'),
('Dinesh','Kumar',4,'Online'),
('Elango','Raj',5,'OnTrip'),
('Farooq','Ali',6,'Online'),
('Gokul','Raj',7,'Offline'),
('Hari','Babu',8,'Online'),
('Imran','Khan',9,'OnTrip'),
('Jeeva','Kumar',10,'Online');


-- =========================================================
-- STEP 12: INSERT LOCATIONPING DATA (10 RECORDS)
-- =========================================================

INSERT INTO LocationPing
(DriverID, Latitude, Longitude, RecordedAt)
VALUES
(1,13.082700,80.270700,NOW(6)),
(2,13.060400,80.249600,NOW(6)),
(3,13.047500,80.209000,NOW(6)),
(4,13.035800,80.220900,NOW(6)),
(5,13.087800,80.278500,NOW(6)),
(6,13.010800,80.235000,NOW(6)),
(7,13.069400,80.194800,NOW(6)),
(8,13.033900,80.267600,NOW(6)),
(9,13.082000,80.210000,NOW(6)),
(10,13.047000,80.250000,NOW(6));


-- =========================================================
-- STEP 13: INSERT TRIP DATA (10 RECORDS)
-- =========================================================

INSERT INTO Trip
(RiderID, DriverID, RequestedAt, MatchedAt, Status, Fare)
VALUES
(1,1,NOW(6),NOW(6),'Completed',250.00),
(2,2,NOW(6),NOW(6),'Completed',180.00),
(3,3,NOW(6),NOW(6),'Completed',320.00),
(4,4,NOW(6),NOW(6),'Completed',150.00),
(5,5,NOW(6),NOW(6),'Completed',400.00),
(6,6,NOW(6),NOW(6),'Completed',220.00),
(7,7,NOW(6),NOW(6),'Completed',190.00),
(8,8,NOW(6),NOW(6),'Completed',300.00),
(9,9,NOW(6),NOW(6),'Completed',275.00),
(10,10,NOW(6),NOW(6),'Completed',350.00);


-- =========================================================
-- STEP 14: INSERT RATING DATA (10 RECORDS)
-- =========================================================

INSERT INTO Rating (TripID, Stars, Comment)
VALUES
(1,5,'Excellent service'),
(2,4,'Good experience'),
(3,5,'Very comfortable'),
(4,3,'Average service'),
(5,5,'Friendly driver'),
(6,4,'Good driving'),
(7,5,'Excellent ride'),
(8,3,'Could be better'),
(9,4,'Nice experience'),
(10,5,'Perfect service');


-- =========================================================
-- STEP 15: INSERT 200 ADDITIONAL LOCATIONPING RECORDS
-- =========================================================

INSERT INTO LocationPing
(DriverID, Latitude, Longitude, RecordedAt)

WITH RECURSIVE numbers AS (
    SELECT 1 AS n

    UNION ALL

    SELECT n + 1
    FROM numbers
    WHERE n < 200
)

SELECT
    MOD(n - 1, 10) + 1,
    13.082700 + (n * 0.000010),
    80.270700 + (n * 0.000010),
    NOW(6) - INTERVAL n SECOND
FROM numbers;


-- =========================================================
-- STEP 16: DISPLAY ALL TABLES
-- =========================================================

SHOW TABLES;


-- =========================================================
-- STEP 17: DISPLAY TABLE STRUCTURES
-- =========================================================

DESC Rider;
DESC Driver;
DESC Vehicle;
DESC LocationPing;
DESC Trip;
DESC Rating;


-- =========================================================
-- STEP 18: DISPLAY ALL INSERTED RECORDS
-- =========================================================

SELECT * FROM Rider;
SELECT * FROM Vehicle;
SELECT * FROM Driver;
SELECT * FROM LocationPing;
SELECT * FROM Trip;
SELECT * FROM Rating;


-- =========================================================
-- STEP 19: VERIFY RECORD COUNTS
-- =========================================================

SELECT 'Rider' AS TableName, COUNT(*) AS TotalRows FROM Rider

UNION ALL

SELECT 'Driver', COUNT(*) FROM Driver

UNION ALL

SELECT 'Vehicle', COUNT(*) FROM Vehicle

UNION ALL

SELECT 'LocationPing', COUNT(*) FROM LocationPing

UNION ALL

SELECT 'Trip', COUNT(*) FROM Trip

UNION ALL

SELECT 'Rating', COUNT(*) FROM Rating;


-- =========================================================
-- STEP 20: VERIFY FOREIGN KEY RELATIONSHIPS
-- =========================================================

SELECT
    t.TripID,
    r.FirstName AS RiderName,
    d.FirstName AS DriverName,
    t.Status,
    t.Fare
FROM Trip t
JOIN Rider r ON t.RiderID = r.RiderID
LEFT JOIN Driver d ON t.DriverID = d.DriverID;


-- =========================================================
-- STEP 21: VERIFY DRIVER LOCATION HISTORY
-- =========================================================

SELECT
    d.DriverID,
    d.FirstName,
    COUNT(lp.PingID) AS TotalLocationUpdates
FROM Driver d
LEFT JOIN LocationPing lp
ON d.DriverID = lp.DriverID
GROUP BY d.DriverID, d.FirstName;


-- =========================================================
-- STEP 22: VERIFY DEFAULT CONSTRAINT
-- =========================================================

INSERT INTO Driver (FirstName, LastName, VehicleID)
VALUES ('Test','Driver',1);

SELECT * FROM Driver
WHERE FirstName = 'Test';


-- =========================================================
-- STEP 23: VERIFY INDEX
-- =========================================================

SHOW INDEX FROM LocationPing;


-- =========================================================
-- STEP 24: CONSTRAINT TESTING
-- RUN THESE INDIVIDUALLY AFTER THE MAIN SCRIPT
-- EACH SHOULD GENERATE AN ERROR
-- =========================================================

-- TEST 1: DUPLICATE PRIMARY KEY
-- Expected: Duplicate entry error

-- INSERT INTO Rider
-- (RiderID, FirstName, LastName, Phone)
-- VALUES (1,'Test','User','9000000000');


-- TEST 2: DUPLICATE UNIQUE PLATE NUMBER
-- Expected: Duplicate entry error

-- INSERT INTO Vehicle (PlateNumber, Model)
-- VALUES ('TN01AB1001','Honda City');


-- TEST 3: INVALID CHECK CONSTRAINT
-- Expected: CHECK constraint violation

-- INSERT INTO Rating (TripID, Stars, Comment)
-- VALUES (1,6,'Invalid rating');


-- TEST 4: INVALID FOREIGN KEY
-- Expected: Foreign key constraint violation

-- INSERT INTO LocationPing
-- (DriverID, Latitude, Longitude, RecordedAt)
-- VALUES (999,13.082700,80.270700,NOW(6));


-- =========================================================
-- END OF RIDESYNC SPRINT 1
-- =========================================================
