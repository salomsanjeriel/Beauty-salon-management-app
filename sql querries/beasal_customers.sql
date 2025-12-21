-- MySQL dump 10.13  Distrib 8.0.43, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: beasal
-- ------------------------------------------------------
-- Server version	8.0.43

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
-- Table structure for table `customers`
--

DROP TABLE IF EXISTS `customers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `customers` (
  `cus_id` int NOT NULL AUTO_INCREMENT,
  `cus_fName` varchar(20) NOT NULL,
  `cus_lName` varchar(20) NOT NULL,
  `cus_email` varchar(100) NOT NULL,
  `cus_password` varchar(100) NOT NULL DEFAULT '1234',
  PRIMARY KEY (`cus_id`),
  UNIQUE KEY `uq_customers_email` (`cus_email`),
  UNIQUE KEY `cus_email` (`cus_email`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `customers`
--

LOCK TABLES `customers` WRITE;
/*!40000 ALTER TABLE `customers` DISABLE KEYS */;
INSERT INTO `customers` VALUES (1,'Luna','White','test@email.com','1234'),(2,'John','Perera','John@email.com','1234'),(3,'Kamal','Silva','kamal@example.com','1234'),(4,'Emma','Johnson','emma.j@luxe.com','1234'),(5,'Olivia','Brown','olivia.b@luxe.com','1234'),(6,'Isabella','Davis','isabella.d@luxe.com','1234'),(7,'Sophia','Wilson','sophia.w@luxe.com','1234'),(8,'Mia','Anderson','mia.a@luxe.com','1234'),(9,'Charlotte','Taylor','charlotte.t@luxe.com','1234'),(10,'Amelia','Thomas','amelia.t@luxe.com','1234'),(11,'Evelyn','Moore','evelyn.m@luxe.com','1234'),(12,'Ava','Martin','ava.m@luxe.com','1234'),(15,'Kanthaiya','','Kanthan@email.com','1234'),(16,'Davis','Bernard','david@email.com','2004');
/*!40000 ALTER TABLE `customers` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-12-15 22:36:06
