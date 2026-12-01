-- MySQL dump 10.13  Distrib 8.0.46, for macos15 (arm64)
--
-- Host: 127.0.0.1    Database: trip_manager
-- ------------------------------------------------------
-- Server version	26.7.0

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
SET @MYSQLDUMP_TEMP_LOG_BIN = @@SESSION.SQL_LOG_BIN;
SET @@SESSION.SQL_LOG_BIN= 0;

-- SET @@GLOBAL.GTID_PURGED=/*!80000 '+'*/ '905b4ce0-c5f1-11f1-8b79-696eee611853:1-128';
CREATE DATABASE IF NOT EXISTS trip_manager;
USE trip_manager;
--
-- Table structure for table `expense`
--

DROP TABLE IF EXISTS `expense`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `expense` (
  `expense_id` int NOT NULL AUTO_INCREMENT,
  `trip_id` int NOT NULL,
  `expense_type_id` int NOT NULL,
  `deadline` date DEFAULT NULL,
  `amount` decimal(10,2) NOT NULL,
  `tax` decimal(10,2) DEFAULT '0.00',
  PRIMARY KEY (`expense_id`),
  KEY `trip_id` (`trip_id`),
  KEY `expense_type_id` (`expense_type_id`),
  CONSTRAINT `expense_ibfk_1` FOREIGN KEY (`trip_id`) REFERENCES `trip` (`trip_id`) ON DELETE CASCADE,
  CONSTRAINT `expense_ibfk_2` FOREIGN KEY (`expense_type_id`) REFERENCES `expense_ref` (`expense_type_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `expense` WRITE;
/*!40000 ALTER TABLE `expense` DISABLE KEYS */;
INSERT INTO `expense` VALUES (1,1,1,'2026-12-01',8500.00,1020.00),(2,1,2,'2026-12-10',12000.00,1440.00),(3,1,3,'2026-12-22',1200.00,144.00);
/*!40000 ALTER TABLE `expense` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `expense_ref`
--

DROP TABLE IF EXISTS `expense_ref`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `expense_ref` (
  `expense_type_id` int NOT NULL AUTO_INCREMENT,
  `expense_name` varchar(45) NOT NULL,
  `category` varchar(45) NOT NULL,
  `default_cost` decimal(10,2) DEFAULT NULL,
  `description` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`expense_type_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `expense_ref` WRITE;
/*!40000 ALTER TABLE `expense_ref` DISABLE KEYS */;
INSERT INTO `expense_ref` VALUES (1,'Round-trip flight','Transport',8500.00,'Manila to Cebu and back'),(2,'Resort stay','Accommodation',12000.00,'3 nights, double room'),(3,'Lechon lunch','Food',1200.00,'Group meal');
/*!40000 ALTER TABLE `expense_ref` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `itinerary`
--

DROP TABLE IF EXISTS `itinerary`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `itinerary` (
  `itinerary_id` int NOT NULL AUTO_INCREMENT,
  `trip_id` int NOT NULL,
  `day` int NOT NULL,
  `start_time` time DEFAULT NULL,
  `end_time` time DEFAULT NULL,
  `activity_name` varchar(45) NOT NULL,
  `activity_type` varchar(45) DEFAULT NULL,
  `location` varchar(45) DEFAULT NULL,
  `cost` decimal(10,2) DEFAULT NULL,
  `description` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`itinerary_id`),
  KEY `trip_id` (`trip_id`),
  CONSTRAINT `itinerary_ibfk_1` FOREIGN KEY (`trip_id`) REFERENCES `trip` (`trip_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `itinerary` WRITE;
/*!40000 ALTER TABLE `itinerary` DISABLE KEYS */;
INSERT INTO `itinerary` VALUES (1,1,1,'09:00:00','11:00:00','Airport transfer','Transport','Mactan-Cebu Airport',800.00,'Van from airport to resort'),(2,1,1,'14:00:00','17:00:00','Magellan\'s Cross tour','Sightseeing','Cebu City',500.00,'Walking tour of downtown landmarks'),(3,1,2,'06:00:00','12:00:00','Oslob whale shark watching','Adventure','Oslob',3500.00,'Early morning boat trip'),(4,1,3,'12:00:00','14:00:00','Lechon lunch','Food','Carcar',1200.00,'Famous Cebu lechon');
/*!40000 ALTER TABLE `itinerary` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `traveler`
--

DROP TABLE IF EXISTS `traveler`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `traveler` (
  `traveler_id` int NOT NULL AUTO_INCREMENT,
  `first_name` varchar(100) NOT NULL,
  `last_name` varchar(100) NOT NULL,
  `contact_number` varchar(15) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `emergency_contact_number` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`traveler_id`),
  UNIQUE KEY `email_UNIQUE` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `traveler` WRITE;
/*!40000 ALTER TABLE `traveler` DISABLE KEYS */;
INSERT INTO `traveler` VALUES (1,'john','doe','0123456789','email@email.com','0987654321'),(2,'john','porkchop','0123456789','email2@email.com','0987654321'),(5,'john','porkchop','0123456789','email3@email.com','0987654321'),(7,'John','Porkchop','0123456789','johnporkchop@email.com','0987654321');
/*!40000 ALTER TABLE `traveler` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `trip`
--

DROP TABLE IF EXISTS `trip`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `trip` (
  `trip_id` int NOT NULL AUTO_INCREMENT,
  `title` varchar(45) NOT NULL,
  `destination` varchar(45) NOT NULL,
  `start_date` date NOT NULL,
  `end_date` date NOT NULL,
  `accommodation` varchar(45) DEFAULT NULL,
  `num_of_pax` int NOT NULL,
  PRIMARY KEY (`trip_id`),
  CONSTRAINT `trip_chk_1` CHECK ((`end_date` >= `start_date`)),
  CONSTRAINT `trip_chk_2` CHECK ((`num_of_pax` > 0))
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `trip` WRITE;
/*!40000 ALTER TABLE `trip` DISABLE KEYS */;
INSERT INTO `trip` VALUES (1,'Cebu Getaway','Cebu','2026-12-20','2026-12-23','Seaside Resort, Mactan',2);
/*!40000 ALTER TABLE `trip` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `trip_has_traveler`
--

DROP TABLE IF EXISTS `trip_has_traveler`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `trip_has_traveler` (
  `trip_trip_id` int NOT NULL,
  `traveler_traveler_id` int NOT NULL,
  PRIMARY KEY (`trip_trip_id`,`traveler_traveler_id`),
  KEY `idx_trip_has_traveler_traveler_id` (`traveler_traveler_id`),
  CONSTRAINT `trip_has_traveler_ibfk_1` FOREIGN KEY (`trip_trip_id`) REFERENCES `trip` (`trip_id`) ON DELETE CASCADE,
  CONSTRAINT `trip_has_traveler_ibfk_2` FOREIGN KEY (`traveler_traveler_id`) REFERENCES `traveler` (`traveler_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `trip_has_traveler` WRITE;
/*!40000 ALTER TABLE `trip_has_traveler` DISABLE KEYS */;
INSERT INTO `trip_has_traveler` VALUES (1,7);
/*!40000 ALTER TABLE `trip_has_traveler` ENABLE KEYS */;
UNLOCK TABLES;

SET @@SESSION.SQL_LOG_BIN = @MYSQLDUMP_TEMP_LOG_BIN;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-29 22:18:06