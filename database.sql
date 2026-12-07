CREATE TABLE users (
  user_id INT AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(100) NOT NULL,
  username VARCHAR(50) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  role ENUM('staff_requester','print_operator') NOT NULL
);

CREATE TABLE print_requests (
  request_id INT AUTO_INCREMENT PRIMARY KEY,
  requester_id INT NOT NULL,
  document_title VARCHAR(255) NOT NULL,
  page_count INT NOT NULL,
  copies INT NOT NULL,
  print_mode ENUM('black_and_white','colour') NOT NULL,
  file_path VARCHAR(255) NOT NULL,
  status ENUM('pending','in_progress','ready') NOT NULL DEFAULT 'pending',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  deleted_at DATETIME NULL,
  CONSTRAINT fk_requester FOREIGN KEY (requester_id) REFERENCES users(user_id) ON DELETE RESTRICT
);

-- Bcrypt hashes; passwords are Requester@123 and Operator@123 respectively.
INSERT INTO users (full_name, username, password_hash, role) VALUES
('Staff Requester', 'requester1', '$2y$10$7ra9S2QRb1vdsIAUDtPUV.ljWWt8nANLDXtgxN/eNNiXD8Xtp9Ff6', 'staff_requester'),
('Print Operator', 'operator1', '$2y$10$jovMEjS2mNkFCh.6bq5jj.YoBu9F4A0VhTu9m29iqjE2wkMsCls2i', 'print_operator');
