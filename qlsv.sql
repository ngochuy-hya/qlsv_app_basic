-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Jun 12, 2025 at 04:35 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.0.30

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `qlsv`
--

-- --------------------------------------------------------

--
-- Table structure for table `admin_user`
--

CREATE TABLE `admin_user` (
  `id` int(11) NOT NULL,
  `username` varchar(255) NOT NULL,
  `password` varchar(255) NOT NULL,
  `full_name` varchar(255) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `avatar_url` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `admin_user`
--

INSERT INTO `admin_user` (`id`, `username`, `password`, `full_name`, `email`, `avatar_url`) VALUES
(1, 'admin01', '123', 'Nguyễn Văn A', '22110356@student.hcmute.edu.vn', 'https://res.cloudinary.com/di7fmdhw6/image/upload/v1734880063/avatars/qdvn2p9sknidefvcvt6i.jpg'),
(2, 'admin02', '2', 'Trần Thị B', 'admin02@example.com', 'https://example.com/avatar/admin02.png');

-- --------------------------------------------------------

--
-- Table structure for table `class`
--

CREATE TABLE `class` (
  `id` int(11) NOT NULL,
  `name` varchar(255) DEFAULT NULL,
  `training_program_id` int(11) DEFAULT NULL,
  `teacher_id` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `class`
--

INSERT INTO `class` (`id`, `name`, `training_program_id`, `teacher_id`) VALUES
(1, 'Lớp KNS-01', 1, 1),
(2, 'Lớp JAVA-01', 2, 1),
(5, 'Lớp Java 01', 1, 1),
(6, 'Lớp Web 01', 2, 2),
(7, 'Lớp Java 01', 1, 1),
(8, 'Lớp Web 01', 2, 2);

-- --------------------------------------------------------

--
-- Table structure for table `password_reset_token`
--

CREATE TABLE `password_reset_token` (
  `id` int(11) NOT NULL,
  `email` varchar(255) DEFAULT NULL,
  `token` varchar(255) DEFAULT NULL,
  `expiry` datetime NOT NULL,
  `created_at` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `password_reset_token`
--

INSERT INTO `password_reset_token` (`id`, `email`, `token`, `expiry`, `created_at`) VALUES
(1, 'admin01@example.com', '238874', '2025-06-09 11:07:38', '2025-06-09 10:57:38'),
(2, 'admin01@example.com', '847238', '2025-06-09 11:11:06', '2025-06-09 11:01:06'),
(3, 'admin01@example.com', '865304', '2025-06-09 11:14:58', '2025-06-09 11:04:58');

-- --------------------------------------------------------

--
-- Table structure for table `schedule`
--

CREATE TABLE `schedule` (
  `id` int(11) NOT NULL,
  `start_date` date NOT NULL,
  `lesson_plan` varchar(255) DEFAULT NULL,
  `training_program_id` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `schedule`
--

INSERT INTO `schedule` (`id`, `start_date`, `lesson_plan`, `training_program_id`) VALUES
(1, '2025-09-01', 'Học các kỹ năng mềm', 1),
(2, '2025-08-01', 'Học Java cơ bản, OOP, Spring Boot.', 2);

-- --------------------------------------------------------

--
-- Table structure for table `student`
--

CREATE TABLE `student` (
  `id` int(11) NOT NULL,
  `student_code` varchar(255) DEFAULT NULL,
  `full_name` varchar(255) DEFAULT NULL,
  `dob` date DEFAULT NULL,
  `address` varchar(255) DEFAULT NULL,
  `class_id` int(11) DEFAULT NULL,
  `image` varchar(255) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `student`
--

INSERT INTO `student` (`id`, `student_code`, `full_name`, `dob`, `address`, `class_id`, `image`, `email`) VALUES
(1, 'SV001', 'Phạm Minh Tuấn', '2002-04-12', 'Hà Nội', 1, 'https://res.cloudinary.com/di7fmdhw6/image/upload/v1734880063/avatars/qdvn2p9sknidefvcvt6i.jpg', 'mm@gmail.com'),
(2, 'SV002', 'Lê Thị Hằng', '2001-09-25', 'TP. Hồ Chí Minh', 2, 'https://res.cloudinary.com/di7fmdhw6/image/upload/v1734880063/avatars/qdvn2p9sknidefvcvt6i.jpg', 'aa@gmail.com'),
(7, 'SV2001', 'Nguyễn Thị Mây', '2002-01-15', 'Bình Định', 5, 'https://res.cloudinary.com/di7fmdhw6/image/upload/v1734880063/avatars/qdvn2p9sknidefvcvt6i.jpg', 'maynt@example.com'),
(8, 'SV2002', 'Lê Văn Hòa', '2001-02-20', 'Quảng Nam', 6, 'https://res.cloudinary.com/di7fmdhw6/image/upload/v1734880063/avatars/qdvn2p9sknidefvcvt6i.jpg', 'hoalv@example.com'),
(9, 'SV2003', 'Phạm Văn Kha', '2003-03-10', 'Phú Yên', 7, 'https://res.cloudinary.com/di7fmdhw6/image/upload/v1734880063/avatars/qdvn2p9sknidefvcvt6i.jpg', 'khapv@example.com'),
(10, 'SV2004', 'Trịnh Thị Thu', '2002-05-05', 'Gia Lai', NULL, 'https://res.cloudinary.com/di7fmdhw6/image/upload/v1734880063/avatars/qdvn2p9sknidefvcvt6i.jpg', 'thutt@example.com'),
(1001, 'STU2025001', 'Võ Anh Tú', '2003-02-12', 'Biên Hòa', 8, 'https://res.cloudinary.com/di7fmdhw6/image/upload/v1734880063/avatars/qdvn2p9sknidefvcvt6i.jpg', 'tuvq@qlsv.edu.vn'),
(1002, 'STU2025002', 'Đặng Mỹ Duyên', '2002-09-05', 'Cần Thơ', NULL, 'https://res.cloudinary.com/di7fmdhw6/image/upload/v1734880063/avatars/qdvn2p9sknidefvcvt6i.jpg', 'duyenmd@qlsv.edu.vn');

-- --------------------------------------------------------

--
-- Table structure for table `teacher`
--

CREATE TABLE `teacher` (
  `id` int(11) NOT NULL,
  `full_name` varchar(255) DEFAULT NULL,
  `specialization` varchar(255) DEFAULT NULL,
  `phone` varchar(255) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `image` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `teacher`
--

INSERT INTO `teacher` (`id`, `full_name`, `specialization`, `phone`, `email`, `image`) VALUES
(1, 'ThS. Lê Văn Cường', 'Kỹ năng mềm', '0912345678', 'cuong.le@example.com', 'https://res.cloudinary.com/di7fmdhw6/image/upload/v1734880063/avatars/qdvn2p9sknidefvcvt6i.jpg'),
(2, 'ThS. Nguyễn Thị Mai', 'Lập trình Java', '0987654321', 'mai.nguyen@example.com', 'https://res.cloudinary.com/di7fmdhw6/image/upload/v1734880063/avatars/qdvn2p9sknidefvcvt6i.jpg'),
(7, 'Nguyễn Văn Hùng', 'Toán học', NULL, 'hunggv@example.com', 'https://res.cloudinary.com/di7fmdhw6/image/upload/v1734880063/avatars/qdvn2p9sknidefvcvt6i.jpg'),
(8, 'Trần Thị Lan', 'Vật lý', NULL, 'lantr@example.com', 'https://res.cloudinary.com/di7fmdhw6/image/upload/v1734880063/avatars/qdvn2p9sknidefvcvt6i.jpg'),
(9, 'Lê Văn Long', 'Hóa học', NULL, 'longlv@example.com', 'https://res.cloudinary.com/di7fmdhw6/image/upload/v1734880063/avatars/qdvn2p9sknidefvcvt6i.jpg'),
(10, 'Nguyễn Văn Hùng', 'Toán học', NULL, 'hunggv@example.com', 'https://res.cloudinary.com/di7fmdhw6/image/upload/v1734880063/avatars/qdvn2p9sknidefvcvt6i.jpg'),
(11, 'Trần Thị Lan', 'Vật lý', NULL, 'lantr@example.com', 'https://res.cloudinary.com/di7fmdhw6/image/upload/v1734880063/avatars/qdvn2p9sknidefvcvt6i.jpg'),
(12, 'Lê Văn Long', 'Hóa học', NULL, 'longlv@example.com', 'https://res.cloudinary.com/di7fmdhw6/image/upload/v1734880063/avatars/qdvn2p9sknidefvcvt6i.jpg'),
(1001, 'Hoàng Minh Huy', NULL, NULL, 'huyhm@qlsv.edu.vn', 'https://res.cloudinary.com/di7fmdhw6/image/upload/v1734880063/avatars/qdvn2p9sknidefvcvt6i.jpg'),
(1002, 'Lê Thị Ngọc', NULL, NULL, 'ngoclt@qlsv.edu.vn', 'https://res.cloudinary.com/di7fmdhw6/image/upload/v1734880063/avatars/qdvn2p9sknidefvcvt6i.jpg');

-- --------------------------------------------------------

--
-- Table structure for table `training_program`
--

CREATE TABLE `training_program` (
  `id` int(11) NOT NULL,
  `name` varchar(255) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `duration` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `training_program`
--

INSERT INTO `training_program` (`id`, `name`, `description`, `duration`) VALUES
(1, 'Kỹ năng mềm', 'Chương trình giúp nâng cao kỹ năng giao tiếp, làm việc nhóm...', '1 tháng'),
(2, 'Lập trình Jav', 'Chương trình học cơ bản đến nâng cao về Java và Spring Boot.', '2 tháng'),
(5, 'Lập trình Java cơ bản', 'Khóa học nhập môn lập trình Java', '3 tháng'),
(6, 'Thiết kế Web', 'Khóa học xây dựng website với HTML, CSS, JS', '2 tháng'),
(7, 'Lập trình Java cơ bản', 'Khóa học nhập môn lập trình Java', '3 tháng'),
(8, 'Thiết kế Web', 'Khóa học xây dựng website với HTML, CSS, JS', '2 tháng');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `admin_user`
--
ALTER TABLE `admin_user`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`);

--
-- Indexes for table `class`
--
ALTER TABLE `class`
  ADD PRIMARY KEY (`id`),
  ADD KEY `training_program_id` (`training_program_id`),
  ADD KEY `teacher_id` (`teacher_id`);

--
-- Indexes for table `password_reset_token`
--
ALTER TABLE `password_reset_token`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `schedule`
--
ALTER TABLE `schedule`
  ADD PRIMARY KEY (`id`),
  ADD KEY `training_program_id` (`training_program_id`);

--
-- Indexes for table `student`
--
ALTER TABLE `student`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `student_code` (`student_code`),
  ADD KEY `class_id` (`class_id`);

--
-- Indexes for table `teacher`
--
ALTER TABLE `teacher`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `training_program`
--
ALTER TABLE `training_program`
  ADD PRIMARY KEY (`id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `admin_user`
--
ALTER TABLE `admin_user`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `class`
--
ALTER TABLE `class`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=1003;

--
-- AUTO_INCREMENT for table `password_reset_token`
--
ALTER TABLE `password_reset_token`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `schedule`
--
ALTER TABLE `schedule`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `student`
--
ALTER TABLE `student`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=1004;

--
-- AUTO_INCREMENT for table `teacher`
--
ALTER TABLE `teacher`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=1003;

--
-- AUTO_INCREMENT for table `training_program`
--
ALTER TABLE `training_program`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=1003;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `class`
--
ALTER TABLE `class`
  ADD CONSTRAINT `class_ibfk_1` FOREIGN KEY (`training_program_id`) REFERENCES `training_program` (`id`) ON DELETE SET NULL,
  ADD CONSTRAINT `class_ibfk_2` FOREIGN KEY (`teacher_id`) REFERENCES `teacher` (`id`) ON DELETE SET NULL;

--
-- Constraints for table `schedule`
--
ALTER TABLE `schedule`
  ADD CONSTRAINT `schedule_ibfk_1` FOREIGN KEY (`training_program_id`) REFERENCES `training_program` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `student`
--
ALTER TABLE `student`
  ADD CONSTRAINT `student_ibfk_1` FOREIGN KEY (`class_id`) REFERENCES `class` (`id`) ON DELETE SET NULL;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
