
USE academic_erp;
show tables;

select * from bills;
select * from student_bills;
select * from student_payments;
select * from students;

INSERT INTO students (roll_number, first_name, last_name, email, password, photograph_path, cgpa, total_credits, graduation_year, domain_id)
VALUES
  ('MT2024024', 'Anuj', 'Chaudhary', 'anuj.chaudhary@example.com', '$2a$10$anujpasswordhashplaceholder', '/images/anuj.jpg', 8.20, 120, 2026, 1),
  ('MT2024025', 'Riya', 'Singh', 'riya.singh@example.com', '$2a$10$riyapasswordhash', '/images/riya.jpg', 9.10, 130, 2026, 1),
  ('MT2024026', 'Karan', 'Verma', 'karan.verma@example.com', '$2a$10$karanpasswordhash', '/images/karan.jpg', 7.50, 110, 2027, 2),
  ('MT2024027', 'Sneha', 'Patel', 'sneha.patel@example.com', '$2a$10$snehapasswordhash', '/images/sneha.jpg', 8.75, 125, 2026, 2),
  ('MT2024028', 'Vikram', 'Sharma', 'vikram.sharma@example.com', '$2a$10$vikrampasswordhash', '/images/vikram.jpg', 7.90, 118, 2027, 3);


INSERT INTO bills (description, amount, bill_date, deadline)
VALUES
  ('Tuition Fee Semester 1 - Standard', 50000.00, '2025-08-31', '2025-09-15'),   -- id = 1
  ('Tuition Fee Semester 2 - Standard', 52000.00, '2026-02-28', '2026-03-15'),   -- id = 2
  ('Hostel Fee Semester 1 - Standard', 15000.00, '2025-09-05', '2025-09-20'),     -- id = 3
  ('Library Fine (standard)', 200.00, NULL, NULL),                               -- id = 4
  ('Annual Sports Fee - Standard', 1200.00, '2025-10-31', '2025-11-10'),         -- id = 5
  ('Tuition Fee (Karan - scholarship)', 30000.00, '2025-08-31', '2025-09-15'),   -- id = 6
  ('Tuition Fee (Vikram - special)', 52000.00, '2025-08-31', '2025-09-15'),      -- id = 7
  ('Sports Fee (reduced)', 600.00, '2025-10-31', '2025-11-10');                  -- id = 8


INSERT INTO student_bills (student_id, bill_id) VALUES

  (1, 1),
  (1, 3),


  (2, 1),
  (2, 5),
  (2, 4),


  (3, 6),
  (3, 3),


  (4, 2),


  (5, 7),
  (5, 4),
  (5, 8);


INSERT INTO student_payments (student_id, description, amount, payment_date, bill_id)
VALUES
  (1, '1st instalment tuition', 25000.00, '2025-07-01 10:15:00', 1),
  (1, '2nd instalment tuition', 25000.00, '2025-07-20 14:30:00', 1),
  (1, 'partial hostel payment', 5000.00, '2025-09-01 11:00:00', 3);

INSERT INTO student_payments (student_id, description, amount, payment_date, bill_id)
VALUES
  (2, 'tuition full payment', 50000.00, '2025-07-05 09:00:00', 1),
  (2, 'sports half payment', 600.00, '2025-10-10 12:00:00', 5),
  (2, 'library fine paid', 100.00, '2025-08-12 16:00:00', 4);


INSERT INTO student_payments (student_id, description, amount, payment_date, bill_id)
VALUES
  (3, 'partial tuition', 15000.00, '2025-07-15 13:00:00', 6);


INSERT INTO student_payments (student_id, description, amount, payment_date, bill_id)
VALUES
  (5, 'partial tuition', 20000.00, '2025-07-18 15:20:00', 7),
  (5, 'library fine paid', 200.00, '2025-08-05 10:10:00', 4),
  (5, 'sports half payment', 300.00, '2025-10-12 14:45:00', 8);
  
 INSERT INTO student_bills (student_id, bill_id)
VALUES
  (6, 1),  -- Tuition Fee Semester 1 (bill id 1)
  (6, 3),  -- Hostel Fee (bill id 3)
  (6, 4),  -- Library Fine (bill id 4)
  (6, 5);  -- Annual Sports Fee (bill id 5)
  
 