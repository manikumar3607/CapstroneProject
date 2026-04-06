-- MySQL dump 10.13  Distrib 8.0.44, for Win64 (x86_64)
--
-- Host: localhost    Database: aerodb
-- ------------------------------------------------------
-- Server version	8.0.44

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `aerospace_assets`
--

DROP TABLE IF EXISTS `aerospace_assets`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `aerospace_assets` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `estimated_value` double DEFAULT NULL,
  `manufacturer` varchar(255) NOT NULL,
  `manufacturing_year` int DEFAULT NULL,
  `model` varchar(255) NOT NULL,
  `serial_number` varchar(255) NOT NULL,
  `customer_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKjiegbbv15ylb52joklmvqg4tk` (`customer_id`),
  CONSTRAINT `FKjiegbbv15ylb52joklmvqg4tk` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `claims`
--

DROP TABLE IF EXISTS `claims`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `claims` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `approved_payout_amount` double DEFAULT NULL,
  `claim_amount` double NOT NULL,
  `document_original_name` varchar(255) DEFAULT NULL,
  `document_path` varchar(255) DEFAULT NULL,
  `incident_description` varchar(2000) DEFAULT NULL,
  `status` enum('PENDING_ASSIGNMENT','UNDER_REVIEW','APPROVED','REJECTED') NOT NULL,
  `submission_date` datetime(6) DEFAULT NULL,
  `assigned_claims_officer_id` bigint DEFAULT NULL,
  `policy_id` bigint NOT NULL,
  `reviewed_by_user_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKavwvgsjvlfq46ms67aknwi01s` (`assigned_claims_officer_id`),
  KEY `FKm0w2xffwe13pmkusoxnxuim7j` (`policy_id`),
  KEY `FK25utuertxkxn8723xjs9xpwl3` (`reviewed_by_user_id`),
  CONSTRAINT `FK25utuertxkxn8723xjs9xpwl3` FOREIGN KEY (`reviewed_by_user_id`) REFERENCES `users` (`id`),
  CONSTRAINT `FKavwvgsjvlfq46ms67aknwi01s` FOREIGN KEY (`assigned_claims_officer_id`) REFERENCES `users` (`id`),
  CONSTRAINT `FKm0w2xffwe13pmkusoxnxuim7j` FOREIGN KEY (`policy_id`) REFERENCES `policies` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `customers`
--

DROP TABLE IF EXISTS `customers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `customers` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `company_name` varchar(255) NOT NULL,
  `contact_email` varchar(255) NOT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_euat1oase6eqv195jvb71a93s` (`user_id`),
  CONSTRAINT `FKrh1g1a20omjmn6kurd35o3eit` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notifications`
--

DROP TABLE IF EXISTS `notifications`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notifications` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `is_read` bit(1) NOT NULL,
  `message` varchar(255) NOT NULL,
  `type` varchar(255) NOT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK9y21adhxn0ayjhfocscqox7bh` (`user_id`),
  CONSTRAINT `FK9y21adhxn0ayjhfocscqox7bh` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `policies`
--

DROP TABLE IF EXISTS `policies`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `policies` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `expiry_date` datetime(6) DEFAULT NULL,
  `is_paid` bit(1) DEFAULT NULL,
  `last_renewal_date` datetime(6) DEFAULT NULL,
  `payment_frequency` enum('MONTHLY','ANNUAL') DEFAULT NULL,
  `premium` double DEFAULT NULL,
  `risk_score` double DEFAULT NULL,
  `start_date` datetime(6) DEFAULT NULL,
  `status` enum('PENDING_ASSIGNMENT','UNDER_REVIEW','APPROVED','ACTIVE','REJECTED','EXPIRED') NOT NULL,
  `total_paid_out` double DEFAULT NULL,
  `total_paid_premiums` double DEFAULT NULL,
  `aerospace_asset_id` bigint NOT NULL,
  `approved_by_user_id` bigint DEFAULT NULL,
  `assigned_underwriter_id` bigint DEFAULT NULL,
  `policy_product_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK80c1n6bim7yhdcqwdckjo233a` (`aerospace_asset_id`),
  KEY `FK3fbegp4f78ngnd6fddpdya39v` (`approved_by_user_id`),
  KEY `FK543wor4k6insr4qt54am2fuag` (`assigned_underwriter_id`),
  KEY `FKcb7a8u904ma9vn8jru3wq0l8t` (`policy_product_id`),
  CONSTRAINT `FK3fbegp4f78ngnd6fddpdya39v` FOREIGN KEY (`approved_by_user_id`) REFERENCES `users` (`id`),
  CONSTRAINT `FK543wor4k6insr4qt54am2fuag` FOREIGN KEY (`assigned_underwriter_id`) REFERENCES `users` (`id`),
  CONSTRAINT `FK80c1n6bim7yhdcqwdckjo233a` FOREIGN KEY (`aerospace_asset_id`) REFERENCES `aerospace_assets` (`id`),
  CONSTRAINT `FKcb7a8u904ma9vn8jru3wq0l8t` FOREIGN KEY (`policy_product_id`) REFERENCES `policy_products` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `policy_products`
--

DROP TABLE IF EXISTS `policy_products`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `policy_products` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `aggregate_limit` double DEFAULT NULL,
  `base_rate` double NOT NULL,
  `deductible_amount` double DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `duration_in_months` int DEFAULT NULL,
  `max_coverage_amount` double DEFAULT NULL,
  `min_claim_interval_days` int DEFAULT NULL,
  `name` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_9x2vaixdmyyjqptdp96qj8k5q` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `reinsurances`
--

DROP TABLE IF EXISTS `reinsurances`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `reinsurances` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `reinsurer_name` varchar(255) NOT NULL,
  `share_percentage` double NOT NULL,
  `policy_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_itkj3pycjtmjj3x7o8ph4vydk` (`policy_id`),
  CONSTRAINT `FKdfst8uyyq7kj7axej4cik5pub` FOREIGN KEY (`policy_id`) REFERENCES `policies` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `password` varchar(255) NOT NULL,
  `role` enum('ADMIN','CUSTOMER','UNDERWRITER','CLAIMS_OFFICER') NOT NULL,
  `username` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_r43af9ap4edm43mmtq01oddj6` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-03-17 15:20:28
