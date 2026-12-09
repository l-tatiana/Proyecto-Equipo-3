-- ============================================================================
-- Infinity Gym (InfinityGymPOO) - Dump SQL Final Completo
-- Incluye: Esquema (23 tablas), Datos Actuales y Todos los Procedimientos Almacenados
-- Compatible con MySQL 8.0+ (Workbench y CLI, sin restricciones de DEFINER)
-- ============================================================================

-- MySQL dump 10.13  Distrib 8.4.13, for Linux (x86_64)
--
-- Host: localhost    Database: proyecto_gimnasio_bd
-- ------------------------------------------------------
-- Server version	8.4.13

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `proyecto_gimnasio_bd`
--

/*!40000 DROP DATABASE IF EXISTS `proyecto_gimnasio_bd`*/;

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `proyecto_gimnasio_bd` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `proyecto_gimnasio_bd`;

--
-- Table structure for table `acceso`
--

DROP TABLE IF EXISTS `acceso`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `acceso` (
  `id_acceso` int NOT NULL AUTO_INCREMENT,
  `acceso_fecha_hora` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `acceso_resultado` varchar(15) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `acceso_motivo` varchar(45) CHARACTER SET latin1 COLLATE latin1_spanish_ci DEFAULT NULL,
  `id_socio` int NOT NULL,
  PRIMARY KEY (`id_acceso`),
  KEY `fk_acceso_socio1_idx` (`id_socio`),
  CONSTRAINT `fk_acceso_socio1` FOREIGN KEY (`id_socio`) REFERENCES `socio` (`id_socio`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `acceso`
--

LOCK TABLES `acceso` WRITE;
/*!40000 ALTER TABLE `acceso` DISABLE KEYS */;
INSERT INTO `acceso` VALUES (1,'2026-12-06 12:48:47','Permitido','Membresía vigente',1),(2,'2026-12-06 12:23:47','Denegado','Membresía vencida o inexistente',2),(3,'2026-12-06 11:58:47','Permitido','Membresía vigente',3),(4,'2026-12-06 15:17:13','Denegado','Membresía vencida o inexistente',6),(5,'2026-12-06 17:39:30','Permitido','Membresía vigente',5);
/*!40000 ALTER TABLE `acceso` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bitacora_auditoria`
--

DROP TABLE IF EXISTS `bitacora_auditoria`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bitacora_auditoria` (
  `id_bitacora_auditoria` int NOT NULL AUTO_INCREMENT,
  `bitacora_auditoria_tabla_afectada` varchar(50) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `bitacora_auditoria_accion` varchar(45) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `bitacora_auditoria_descripcion` varchar(200) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `bitacora_auditoria_fecha_hora` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `id_usuario` int NOT NULL,
  PRIMARY KEY (`id_bitacora_auditoria`),
  KEY `fk_bitacora_auditoria_usuario1_idx` (`id_usuario`),
  CONSTRAINT `fk_bitacora_auditoria_usuario1` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`)
) ENGINE=InnoDB AUTO_INCREMENT=117 DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bitacora_auditoria`
--

LOCK TABLES `bitacora_auditoria` WRITE;
/*!40000 ALTER TABLE `bitacora_auditoria` DISABLE KEYS */;
INSERT INTO `bitacora_auditoria` VALUES (1,'usuario','LOGIN','Inicio de sesión exitoso de admin','2026-12-06 12:53:11',1),(2,'usuario','LOGIN','Inicio de sesión exitoso de admin','2026-12-06 12:59:15',1),(3,'horario_clase','INSERT','Horario #1 creado (3)','2026-12-06 13:01:47',1),(4,'empleado','INSERT','Nuevo empleado #3: Lizzy Avila','2026-12-06 13:03:13',1),(5,'persona','UPDATE_FOTO','Foto actualizada para identidad 0601200700851','2026-12-06 13:03:53',1),(6,'usuario','LOGOUT','Cierre de sesión de admin','2026-12-06 13:05:11',1),(7,'usuario','LOGIN','Inicio de sesión exitoso de Recepcion','2026-12-06 13:05:25',2),(8,'usuario','LOGOUT','Cierre de sesión de Recepcion','2026-12-06 13:06:00',2),(9,'usuario','LOGIN','Inicio de sesión exitoso de Recepcion','2026-12-06 13:45:30',2),(10,'plan_membresia','INSERT','Plan membresía #3 asignado a socio #3','2026-12-06 13:47:46',2),(11,'usuario','LOGIN','Inicio de sesión exitoso de Recepcion','2026-12-06 13:53:35',2),(12,'socio','INSERT','Nuevo socio #5: Victor Avila','2026-12-06 13:55:07',2),(13,'plan_membresia','INSERT','Plan membresía #4 asignado a socio #5','2026-12-06 13:56:06',2),(14,'plan_membresia','RENOVAR','Renovado plan membresía #4 con tipo #1','2026-12-06 13:56:31',2),(15,'usuario','LOGOUT','Cierre de sesión de Recepcion','2026-12-06 14:20:20',2),(16,'usuario','LOGIN','Inicio de sesión exitoso de Recepcion','2026-12-06 14:21:21',2),(17,'usuario','LOGOUT','Cierre de sesión de Recepcion','2026-12-06 14:23:40',2),(18,'usuario','LOGIN','Inicio de sesión exitoso de admin','2026-12-06 14:24:06',1),(19,'horario_clase','INSERT','Horario #2 creado (5)','2026-12-06 14:25:25',1),(20,'usuario','LOGOUT','Cierre de sesión de admin','2026-12-06 14:26:25',1),(21,'usuario','LOGIN','Inicio de sesión exitoso de Recepcion','2026-12-06 14:30:16',2),(22,'socio','INSERT','Nuevo socio #6: Vilma Dayanni Avila','2026-12-06 14:36:17',2),(23,'plan_membresia','INSERT','Plan membresía #5 asignado a socio #6','2026-12-06 14:38:13',2),(24,'socio','UPDATE','Actualizado socio #6: Vilma Dayanni Avila','2026-12-06 14:39:28',2),(25,'usuario','LOGIN','Inicio de sesión exitoso de Recepcion','2026-12-06 14:50:08',2),(26,'socio','UPDATE','Actualizado socio #6: Vilma Dayanni Avila','2026-12-06 14:52:03',2),(27,'inscripcion_clase','INSERT','Inscripción #1 socio #1 en horario #1','2026-12-06 15:04:22',2),(28,'inscripcion_clase','INSERT','Inscripción #1 socio #1 en horario #1','2026-12-06 15:04:33',2),(29,'inscripcion_clase','INSERT','Inscripción #2 socio #1 en horario #2','2026-12-06 15:04:59',2),(30,'usuario','LOGIN','Inicio de sesión exitoso de Recepcion','2026-12-06 15:07:48',2),(31,'inscripcion_clase','ELIMINADO_LOGICO','Cambio estado inscripcion_clase #2 -> 0','2026-12-06 15:08:04',2),(32,'inscripcion_clase','ELIMINADO_LOGICO','Cambio estado inscripcion_clase #1 -> 0','2026-12-06 15:08:07',2),(33,'inscripcion_clase','INSERT','Inscripción #2 socio #1 en horario #2','2026-12-06 15:08:11',2),(34,'inscripcion_clase','INSERT','Inscripción #1 socio #1 en horario #1','2026-12-06 15:08:19',2),(35,'usuario','LOGIN','Inicio de sesión exitoso de Recepcion','2026-12-06 15:11:35',2),(36,'inscripcion_clase','ELIMINADO_LOGICO','Cambio estado inscripcion_clase #2 -> 0','2026-12-06 15:12:09',2),(37,'inscripcion_clase','INSERT','Inscripción #3 socio #2 en horario #2','2026-12-06 15:12:48',2),(38,'acceso','CHECK_IN','Check-in socio #6 -> Denegado (Membresía vencida o inexistente)','2026-12-06 15:17:13',2),(39,'usuario','LOGOUT','Cierre de sesión de Recepcion','2026-12-06 17:15:01',2),(40,'usuario','LOGIN','Inicio de sesión exitoso de admin','2026-12-06 17:15:12',1),(41,'empleado','INSERT','Nuevo empleado #4: Diana Tejada','2026-12-06 17:17:16',1),(42,'usuario','LOGOUT','Cierre de sesión de admin','2026-12-06 17:17:22',1),(43,'usuario','LOGIN','Inicio de sesión exitoso de vendedor','2026-12-06 17:17:32',3),(44,'producto','INSERT','Producto #4: Fajon','2026-12-06 17:35:26',3),(45,'venta','INSERT','Venta #1 (Producto #4 x5)','2026-12-06 17:36:01',3),(46,'producto','UPDATE','Actualizado producto #3: Guantes Gimnasio Pro','2026-12-06 17:37:35',3),(47,'usuario','LOGOUT','Cierre de sesión de vendedor','2026-12-06 17:38:51',3),(48,'usuario','LOGIN','Inicio de sesión exitoso de Recepcion','2026-12-06 17:39:00',2),(49,'acceso','CHECK_IN','Check-in socio #5 -> Permitido (Membresía vigente)','2026-12-06 17:39:31',2),(50,'venta','INSERT','Venta #2 (Producto #2 x1)','2026-12-06 17:40:17',2),(51,'usuario','LOGOUT','Cierre de sesión de Recepcion','2026-12-06 17:44:09',2),(52,'usuario','LOGIN','Inicio de sesión exitoso de admin','2026-12-06 17:44:16',1),(53,'empleado','UPDATE','Actualizado empleado #2: Diego Ramírez','2026-12-06 17:44:39',1),(54,'usuario','LOGOUT','Cierre de sesión de admin','2026-12-06 17:44:48',1),(55,'usuario','LOGIN','Inicio de sesión exitoso de entrenador','2026-12-06 17:45:01',4),(56,'usuario','LOGOUT','Cierre de sesión de entrenador','2026-12-06 17:45:28',4),(57,'usuario','LOGIN','Inicio de sesión exitoso de admin','2026-12-06 17:46:18',1),(58,'usuario','LOGOUT','Cierre de sesión de admin','2026-12-06 17:46:42',1),(59,'persona','UPDATE_FOTO','Foto actualizada para identidad 0801-1995-00001','2026-12-07 18:04:39',4),(60,'usuario','LOGIN','Inicio de sesión exitoso de admin','2026-12-07 18:20:38',1),(61,'persona','UPDATE_FOTO','Foto actualizada para identidad 0801-1995-00001','2026-12-07 18:20:55',1),(62,'empleado','UPDATE','Actualizado empleado #1: Joshua Amador','2026-12-07 18:20:55',1),(63,'persona','UPDATE_FOTO','Foto actualizada para identidad 0801-1995-00001','2026-12-07 18:22:37',1),(64,'empleado','UPDATE','Actualizado empleado #1: Joshua Amador','2026-12-07 18:22:37',1),(65,'usuario','LOGOUT','Cierre de sesión de admin','2026-12-07 18:22:44',1),(66,'usuario','LOGIN','Inicio de sesión exitoso de admin','2026-12-07 18:36:13',1),(67,'persona','UPDATE_FOTO','Foto actualizada para identidad 0801-1995-00001','2026-12-07 18:37:46',1),(68,'empleado','UPDATE','Actualizado empleado #1: Joshua Amador','2026-12-07 18:37:46',1),(69,'usuario','LOGOUT','Cierre de sesión de admin','2026-12-07 18:37:51',1),(70,'usuario','LOGIN','Inicio de sesión exitoso de mykeross','2026-12-07 18:38:15',1),(71,'usuario','LOGIN','Inicio de sesión exitoso de mykeross','2026-12-07 20:28:31',1),(72,'usuario','LOGIN','Inicio de sesión exitoso de mykeross','2026-12-07 20:35:14',1),(73,'usuario','LOGIN','Inicio de sesión exitoso de mykeross','2026-12-07 20:51:58',1),(74,'pago_membresia','INSERT','Pago #2 por $135.00 (Membresía #3)','2026-12-07 20:58:10',1),(75,'pago_membresia','INSERT','Pago #3 por $55.00 (Membresía #1)','2026-12-07 21:18:26',1),(76,'usuario','LOGIN','Inicio de sesión exitoso de mykeross','2026-12-08 07:40:43',1),(77,'usuario','LOGOUT','Cierre de sesión de mykeross','2026-12-08 07:44:51',1),(78,'usuario','LOGIN','Inicio de sesión exitoso de Recepcion','2026-12-08 07:45:00',2),(79,'usuario','LOGOUT','Cierre de sesión de Recepcion','2026-12-08 07:45:09',2),(80,'usuario','LOGIN','Inicio de sesión exitoso de vendedor','2026-12-08 07:48:29',3),(81,'usuario','LOGOUT','Cierre de sesión de vendedor','2026-12-08 07:49:23',3),(82,'usuario','LOGIN','Inicio de sesión exitoso de entrenador','2026-12-08 07:49:42',4),(83,'usuario','LOGOUT','Cierre de sesión de entrenador','2026-12-08 08:02:05',4),(84,'usuario','LOGIN','Inicio de sesión exitoso de mykeross','2026-12-08 08:02:21',1),(85,'persona','UPDATE_FOTO','Foto actualizada para identidad 0801-1995-00001','2026-12-08 08:02:48',1),(86,'empleado','UPDATE','Actualizado empleado #1: Joshua Amador','2026-12-08 08:02:48',1),(87,'usuario','LOGOUT','Cierre de sesión de mykeross','2026-12-08 08:02:54',1),(88,'usuario','LOGIN','Inicio de sesión exitoso de admin','2026-12-08 08:02:59',1),(89,'usuario','LOGIN','Inicio de sesión exitoso de admin','2026-12-08 08:10:45',1),(90,'usuario','LOGOUT','Cierre de sesión de admin','2026-12-08 08:39:46',1),(91,'usuario','LOGIN','Inicio de sesión exitoso de vendedor','2026-12-08 08:39:54',3),(92,'usuario','LOGOUT','Cierre de sesión de vendedor','2026-12-08 08:41:29',3),(93,'usuario','LOGIN','Inicio de sesión exitoso de Recepcion','2026-12-08 08:41:53',2),(94,'usuario','LOGOUT','Cierre de sesión de Recepcion','2026-12-08 09:26:56',2),(95,'usuario','LOGIN','Inicio de sesión exitoso de admin','2026-12-08 09:27:17',1),(96,'usuario','LOGIN','Inicio de sesión exitoso de admin','2026-12-08 09:40:24',1),(97,'usuario','LOGOUT','Cierre de sesión de admin','2026-12-08 10:06:55',1),(98,'usuario','LOGIN','Inicio de sesión exitoso de admin','2026-12-08 10:07:29',1),(99,'usuario','LOGIN','Inicio de sesión exitoso de admin','2026-12-08 10:20:28',1),(100,'usuario','LOGIN','Inicio de sesión exitoso de admin','2026-12-08 10:37:38',1),(101,'usuario','LOGIN','Inicio de sesión exitoso de admin','2026-12-08 11:22:49',1),(102,'usuario','LOGIN','Inicio de sesión exitoso de admin','2026-12-08 11:50:45',1),(103,'usuario','LOGIN','Inicio de sesión exitoso de admin','2026-12-08 12:17:13',1),(104,'pago_membresia','INSERT','Pago #4 por $35.00 (Membresía #4)','2026-12-08 12:18:38',1),(105,'socio','ELIMINADO_LOGICO','Eliminado lógicamente socio #6','2026-12-08 12:20:24',1),(106,'venta','INSERT','Apertura de venta #3','2026-12-08 12:26:22',1),(107,'detalle_venta','INSERT','Venta #3: 1 u. producto #4','2026-12-08 12:26:22',1),(108,'detalle_venta','INSERT','Venta #3: 1 u. producto #1','2026-12-08 12:26:22',1),(109,'usuario','LOGIN','Inicio de sesión exitoso de admin','2026-12-08 12:33:00',1),(110,'socio','ELIMINADO_LOGICO','Eliminado lógicamente socio #5','2026-12-08 12:33:51',1),(111,'socio','REACTIVAR','Reactivado socio #5','2026-12-08 12:34:06',1),(112,'socio','ELIMINADO_LOGICO','Eliminado lógicamente socio #5','2026-12-08 12:34:17',1),(113,'usuario','LOGIN','Inicio de sesión exitoso de admin','2026-12-08 12:47:24',1),(114,'plan_membresia','INSERT','Plan membresía #6 asignado a socio #2','2026-12-08 12:51:47',1),(115,'usuario','LOGIN','Inicio de sesión exitoso de admin','2026-12-08 13:03:56',1),(116,'usuario','LOGIN','Inicio de sesión exitoso de admin','2026-12-08 13:11:19',1);
/*!40000 ALTER TABLE `bitacora_auditoria` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `categoria_producto`
--

DROP TABLE IF EXISTS `categoria_producto`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categoria_producto` (
  `id_categoria_producto` int NOT NULL AUTO_INCREMENT,
  `categoria_producto_nombre` varchar(40) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `estado` tinyint NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_categoria_producto`),
  UNIQUE KEY `categoria_producto_nombre_UNIQUE` (`categoria_producto_nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categoria_producto`
--

LOCK TABLES `categoria_producto` WRITE;
/*!40000 ALTER TABLE `categoria_producto` DISABLE KEYS */;
INSERT INTO `categoria_producto` VALUES (1,'Suplementos',1),(2,'Bebidas Energéticas',1),(3,'Accesorios Fitness',1),(4,'Ropa Deportiva',1);
/*!40000 ALTER TABLE `categoria_producto` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `clase`
--

DROP TABLE IF EXISTS `clase`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `clase` (
  `id_clase` int NOT NULL AUTO_INCREMENT,
  `clase_nombre` varchar(50) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `clase_descripcion` varchar(200) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `clase_duracion_min` int NOT NULL,
  `estado` tinyint NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_clase`),
  UNIQUE KEY `clase_nombre_UNIQUE` (`clase_nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `clase`
--

LOCK TABLES `clase` WRITE;
/*!40000 ALTER TABLE `clase` DISABLE KEYS */;
INSERT INTO `clase` VALUES (1,'CrossFit Pro','Entrenamiento funcional de alta intensidad',60,1),(2,'Spinning Neon','Ciclismo indoor de alto rendimiento cardiovascular',45,1),(3,'Yoga Flow','Flexibilidad, respiración y equilibrio muscular',50,1),(4,'Boxeo Fit','Acondicionamiento físico con técnicas de boxeo',60,1);
/*!40000 ALTER TABLE `clase` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `detalle_venta`
--

DROP TABLE IF EXISTS `detalle_venta`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `detalle_venta` (
  `id_detalle_venta` int NOT NULL AUTO_INCREMENT,
  `detalle_venta_cantidad` int unsigned NOT NULL,
  `detalle_venta_precio_unitario` decimal(10,2) NOT NULL,
  `detalle_venta_subtotal` decimal(10,2) NOT NULL,
  `id_producto` int NOT NULL,
  `id_venta` int NOT NULL,
  PRIMARY KEY (`id_detalle_venta`),
  KEY `fk_detalle_venta_producto1_idx` (`id_producto`),
  KEY `fk_detalle_venta_venta1_idx` (`id_venta`),
  CONSTRAINT `fk_detalle_venta_producto1` FOREIGN KEY (`id_producto`) REFERENCES `producto` (`id_producto`),
  CONSTRAINT `fk_detalle_venta_venta1` FOREIGN KEY (`id_venta`) REFERENCES `venta` (`id_venta`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `detalle_venta`
--

LOCK TABLES `detalle_venta` WRITE;
/*!40000 ALTER TABLE `detalle_venta` DISABLE KEYS */;
INSERT INTO `detalle_venta` VALUES (1,5,60.00,300.00,4,1),(2,1,2.50,2.50,2,2),(3,1,60.00,60.00,4,3),(4,1,45.00,45.00,1,3);
/*!40000 ALTER TABLE `detalle_venta` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `empleado`
--

DROP TABLE IF EXISTS `empleado`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `empleado` (
  `id_empleado` int NOT NULL AUTO_INCREMENT,
  `empleado_fecha_contratacion` datetime NOT NULL,
  `id_rol` int NOT NULL,
  `num_identidad` varchar(15) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `estado` tinyint NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_empleado`),
  UNIQUE KEY `num_identidad_UNIQUE` (`num_identidad`),
  KEY `fk_empleado_rol_idx` (`id_rol`),
  KEY `fk_empleado_persona1_idx` (`num_identidad`),
  CONSTRAINT `fk_empleado_persona1` FOREIGN KEY (`num_identidad`) REFERENCES `persona` (`num_identidad`),
  CONSTRAINT `fk_empleado_rol` FOREIGN KEY (`id_rol`) REFERENCES `rol` (`id_rol`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `empleado`
--

LOCK TABLES `empleado` WRITE;
/*!40000 ALTER TABLE `empleado` DISABLE KEYS */;
INSERT INTO `empleado` VALUES (1,'2026-12-06 12:48:47',1,'0801-1995-00001',1),(2,'2026-12-06 12:48:47',3,'0801-1996-00002',1),(3,'2026-12-06 13:03:13',2,'0601200700851',1),(4,'2026-12-06 17:17:16',4,'1613198001104',1);
/*!40000 ALTER TABLE `empleado` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `entrenador`
--

DROP TABLE IF EXISTS `entrenador`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `entrenador` (
  `id_entrenador` int NOT NULL AUTO_INCREMENT,
  `entrenador_especialidad` varchar(45) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `id_empleado` int NOT NULL,
  `estado` tinyint NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_entrenador`),
  UNIQUE KEY `empleado_id_empleado_UNIQUE` (`id_empleado`),
  KEY `fk_entrenador_empleado1_idx` (`id_empleado`),
  CONSTRAINT `fk_entrenador_empleado1` FOREIGN KEY (`id_empleado`) REFERENCES `empleado` (`id_empleado`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `entrenador`
--

LOCK TABLES `entrenador` WRITE;
/*!40000 ALTER TABLE `entrenador` DISABLE KEYS */;
INSERT INTO `entrenador` VALUES (1,'Entrenamiento Funcional y Fuerza',2,1);
/*!40000 ALTER TABLE `entrenador` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `historial_medico`
--

DROP TABLE IF EXISTS `historial_medico`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `historial_medico` (
  `id_historial` int NOT NULL AUTO_INCREMENT,
  `historial_tipo_sangre` varchar(5) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `historial_alergias` varchar(100) CHARACTER SET latin1 COLLATE latin1_spanish_ci DEFAULT NULL,
  `historial_lesiones` varchar(100) CHARACTER SET latin1 COLLATE latin1_spanish_ci DEFAULT NULL,
  `id_socio` int NOT NULL,
  `estado` tinyint NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_historial`),
  UNIQUE KEY `socio_id_socio_UNIQUE` (`id_socio`),
  KEY `fk_historial_medico_socio1_idx` (`id_socio`),
  CONSTRAINT `fk_historial_medico_socio1` FOREIGN KEY (`id_socio`) REFERENCES `socio` (`id_socio`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `historial_medico`
--

LOCK TABLES `historial_medico` WRITE;
/*!40000 ALTER TABLE `historial_medico` DISABLE KEYS */;
INSERT INTO `historial_medico` VALUES (1,'O+','Ninguna','Ninguna',1,1),(2,'O+',NULL,NULL,5,0),(3,'O+','Polvo','nervio siatico',6,1);
/*!40000 ALTER TABLE `historial_medico` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `horario_clase`
--

DROP TABLE IF EXISTS `horario_clase`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `horario_clase` (
  `id_horario_clase` int NOT NULL AUTO_INCREMENT,
  `horario_clase_dia_semana` varchar(45) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `horario_clase_hora_inicio` time NOT NULL,
  `horario_clase_hora_fin` time NOT NULL,
  `horario_clase_cupo_maximo` int NOT NULL,
  `id_entrenador` int NOT NULL,
  `id_clase` int NOT NULL,
  `estado` tinyint NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_horario_clase`),
  KEY `fk_horario_clase_entrenador1_idx` (`id_entrenador`),
  KEY `fk_horario_clase_clase1_idx` (`id_clase`),
  CONSTRAINT `fk_horario_clase_clase1` FOREIGN KEY (`id_clase`) REFERENCES `clase` (`id_clase`),
  CONSTRAINT `fk_horario_clase_entrenador1` FOREIGN KEY (`id_entrenador`) REFERENCES `entrenador` (`id_entrenador`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `horario_clase`
--

LOCK TABLES `horario_clase` WRITE;
/*!40000 ALTER TABLE `horario_clase` DISABLE KEYS */;
INSERT INTO `horario_clase` VALUES (1,'Miércoles','05:00:00','05:40:00',20,1,4,1),(2,'Viernes','05:00:00','06:00:00',12,1,1,1);
/*!40000 ALTER TABLE `horario_clase` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `inscripcion_clase`
--

DROP TABLE IF EXISTS `inscripcion_clase`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inscripcion_clase` (
  `id_inscripcion_clase` int NOT NULL AUTO_INCREMENT,
  `inscripcion_clase_fecha_inscripcion` date NOT NULL,
  `id_horario_clase` int NOT NULL,
  `id_socio` int NOT NULL,
  `estado` tinyint NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_inscripcion_clase`),
  UNIQUE KEY `uq_socio_horario` (`id_socio`,`id_horario_clase`),
  KEY `fk_inscripcion_clase_horario_clase1_idx` (`id_horario_clase`),
  KEY `fk_inscripcion_clase_socio1_idx` (`id_socio`),
  CONSTRAINT `fk_inscripcion_clase_horario_clase1` FOREIGN KEY (`id_horario_clase`) REFERENCES `horario_clase` (`id_horario_clase`),
  CONSTRAINT `fk_inscripcion_clase_socio1` FOREIGN KEY (`id_socio`) REFERENCES `socio` (`id_socio`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `inscripcion_clase`
--

LOCK TABLES `inscripcion_clase` WRITE;
/*!40000 ALTER TABLE `inscripcion_clase` DISABLE KEYS */;
INSERT INTO `inscripcion_clase` VALUES (1,'2026-12-06',1,1,1),(2,'2026-12-06',2,1,0),(3,'2026-12-06',2,2,1);
/*!40000 ALTER TABLE `inscripcion_clase` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `inventario`
--

DROP TABLE IF EXISTS `inventario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inventario` (
  `id_inventario` int NOT NULL AUTO_INCREMENT,
  `inventario_stock_actual` int NOT NULL DEFAULT '0',
  `inventario_stock_minimo` int NOT NULL DEFAULT '0',
  `id_producto` int NOT NULL,
  PRIMARY KEY (`id_inventario`),
  UNIQUE KEY `producto_id_producto_UNIQUE` (`id_producto`),
  KEY `fk_inventario_producto1_idx` (`id_producto`),
  CONSTRAINT `fk_inventario_producto1` FOREIGN KEY (`id_producto`) REFERENCES `producto` (`id_producto`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `inventario`
--

LOCK TABLES `inventario` WRITE;
/*!40000 ALTER TABLE `inventario` DISABLE KEYS */;
INSERT INTO `inventario` VALUES (1,24,5,1),(2,39,10,2),(3,10,5,3),(4,34,2,4);
/*!40000 ALTER TABLE `inventario` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `metodo_pago`
--

DROP TABLE IF EXISTS `metodo_pago`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `metodo_pago` (
  `id_metodo_pago` int NOT NULL AUTO_INCREMENT,
  `metodo_pago_desc` varchar(15) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `estado` tinyint NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_metodo_pago`),
  UNIQUE KEY `metodo_pago_desc_UNIQUE` (`metodo_pago_desc`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `metodo_pago`
--

LOCK TABLES `metodo_pago` WRITE;
/*!40000 ALTER TABLE `metodo_pago` DISABLE KEYS */;
INSERT INTO `metodo_pago` VALUES (1,'Efectivo',1),(2,'Tarjeta',1),(3,'Transferencia',1);
/*!40000 ALTER TABLE `metodo_pago` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `movimiento_inventario`
--

DROP TABLE IF EXISTS `movimiento_inventario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `movimiento_inventario` (
  `id_movimiento_inventario` int NOT NULL AUTO_INCREMENT,
  `movimiento_inventario_tipo` varchar(50) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `movimiento_inventario_cantidad` int NOT NULL,
  `movimiento_inventario_fecha` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `motivo` varchar(200) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `id_producto` int NOT NULL,
  PRIMARY KEY (`id_movimiento_inventario`),
  KEY `fk_movimiento_inventario_producto1_idx` (`id_producto`),
  CONSTRAINT `fk_movimiento_inventario_producto1` FOREIGN KEY (`id_producto`) REFERENCES `producto` (`id_producto`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `movimiento_inventario`
--

LOCK TABLES `movimiento_inventario` WRITE;
/*!40000 ALTER TABLE `movimiento_inventario` DISABLE KEYS */;
INSERT INTO `movimiento_inventario` VALUES (1,'ENTRADA',40,'2026-12-06 17:35:26','Stock inicial de producto',4),(2,'SALIDA',5,'2026-12-06 17:36:01','Venta #1',4),(3,'ENTRADA',6,'2026-12-06 17:37:35','Ajuste manual desde catálogo de productos',3),(4,'SALIDA',1,'2026-12-06 17:40:17','Venta #2',2),(5,'SALIDA',1,'2026-12-08 12:26:22','Venta #3',4),(6,'SALIDA',1,'2026-12-08 12:26:22','Venta #3',1);
/*!40000 ALTER TABLE `movimiento_inventario` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pago_membresia`
--

DROP TABLE IF EXISTS `pago_membresia`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pago_membresia` (
  `id_pago_membresia` int NOT NULL AUTO_INCREMENT,
  `pago_membresia_monto` decimal(10,2) NOT NULL,
  `pago_membresia_fecha_pago` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `pago_membresia_periodo_pago` int NOT NULL,
  `id_metodo_pago` int NOT NULL,
  `id_membresia` int NOT NULL,
  `estado` tinyint NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_pago_membresia`),
  KEY `fk_pago_membresia_metodo_pago1_idx` (`id_metodo_pago`),
  KEY `fk_pago_membresia_membresia1_idx` (`id_membresia`),
  CONSTRAINT `fk_pago_membresia_membresia1` FOREIGN KEY (`id_membresia`) REFERENCES `plan_membresia` (`id_membresia`),
  CONSTRAINT `fk_pago_membresia_metodo_pago1` FOREIGN KEY (`id_metodo_pago`) REFERENCES `metodo_pago` (`id_metodo_pago`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pago_membresia`
--

LOCK TABLES `pago_membresia` WRITE;
/*!40000 ALTER TABLE `pago_membresia` DISABLE KEYS */;
INSERT INTO `pago_membresia` VALUES (1,55.00,'2026-12-06 12:48:47',1,2,1,1),(2,135.00,'2026-12-07 20:58:10',3,1,3,1),(3,55.00,'2026-12-07 21:18:26',1,1,1,1),(4,35.00,'2026-12-08 12:18:38',1,1,4,1);
/*!40000 ALTER TABLE `pago_membresia` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `persona`
--

DROP TABLE IF EXISTS `persona`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `persona` (
  `num_identidad` varchar(15) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `persona_nombres` varchar(45) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `persona_apellidos` varchar(45) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `persona_fecha_nacimiento` date DEFAULT NULL,
  `persona_telefono` varchar(9) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `persona_correo` varchar(100) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `persona_foto` varchar(255) CHARACTER SET latin1 COLLATE latin1_spanish_ci DEFAULT NULL,
  `id_sexo` int NOT NULL,
  `estado` tinyint NOT NULL DEFAULT '1',
  PRIMARY KEY (`num_identidad`),
  KEY `fk_persona_table1_idx` (`id_sexo`),
  CONSTRAINT `fk_persona_table1` FOREIGN KEY (`id_sexo`) REFERENCES `sexo` (`id_sexo`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `persona`
--

LOCK TABLES `persona` WRITE;
/*!40000 ALTER TABLE `persona` DISABLE KEYS */;
INSERT INTO `persona` VALUES ('0601196901521','Victor','Avila','1969-08-26','87508839','vicrey44@gmail.com',NULL,1,1),('060120020042','Vilma Dayanni','Avila','2001-12-28','33853352','vdavila@unah.hn',NULL,2,1),('0601200700851','Lizzy','Avila',NULL,'33851163','ltavila@unah.hn','empleado_0601200700851_1796583832989.png',2,1),('0801-1994-00102','Carlos','Mendoza','1994-11-04','8888-1002','carlos.mendoza@mail.com',NULL,1,1),('0801-1995-00001','Joshua','Amador','1995-05-15','9999-0001','admin@infinitygym.com','empleado_0801-1995-00001_1796688279375.jpg',1,1),('0801-1996-00002','Diego','Ramírez','1996-08-20','9999-0002','diego.coach@infinitygym.com',NULL,1,1),('0801-1997-00104','Mateo','Hernández','1997-01-30','8888-1004','mateo.hernandez@mail.com',NULL,1,1),('0801-1998-00101','Sofía','Alvarenga','1998-03-12','8888-1001','sofia.alvarenga@mail.com',NULL,2,1),('0801-2000-00103','Valentina','Ruiz','2000-07-22','8888-1003','valentina.ruiz@mail.com',NULL,2,1),('1613198001104','Diana','Tejada',NULL,'33853352','diana@gmail.com',NULL,2,1);
/*!40000 ALTER TABLE `persona` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `plan_membresia`
--

DROP TABLE IF EXISTS `plan_membresia`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `plan_membresia` (
  `id_membresia` int NOT NULL AUTO_INCREMENT,
  `id_tipo_membresia` int NOT NULL,
  `membresia_fecha_inicio` date NOT NULL,
  `membresia_fecha_fin` date NOT NULL,
  `id_socio` int NOT NULL,
  `estado` tinyint NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_membresia`),
  KEY `fk_membresia_tipo_membresia1_idx` (`id_tipo_membresia`),
  KEY `fk_membresia_socio1_idx` (`id_socio`),
  CONSTRAINT `fk_membresia_socio1` FOREIGN KEY (`id_socio`) REFERENCES `socio` (`id_socio`),
  CONSTRAINT `fk_membresia_tipo_membresia1` FOREIGN KEY (`id_tipo_membresia`) REFERENCES `tipo_membresia` (`id_tipo_membresia`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `plan_membresia`
--

LOCK TABLES `plan_membresia` WRITE;
/*!40000 ALTER TABLE `plan_membresia` DISABLE KEYS */;
INSERT INTO `plan_membresia` VALUES (1,2,'2026-11-26','2026-12-26',1,1),(2,1,'2026-11-10','2026-12-10',3,0),(3,3,'2026-12-06','2027-03-06',3,1),(4,1,'2026-12-06','2027-01-05',5,0),(5,4,'2026-12-07','2027-12-07',6,0),(6,3,'2026-12-08','2027-03-08',2,1);
/*!40000 ALTER TABLE `plan_membresia` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `producto`
--

DROP TABLE IF EXISTS `producto`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `producto` (
  `id_producto` int NOT NULL AUTO_INCREMENT,
  `producto_codigo` varchar(50) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `producto_nombre` varchar(45) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `producto_precio` decimal(10,2) NOT NULL,
  `id_categoria_producto` int NOT NULL,
  `estado` tinyint NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_producto`),
  UNIQUE KEY `producto_codigo_UNIQUE` (`producto_codigo`),
  KEY `fk_producto_categoria_producto1_idx` (`id_categoria_producto`),
  CONSTRAINT `fk_producto_categoria_producto1` FOREIGN KEY (`id_categoria_producto`) REFERENCES `categoria_producto` (`id_categoria_producto`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `producto`
--

LOCK TABLES `producto` WRITE;
/*!40000 ALTER TABLE `producto` DISABLE KEYS */;
INSERT INTO `producto` VALUES (1,'SUP-001','Proteína Whey 2lb',45.00,1,1),(2,'BEB-001','Bebida Isotónica 600ml',2.50,2,1),(3,'ACC-001','Guantes Gimnasio Pro',18.00,3,1),(4,'ACC-002','Fajon',60.00,3,1);
/*!40000 ALTER TABLE `producto` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `rol`
--

DROP TABLE IF EXISTS `rol`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `rol` (
  `id_rol` int NOT NULL AUTO_INCREMENT,
  `rol_desc` varchar(20) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `estado` tinyint NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_rol`),
  UNIQUE KEY `rol_desc_UNIQUE` (`rol_desc`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `rol`
--

LOCK TABLES `rol` WRITE;
/*!40000 ALTER TABLE `rol` DISABLE KEYS */;
INSERT INTO `rol` VALUES (1,'Administrador',1),(2,'Recepcionista',1),(3,'Entrenador',1),(4,'VENDEDOR',1);
/*!40000 ALTER TABLE `rol` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sexo`
--

DROP TABLE IF EXISTS `sexo`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sexo` (
  `id_sexo` int NOT NULL AUTO_INCREMENT,
  `sexo_desc` varchar(9) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `estado` tinyint NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_sexo`),
  UNIQUE KEY `table1col_UNIQUE` (`sexo_desc`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sexo`
--

LOCK TABLES `sexo` WRITE;
/*!40000 ALTER TABLE `sexo` DISABLE KEYS */;
INSERT INTO `sexo` VALUES (1,'Masculino',1),(2,'Femenino',1);
/*!40000 ALTER TABLE `sexo` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `socio`
--

DROP TABLE IF EXISTS `socio`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `socio` (
  `id_socio` int NOT NULL AUTO_INCREMENT,
  `socio_fecha_registro` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `num_identidad` varchar(15) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `estado` tinyint NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_socio`),
  UNIQUE KEY `persona_id_persona_UNIQUE` (`num_identidad`),
  KEY `fk_socio_persona1_idx` (`num_identidad`),
  CONSTRAINT `fk_socio_persona1` FOREIGN KEY (`num_identidad`) REFERENCES `persona` (`num_identidad`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `socio`
--

LOCK TABLES `socio` WRITE;
/*!40000 ALTER TABLE `socio` DISABLE KEYS */;
INSERT INTO `socio` VALUES (1,'2026-08-06 12:48:47','0801-1998-00101',1),(2,'2026-10-06 12:48:47','0801-1994-00102',1),(3,'2026-11-06 12:48:47','0801-2000-00103',1),(4,'2026-12-06 12:48:47','0801-1997-00104',1),(5,'2026-12-06 13:55:07','0601196901521',0),(6,'2026-12-06 14:36:17','060120020042',0);
/*!40000 ALTER TABLE `socio` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tipo_membresia`
--

DROP TABLE IF EXISTS `tipo_membresia`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tipo_membresia` (
  `id_tipo_membresia` int NOT NULL AUTO_INCREMENT,
  `tipo_membresia_desc` varchar(50) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `tipo_membresia_duracion_dias` int NOT NULL,
  `tipo_membresia_precio` decimal(10,2) NOT NULL,
  `tipo_membresia_descuento` decimal(10,2) NOT NULL DEFAULT '0.00',
  `estado` tinyint NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_tipo_membresia`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tipo_membresia`
--

LOCK TABLES `tipo_membresia` WRITE;
/*!40000 ALTER TABLE `tipo_membresia` DISABLE KEYS */;
INSERT INTO `tipo_membresia` VALUES (1,'Mensual Básica',30,35.00,0.00,1),(2,'Mensual VIP Infinity',30,60.00,5.00,1),(3,'Trimestral Pro',90,150.00,15.00,1),(4,'Anual Elite',365,520.00,50.00,1);
/*!40000 ALTER TABLE `tipo_membresia` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuario`
--

DROP TABLE IF EXISTS `usuario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuario` (
  `id_usuario` int NOT NULL AUTO_INCREMENT,
  `usuario_nombre` varchar(50) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `usuario_contrasena` varchar(255) CHARACTER SET latin1 COLLATE latin1_spanish_ci NOT NULL,
  `id_empleado` int NOT NULL,
  `estado` tinyint NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_usuario`),
  UNIQUE KEY `usuario_nombre_UNIQUE` (`usuario_nombre`),
  UNIQUE KEY `empleado_id_empleado_UNIQUE` (`id_empleado`),
  KEY `fk_usuario_empleado1_idx` (`id_empleado`),
  CONSTRAINT `fk_usuario_empleado1` FOREIGN KEY (`id_empleado`) REFERENCES `empleado` (`id_empleado`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuario`
--

LOCK TABLES `usuario` WRITE;
/*!40000 ALTER TABLE `usuario` DISABLE KEYS */;
INSERT INTO `usuario` VALUES (1,'admin','pbkdf2:JNx+a4PcDU5Do+CNN88+gw==:IH5sfYT0Sin/k4N5Uf9hBmpufNNv/XvxD2Cn8//N5PM=',1,1),(2,'Recepcion','pbkdf2:80iDRG/457Cu5FxQ3OQ6hg==:zPrse8rzPVpbKhAVxQZZP72jUFbel7Mbl7AH27hby8g=',3,1),(3,'vendedor','pbkdf2:JNaSCNbH2yeXB0b+XW3sGg==:nM3lnZX/u1FqZNG6uQFsBP8IWDU/CiLbZAZhI4n8ozc=',4,1),(4,'entrenador','pbkdf2:v/aeFBauWkR0wzY9rb6HiQ==:PxMtTc86SC+ksHbLxkVSE8SPDraUeAmQHuYXOolVXC4=',2,1);
/*!40000 ALTER TABLE `usuario` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `venta`
--

DROP TABLE IF EXISTS `venta`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `venta` (
  `id_venta` int NOT NULL AUTO_INCREMENT,
  `venta_fecha_hora` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `venta_total` decimal(10,2) NOT NULL,
  `id_empleado` int NOT NULL,
  `id_metodo_pago` int NOT NULL,
  `id_socio` int DEFAULT NULL,
  `estado` tinyint NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_venta`),
  KEY `fk_venta_empleado1_idx` (`id_empleado`),
  KEY `fk_venta_metodo_pago1_idx` (`id_metodo_pago`),
  KEY `fk_venta_socio1_idx` (`id_socio`),
  CONSTRAINT `fk_venta_empleado1` FOREIGN KEY (`id_empleado`) REFERENCES `empleado` (`id_empleado`),
  CONSTRAINT `fk_venta_metodo_pago1` FOREIGN KEY (`id_metodo_pago`) REFERENCES `metodo_pago` (`id_metodo_pago`),
  CONSTRAINT `fk_venta_socio1` FOREIGN KEY (`id_socio`) REFERENCES `socio` (`id_socio`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `venta`
--

LOCK TABLES `venta` WRITE;
/*!40000 ALTER TABLE `venta` DISABLE KEYS */;
INSERT INTO `venta` VALUES (1,'2026-12-06 17:36:01',300.00,4,3,5,1),(2,'2026-12-06 17:40:17',2.50,3,3,3,1),(3,'2026-12-08 12:26:22',105.00,1,2,1,1);
/*!40000 ALTER TABLE `venta` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping events for database 'proyecto_gimnasio_bd'
--

--
-- Dumping routines for database 'proyecto_gimnasio_bd'
--
/*!50003 DROP PROCEDURE IF EXISTS `sp_acceso_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_acceso_listar`(
    IN p_filtro VARCHAR(100),
    IN p_limite INT
)
BEGIN
    DECLARE v_lim INT DEFAULT 150;
    IF p_limite IS NOT NULL AND p_limite > 0 THEN
        SET v_lim = p_limite;
    END IF;

    SELECT
        a.id_acceso,
        a.acceso_fecha_hora,
        a.acceso_resultado,
        a.acceso_motivo,
        s.id_socio,
        p.num_identidad,
        CONCAT(p.persona_nombres, ' ', p.persona_apellidos) AS nombre_socio,
        COALESCE(
            (
                SELECT tm.tipo_membresia_desc
                FROM plan_membresia pm
                INNER JOIN tipo_membresia tm ON pm.id_tipo_membresia = tm.id_tipo_membresia
                WHERE pm.id_socio = s.id_socio
                  AND DATE(a.acceso_fecha_hora) >= pm.membresia_fecha_inicio
                ORDER BY (DATE(a.acceso_fecha_hora) <= pm.membresia_fecha_fin) DESC,
                         pm.estado DESC,
                         pm.membresia_fecha_fin DESC
                LIMIT 1
            ),
            'Sin Membresía'
        ) AS tipo_membresia
    FROM acceso a
    INNER JOIN socio s ON a.id_socio = s.id_socio
    INNER JOIN persona p ON s.num_identidad = p.num_identidad
    WHERE (p_filtro IS NULL OR p_filtro = ''
           OR p.num_identidad LIKE CONCAT('%', p_filtro, '%')
           OR p.persona_nombres LIKE CONCAT('%', p_filtro, '%')
           OR p.persona_apellidos LIKE CONCAT('%', p_filtro, '%')
           OR a.acceso_resultado LIKE CONCAT('%', p_filtro, '%'))
    ORDER BY a.id_acceso ASC
    LIMIT v_lim;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_acceso_registrar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_acceso_registrar`(
    IN p_id_socio INT,
    IN p_motivo_manual VARCHAR(45),
    OUT p_resultado VARCHAR(15),
    OUT p_motivo_final VARCHAR(45)
)
BEGIN
    DECLARE v_socio_estado TINYINT DEFAULT 0;
    DECLARE v_membresia_pagada INT DEFAULT 0;
    DECLARE v_membresia_pendiente INT DEFAULT 0;

    SELECT estado INTO v_socio_estado FROM socio WHERE id_socio = p_id_socio LIMIT 1;

    IF v_socio_estado IS NULL OR v_socio_estado = 0 THEN
        SET p_resultado = 'Denegado';
        SET p_motivo_final = 'Miembro inactivo';
    ELSE
        SELECT COUNT(*) INTO v_membresia_pagada
        FROM plan_membresia pm
        WHERE pm.id_socio = p_id_socio
          AND pm.estado = 1
          AND CURDATE() BETWEEN pm.membresia_fecha_inicio AND pm.membresia_fecha_fin
          AND EXISTS (
              SELECT 1
              FROM pago_membresia pg
              WHERE pg.id_membresia = pm.id_membresia
                AND pg.estado = 1
          );

        IF v_membresia_pagada > 0 THEN
            SET p_resultado = 'Permitido';
            SET p_motivo_final = COALESCE(NULLIF(TRIM(p_motivo_manual), ''), 'Membresía vigente');
        ELSE
            SELECT COUNT(*) INTO v_membresia_pendiente
            FROM plan_membresia pm
            WHERE pm.id_socio = p_id_socio
              AND pm.estado = 1
              AND CURDATE() BETWEEN pm.membresia_fecha_inicio AND pm.membresia_fecha_fin;

            SET p_resultado = 'Denegado';
            IF v_membresia_pendiente > 0 THEN
                SET p_motivo_final = COALESCE(NULLIF(TRIM(p_motivo_manual), ''), 'Membresía pendiente de pago');
            ELSE
                SET p_motivo_final = COALESCE(NULLIF(TRIM(p_motivo_manual), ''), 'Membresía vencida o inexistente');
            END IF;
        END IF;
    END IF;

    INSERT INTO acceso (acceso_resultado, acceso_motivo, id_socio)
    VALUES (p_resultado, LEFT(p_motivo_final, 45), p_id_socio);
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_acceso_registrar_checkin` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_acceso_registrar_checkin`(
    IN p_id_socio INT,
    OUT p_resultado VARCHAR(15),
    OUT p_motivo VARCHAR(45)
)
BEGIN
    DECLARE v_socio_activo TINYINT DEFAULT 0;
    DECLARE v_membresia_vigente INT DEFAULT 0;

    SELECT estado INTO v_socio_activo
      FROM socio
     WHERE id_socio = p_id_socio;

    IF v_socio_activo = 0 THEN
        SET p_resultado = 'DENEGADO';
        SET p_motivo = 'Socio inactivo en el sistema';
    ELSE
        SELECT COUNT(*) INTO v_membresia_vigente
          FROM plan_membresia
         WHERE id_socio = p_id_socio
           AND estado = 1
           AND CURDATE() BETWEEN membresia_fecha_inicio AND membresia_fecha_fin;

        IF v_membresia_vigente > 0 THEN
            SET p_resultado = 'PERMITIDO';
            SET p_motivo = 'Membresía vigente';
        ELSE
            SET p_resultado = 'DENEGADO';
            SET p_motivo = 'Membresía vencida o sin plan activo';
        END IF;
    END IF;

    INSERT INTO acceso (acceso_resultado, acceso_motivo, id_socio)
    VALUES (p_resultado, p_motivo, p_id_socio);
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_bitacora_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_bitacora_listar`(
    IN p_filtro VARCHAR(100),
    IN p_limite INT
)
BEGIN
    DECLARE v_lim INT DEFAULT 200;
    IF p_limite IS NOT NULL AND p_limite > 0 THEN
        SET v_lim = p_limite;
    END IF;

    SELECT
        b.id_bitacora_auditoria,
        b.bitacora_auditoria_tabla_afectada,
        b.bitacora_auditoria_accion,
        b.bitacora_auditoria_descripcion,
        b.bitacora_auditoria_fecha_hora,
        b.id_usuario,
        u.usuario_nombre,
        CONCAT(p.persona_nombres, ' ', p.persona_apellidos) AS empleado_nombre
    FROM bitacora_auditoria b
    INNER JOIN usuario u ON b.id_usuario = u.id_usuario
    INNER JOIN empleado e ON u.id_empleado = e.id_empleado
    INNER JOIN persona p ON e.num_identidad = p.num_identidad
    WHERE (p_filtro IS NULL OR p_filtro = ''
           OR b.bitacora_auditoria_tabla_afectada LIKE CONCAT('%', p_filtro, '%')
           OR b.bitacora_auditoria_accion LIKE CONCAT('%', p_filtro, '%')
           OR b.bitacora_auditoria_descripcion LIKE CONCAT('%', p_filtro, '%')
           OR u.usuario_nombre LIKE CONCAT('%', p_filtro, '%'))
    ORDER BY b.id_bitacora_auditoria ASC
    LIMIT v_lim;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_bitacora_registrar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_bitacora_registrar`(
    IN p_tabla VARCHAR(50),
    IN p_accion VARCHAR(45),
    IN p_descripcion VARCHAR(200),
    IN p_id_usuario INT
)
BEGIN
    INSERT INTO bitacora_auditoria (
        bitacora_auditoria_tabla_afectada,
        bitacora_auditoria_accion,
        bitacora_auditoria_descripcion,
        id_usuario
    ) VALUES (
        p_tabla, p_accion, LEFT(p_descripcion, 200), p_id_usuario
    );
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_categoria_producto_actualizar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_categoria_producto_actualizar`(
    IN p_id INT,
    IN p_nombre VARCHAR(40)
)
BEGIN
    UPDATE categoria_producto SET categoria_producto_nombre = TRIM(p_nombre) WHERE id_categoria_producto = p_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_categoria_producto_cambiar_estado` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_categoria_producto_cambiar_estado`(
    IN p_id INT,
    IN p_estado TINYINT
)
BEGIN
    UPDATE categoria_producto SET estado = p_estado WHERE id_categoria_producto = p_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_categoria_producto_eliminar_logico` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_categoria_producto_eliminar_logico`(IN p_id INT)
BEGIN
    UPDATE categoria_producto SET estado = 0 WHERE id_categoria_producto = p_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_categoria_producto_insertar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_categoria_producto_insertar`(
    IN p_nombre VARCHAR(40),
    OUT p_id_generado INT
)
BEGIN
    INSERT INTO categoria_producto (categoria_producto_nombre, estado) VALUES (TRIM(p_nombre), 1);
    SET p_id_generado = LAST_INSERT_ID();
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_categoria_producto_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_categoria_producto_listar`(IN p_incluir_inactivos TINYINT)
BEGIN
    SELECT id_categoria_producto, categoria_producto_nombre, estado
    FROM categoria_producto
    WHERE (p_incluir_inactivos = 1 OR estado = 1)
    ORDER BY id_categoria_producto ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_categoria_producto_restaurar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_categoria_producto_restaurar`(IN p_id INT)
BEGIN
    UPDATE categoria_producto SET estado = 1 WHERE id_categoria_producto = p_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_clase_actualizar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_clase_actualizar`(
    IN p_id INT,
    IN p_nombre VARCHAR(50),
    IN p_descripcion VARCHAR(200),
    IN p_duracion_min INT
)
BEGIN
    UPDATE clase
    SET clase_nombre = TRIM(p_nombre),
        clase_descripcion = TRIM(p_descripcion),
        clase_duracion_min = p_duracion_min
    WHERE id_clase = p_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_clase_cambiar_estado` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_clase_cambiar_estado`(
    IN p_id INT,
    IN p_estado TINYINT
)
BEGIN
    UPDATE clase SET estado = p_estado WHERE id_clase = p_id;

    IF p_estado = 0 THEN
        UPDATE inscripcion_clase ic
        INNER JOIN horario_clase hc ON ic.id_horario_clase = hc.id_horario_clase
        SET ic.estado = 0
        WHERE hc.id_clase = p_id AND ic.estado = 1;

        UPDATE horario_clase SET estado = 0 WHERE id_clase = p_id AND estado = 1;
    END IF;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_clase_eliminar_logico` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_clase_eliminar_logico`(IN p_id INT)
BEGIN
    UPDATE clase SET estado = 0 WHERE id_clase = p_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_clase_insertar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_clase_insertar`(
    IN p_nombre VARCHAR(50),
    IN p_descripcion VARCHAR(200),
    IN p_duracion_min INT,
    OUT p_id_generado INT
)
BEGIN
    INSERT INTO clase (clase_nombre, clase_descripcion, clase_duracion_min, estado)
    VALUES (TRIM(p_nombre), TRIM(p_descripcion), p_duracion_min, 1);
    SET p_id_generado = LAST_INSERT_ID();
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_clase_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_clase_listar`(IN p_incluir_inactivos TINYINT)
BEGIN
    SELECT id_clase, clase_nombre, clase_descripcion, clase_duracion_min, estado
    FROM clase
    WHERE (p_incluir_inactivos = 1 OR estado = 1)
    ORDER BY id_clase ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_clase_restaurar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_clase_restaurar`(IN p_id INT)
BEGIN
    UPDATE clase SET estado = 1 WHERE id_clase = p_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_dashboard_checkins_recientes` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_dashboard_checkins_recientes`(IN p_limite INT)
BEGIN
    DECLARE v_lim INT DEFAULT 8;
    IF p_limite IS NOT NULL AND p_limite > 0 THEN
        SET v_lim = p_limite;
    END IF;

    SELECT
        a.id_acceso,
        a.acceso_fecha_hora,
        a.acceso_resultado,
        a.acceso_motivo,
        s.id_socio,
        p.num_identidad,
        CONCAT(p.persona_nombres, ' ', p.persona_apellidos) AS nombre_socio,
        COALESCE(
            (
                SELECT tm.tipo_membresia_desc
                FROM plan_membresia pm
                INNER JOIN tipo_membresia tm ON pm.id_tipo_membresia = tm.id_tipo_membresia
                WHERE pm.id_socio = s.id_socio
                  AND DATE(a.acceso_fecha_hora) >= pm.membresia_fecha_inicio
                ORDER BY (DATE(a.acceso_fecha_hora) <= pm.membresia_fecha_fin) DESC,
                         pm.estado DESC,
                         pm.membresia_fecha_fin DESC
                LIMIT 1
            ),
            'Sin Membresía'
        ) AS tipo_membresia
    FROM acceso a
    INNER JOIN socio s ON a.id_socio = s.id_socio
    INNER JOIN persona p ON s.num_identidad = p.num_identidad
    ORDER BY a.acceso_fecha_hora DESC, a.id_acceso DESC
    LIMIT v_lim;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_dashboard_crecimiento_mensual` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_dashboard_crecimiento_mensual`()
BEGIN
    WITH RECURSIVE meses AS (
        SELECT 6 AS n
        UNION ALL
        SELECT n - 1 FROM meses WHERE n > 0
    )
    SELECT
        DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL m.n MONTH), '%Y-%m') AS anio_mes,
        CASE MONTH(DATE_SUB(CURDATE(), INTERVAL m.n MONTH))
            WHEN 1 THEN 'Ene' WHEN 2 THEN 'Feb' WHEN 3 THEN 'Mar'
            WHEN 4 THEN 'Abr' WHEN 5 THEN 'May' WHEN 6 THEN 'Jun'
            WHEN 7 THEN 'Jul' WHEN 8 THEN 'Ago' WHEN 9 THEN 'Sep'
            WHEN 10 THEN 'Oct' WHEN 11 THEN 'Nov' ELSE 'Dic'
        END AS mes_etiqueta,
        (
            SELECT COUNT(*)
            FROM socio s
            WHERE s.estado = 1
              AND DATE_FORMAT(s.socio_fecha_registro, '%Y-%m') = DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL m.n MONTH), '%Y-%m')
        ) AS nuevos_miembros,
        (
            SELECT COUNT(*)
            FROM pago_membresia pm
            WHERE pm.estado = 1
              AND DATE_FORMAT(pm.pago_membresia_fecha_pago, '%Y-%m') = DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL m.n MONTH), '%Y-%m')
        ) AS pagos_membresias
    FROM meses m
    ORDER BY m.n DESC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_dashboard_ingresos_barras` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_dashboard_ingresos_barras`()
BEGIN
    WITH RECURSIVE meses AS (
        SELECT 5 AS n
        UNION ALL
        SELECT n - 1 FROM meses WHERE n > 0
    )
    SELECT
        DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL m.n MONTH), '%Y-%m') AS anio_mes,
        CASE MONTH(DATE_SUB(CURDATE(), INTERVAL m.n MONTH))
            WHEN 1 THEN 'Ene' WHEN 2 THEN 'Feb' WHEN 3 THEN 'Mar'
            WHEN 4 THEN 'Abr' WHEN 5 THEN 'May' WHEN 6 THEN 'Jun'
            WHEN 7 THEN 'Jul' WHEN 8 THEN 'Ago' WHEN 9 THEN 'Sep'
            WHEN 10 THEN 'Oct' WHEN 11 THEN 'Nov' ELSE 'Dic'
        END AS mes_etiqueta,
        COALESCE((
            SELECT SUM(pm.pago_membresia_monto)
            FROM pago_membresia pm
            WHERE pm.estado = 1
              AND DATE_FORMAT(pm.pago_membresia_fecha_pago, '%Y-%m') = DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL m.n MONTH), '%Y-%m')
        ), 0.00) AS ingresos_membresias,
        COALESCE((
            SELECT SUM(v.venta_total)
            FROM venta v
            WHERE v.estado = 1
              AND DATE_FORMAT(v.venta_fecha_hora, '%Y-%m') = DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL m.n MONTH), '%Y-%m')
        ), 0.00) AS ingresos_ventas
    FROM meses m
    ORDER BY m.n DESC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_dashboard_ingresos_mensuales` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_dashboard_ingresos_mensuales`()
BEGIN
    SELECT
        resumen.mes_clave,
        CONCAT(
            CASE resumen.mes
                WHEN 1 THEN 'Ene' WHEN 2 THEN 'Feb' WHEN 3 THEN 'Mar'
                WHEN 4 THEN 'Abr' WHEN 5 THEN 'May' WHEN 6 THEN 'Jun'
                WHEN 7 THEN 'Jul' WHEN 8 THEN 'Ago' WHEN 9 THEN 'Sep'
                WHEN 10 THEN 'Oct' WHEN 11 THEN 'Nov' WHEN 12 THEN 'Dic'
            END,
            ' ',
            resumen.anio
        ) AS mes_etiqueta,
        SUM(resumen.monto) AS total_ingresos
      FROM (
            SELECT DATE_FORMAT(pm.pago_membresia_fecha_pago, '%Y-%m') AS mes_clave,
                   YEAR(pm.pago_membresia_fecha_pago) AS anio,
                   MONTH(pm.pago_membresia_fecha_pago) AS mes,
                   pm.pago_membresia_monto AS monto
              FROM pago_membresia pm
             WHERE pm.estado = 1
            UNION ALL
            SELECT DATE_FORMAT(v.venta_fecha_hora, '%Y-%m') AS mes_clave,
                   YEAR(v.venta_fecha_hora) AS anio,
                   MONTH(v.venta_fecha_hora) AS mes,
                   v.venta_total AS monto
              FROM venta v
             WHERE v.estado = 1
      ) AS resumen
     GROUP BY resumen.mes_clave, resumen.anio, resumen.mes
     ORDER BY resumen.mes_clave ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_dashboard_ingresos_por_membresia` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_dashboard_ingresos_por_membresia`()
BEGIN
    SELECT
        tm.tipo_membresia_desc AS etiqueta,
        COALESCE(SUM(CASE WHEN pm.estado = 1 THEN pm.pago_membresia_monto ELSE 0 END), 0.00) AS total_ingresos,
        COUNT(DISTINCT CASE WHEN pl.estado = 1 THEN pl.id_membresia END) AS cantidad_planes
      FROM tipo_membresia tm
      LEFT JOIN plan_membresia pl ON pl.id_tipo_membresia = tm.id_tipo_membresia
      LEFT JOIN pago_membresia pm ON pm.id_membresia = pl.id_membresia
     WHERE tm.estado = 1
     GROUP BY tm.id_tipo_membresia, tm.tipo_membresia_desc
     ORDER BY total_ingresos DESC, tm.tipo_membresia_desc ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_dashboard_kpis` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_dashboard_kpis`()
BEGIN
    DECLARE v_miembros_activos INT DEFAULT 0;
    DECLARE v_miembros_total INT DEFAULT 0;
    DECLARE v_nuevos_mes_actual INT DEFAULT 0;
    DECLARE v_nuevos_mes_anterior INT DEFAULT 0;
    DECLARE v_ingresos_mes_actual DECIMAL(12,2) DEFAULT 0.00;
    DECLARE v_ingresos_mes_anterior DECIMAL(12,2) DEFAULT 0.00;
    DECLARE v_checkins_hoy INT DEFAULT 0;
    DECLARE v_membresias_expirando INT DEFAULT 0;
    DECLARE v_membresias_activas INT DEFAULT 0;
    DECLARE v_stock_bajo INT DEFAULT 0;

    SELECT COUNT(*) INTO v_miembros_activos FROM socio WHERE estado = 1;
    SELECT COUNT(*) INTO v_miembros_total FROM socio;

    SELECT COUNT(*) INTO v_nuevos_mes_actual
    FROM socio
    WHERE estado = 1
      AND YEAR(socio_fecha_registro) = YEAR(CURDATE())
      AND MONTH(socio_fecha_registro) = MONTH(CURDATE());

    SELECT COUNT(*) INTO v_nuevos_mes_anterior
    FROM socio
    WHERE estado = 1
      AND YEAR(socio_fecha_registro) = YEAR(DATE_SUB(CURDATE(), INTERVAL 1 MONTH))
      AND MONTH(socio_fecha_registro) = MONTH(DATE_SUB(CURDATE(), INTERVAL 1 MONTH));

    -- Ingresos mensuales = pagos de membresía + ventas de productos
    SELECT
        COALESCE((
            SELECT SUM(pago_membresia_monto)
            FROM pago_membresia
            WHERE estado = 1
              AND YEAR(pago_membresia_fecha_pago) = YEAR(CURDATE())
              AND MONTH(pago_membresia_fecha_pago) = MONTH(CURDATE())
        ), 0)
        +
        COALESCE((
            SELECT SUM(venta_total)
            FROM venta
            WHERE estado = 1
              AND YEAR(venta_fecha_hora) = YEAR(CURDATE())
              AND MONTH(venta_fecha_hora) = MONTH(CURDATE())
        ), 0)
    INTO v_ingresos_mes_actual;

    SELECT
        COALESCE((
            SELECT SUM(pago_membresia_monto)
            FROM pago_membresia
            WHERE estado = 1
              AND YEAR(pago_membresia_fecha_pago) = YEAR(DATE_SUB(CURDATE(), INTERVAL 1 MONTH))
              AND MONTH(pago_membresia_fecha_pago) = MONTH(DATE_SUB(CURDATE(), INTERVAL 1 MONTH))
        ), 0)
        +
        COALESCE((
            SELECT SUM(venta_total)
            FROM venta
            WHERE estado = 1
              AND YEAR(venta_fecha_hora) = YEAR(DATE_SUB(CURDATE(), INTERVAL 1 MONTH))
              AND MONTH(venta_fecha_hora) = MONTH(DATE_SUB(CURDATE(), INTERVAL 1 MONTH))
        ), 0)
    INTO v_ingresos_mes_anterior;

    SELECT COUNT(*) INTO v_checkins_hoy
    FROM acceso
    WHERE DATE(acceso_fecha_hora) = CURDATE()
      AND UPPER(acceso_resultado) IN ('PERMITIDO', 'ACTIVO', 'EXITOSO', 'OK');

    SELECT COUNT(*) INTO v_membresias_activas
    FROM plan_membresia
    WHERE estado = 1
      AND membresia_fecha_fin >= CURDATE();

    SELECT COUNT(*) INTO v_membresias_expirando
    FROM plan_membresia
    WHERE estado = 1
      AND membresia_fecha_fin BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 7 DAY);

    SELECT COUNT(*) INTO v_stock_bajo
    FROM inventario i
    INNER JOIN producto p ON i.id_producto = p.id_producto
    WHERE p.estado = 1
      AND i.inventario_stock_actual <= i.inventario_stock_minimo;

    SELECT
        v_miembros_activos AS miembros_activos,
        v_miembros_total AS miembros_total,
        v_nuevos_mes_actual AS nuevos_mes_actual,
        v_nuevos_mes_anterior AS nuevos_mes_anterior,
        v_ingresos_mes_actual AS ingresos_mes_actual,
        v_ingresos_mes_anterior AS ingresos_mes_anterior,
        v_checkins_hoy AS checkins_hoy,
        v_membresias_expirando AS membresias_expirando,
        v_membresias_activas AS membresias_activas,
        v_stock_bajo AS stock_bajo;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_detalle_venta_insertar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_detalle_venta_insertar`(
    IN p_id_venta INT,
    IN p_id_producto INT,
    IN p_cantidad INT,
    IN p_id_usuario INT,
    OUT p_id_detalle INT
)
BEGIN
    DECLARE v_stock INT DEFAULT 0;
    DECLARE v_precio DECIMAL(10,2) DEFAULT 0.00;
    DECLARE v_subtotal DECIMAL(10,2) DEFAULT 0.00;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;
        SELECT inv.inventario_stock_actual, pr.producto_precio
          INTO v_stock, v_precio
          FROM producto pr
          INNER JOIN inventario inv ON inv.id_producto = pr.id_producto
         WHERE pr.id_producto = p_id_producto
           AND pr.estado = 1
           FOR UPDATE;

        IF v_stock < p_cantidad THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Stock insuficiente en inventario para realizar la venta.';
        END IF;

        SET v_subtotal = v_precio * p_cantidad;

        INSERT INTO detalle_venta (
            detalle_venta_cantidad, detalle_venta_precio_unitario,
            detalle_venta_subtotal, id_producto, id_venta
        )
        VALUES (p_cantidad, v_precio, v_subtotal, p_id_producto, p_id_venta);

        SET p_id_detalle = LAST_INSERT_ID();

        UPDATE inventario
           SET inventario_stock_actual = inventario_stock_actual - p_cantidad
         WHERE id_producto = p_id_producto;

        INSERT INTO movimiento_inventario (
            movimiento_inventario_tipo, movimiento_inventario_cantidad, motivo, id_producto
        )
        VALUES ('SALIDA', p_cantidad, CONCAT('Venta #', p_id_venta), p_id_producto);

        UPDATE venta
           SET venta_total = (
               SELECT COALESCE(SUM(detalle_venta_subtotal), 0.00)
                 FROM detalle_venta
                WHERE id_venta = p_id_venta
           )
         WHERE id_venta = p_id_venta;

        CALL sp_bitacora_registrar(
            'detalle_venta', 'INSERT',
            CONCAT('Venta #', p_id_venta, ': ', p_cantidad, ' u. producto #', p_id_producto),
            p_id_usuario
        );
    COMMIT;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_detalle_venta_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_detalle_venta_listar`(IN p_id_venta INT)
BEGIN
    SELECT dv.id_detalle_venta,
           dv.id_venta,
           dv.id_producto,
           pr.producto_nombre,
           dv.detalle_venta_cantidad,
           dv.detalle_venta_precio_unitario,
           dv.detalle_venta_subtotal
      FROM detalle_venta dv
      INNER JOIN producto pr ON pr.id_producto = dv.id_producto
     WHERE dv.id_venta = p_id_venta
     ORDER BY dv.id_detalle_venta ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_empleado_actualizar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_empleado_actualizar`(
    IN p_id_empleado INT,
    IN p_num_identidad VARCHAR(15),
    IN p_nombres VARCHAR(45),
    IN p_apellidos VARCHAR(45),
    IN p_fecha_nacimiento DATE,
    IN p_telefono VARCHAR(9),
    IN p_correo VARCHAR(100),
    IN p_id_sexo INT,
    IN p_id_rol INT,
    IN p_especialidad VARCHAR(45),
    IN p_usuario_nombre VARCHAR(50),
    IN p_usuario_contrasena VARCHAR(255)
)
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    UPDATE persona
    SET persona_nombres = TRIM(p_nombres),
        persona_apellidos = TRIM(p_apellidos),
        persona_fecha_nacimiento = p_fecha_nacimiento,
        persona_telefono = TRIM(p_telefono),
        persona_correo = TRIM(p_correo),
        id_sexo = p_id_sexo
    WHERE num_identidad = TRIM(p_num_identidad);

    UPDATE empleado SET id_rol = p_id_rol WHERE id_empleado = p_id_empleado;

    IF p_especialidad IS NOT NULL AND TRIM(p_especialidad) <> '' THEN
        IF EXISTS (SELECT 1 FROM entrenador WHERE id_empleado = p_id_empleado) THEN
            UPDATE entrenador SET entrenador_especialidad = TRIM(p_especialidad), estado = 1 WHERE id_empleado = p_id_empleado;
        ELSE
            INSERT INTO entrenador (entrenador_especialidad, id_empleado, estado) VALUES (TRIM(p_especialidad), p_id_empleado, 1);
        END IF;
    END IF;

    IF p_usuario_nombre IS NOT NULL AND TRIM(p_usuario_nombre) <> '' THEN
        IF EXISTS (SELECT 1 FROM usuario WHERE id_empleado = p_id_empleado) THEN
            IF p_usuario_contrasena IS NOT NULL AND TRIM(p_usuario_contrasena) <> '' THEN
                UPDATE usuario
                SET usuario_nombre = TRIM(p_usuario_nombre),
                    usuario_contrasena = p_usuario_contrasena,
                    estado = 1
                WHERE id_empleado = p_id_empleado;
            ELSE
                UPDATE usuario
                SET usuario_nombre = TRIM(p_usuario_nombre),
                    estado = 1
                WHERE id_empleado = p_id_empleado;
            END IF;
        ELSEIF p_usuario_contrasena IS NOT NULL AND TRIM(p_usuario_contrasena) <> '' THEN
            INSERT INTO usuario (usuario_nombre, usuario_contrasena, id_empleado, estado)
            VALUES (TRIM(p_usuario_nombre), p_usuario_contrasena, p_id_empleado, 1);
        END IF;
    END IF;

    COMMIT;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_empleado_cambiar_estado` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_empleado_cambiar_estado`(
    IN p_id_empleado INT,
    IN p_estado TINYINT
)
BEGIN
    UPDATE empleado SET estado = p_estado WHERE id_empleado = p_id_empleado;
    UPDATE usuario SET estado = p_estado WHERE id_empleado = p_id_empleado;
    UPDATE entrenador SET estado = p_estado WHERE id_empleado = p_id_empleado;

    IF p_estado = 0 THEN
        UPDATE inscripcion_clase ic
        INNER JOIN horario_clase hc ON ic.id_horario_clase = hc.id_horario_clase
        INNER JOIN entrenador en ON hc.id_entrenador = en.id_entrenador
        SET ic.estado = 0
        WHERE en.id_empleado = p_id_empleado AND ic.estado = 1;

        UPDATE horario_clase hc
        INNER JOIN entrenador en ON hc.id_entrenador = en.id_entrenador
        SET hc.estado = 0
        WHERE en.id_empleado = p_id_empleado AND hc.estado = 1;
    END IF;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_empleado_eliminar_logico` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_empleado_eliminar_logico`(IN p_id_empleado INT, IN p_id_usuario_admin INT)
BEGIN
    UPDATE empleado SET estado = 0 WHERE id_empleado = p_id_empleado;
    UPDATE entrenador SET estado = 0 WHERE id_empleado = p_id_empleado;
    UPDATE usuario SET estado = 0 WHERE id_empleado = p_id_empleado;
    CALL sp_bitacora_registrar('empleado', 'ELIMINADO_LOGICO', CONCAT('Desactivación lógica de empleado #', p_id_empleado), p_id_usuario_admin);
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_empleado_insertar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_empleado_insertar`(
    IN p_num_identidad VARCHAR(15),
    IN p_nombres VARCHAR(45),
    IN p_apellidos VARCHAR(45),
    IN p_fecha_nacimiento DATE,
    IN p_telefono VARCHAR(9),
    IN p_correo VARCHAR(100),
    IN p_id_sexo INT,
    IN p_id_rol INT,
    IN p_especialidad VARCHAR(45),
    IN p_usuario_nombre VARCHAR(50),
    IN p_usuario_contrasena VARCHAR(255),
    OUT p_id_empleado INT
)
BEGIN
    DECLARE v_persona_existe INT DEFAULT 0;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT COUNT(*) INTO v_persona_existe FROM persona WHERE num_identidad = TRIM(p_num_identidad);
    IF v_persona_existe = 0 THEN
        INSERT INTO persona (
            num_identidad, persona_nombres, persona_apellidos,
            persona_fecha_nacimiento, persona_telefono, persona_correo, id_sexo, estado
        ) VALUES (
            TRIM(p_num_identidad), TRIM(p_nombres), TRIM(p_apellidos),
            p_fecha_nacimiento, TRIM(p_telefono), TRIM(p_correo), p_id_sexo, 1
        );
    ELSE
        UPDATE persona
        SET persona_nombres = TRIM(p_nombres),
            persona_apellidos = TRIM(p_apellidos),
            persona_fecha_nacimiento = p_fecha_nacimiento,
            persona_telefono = TRIM(p_telefono),
            persona_correo = TRIM(p_correo),
            id_sexo = p_id_sexo,
            estado = 1
        WHERE num_identidad = TRIM(p_num_identidad);
    END IF;

    INSERT INTO empleado (empleado_fecha_contratacion, id_rol, num_identidad, estado)
    VALUES (NOW(), p_id_rol, TRIM(p_num_identidad), 1);
    SET p_id_empleado = LAST_INSERT_ID();

    IF p_especialidad IS NOT NULL AND TRIM(p_especialidad) <> '' THEN
        INSERT INTO entrenador (entrenador_especialidad, id_empleado, estado)
        VALUES (TRIM(p_especialidad), p_id_empleado, 1);
    END IF;

    IF p_usuario_nombre IS NOT NULL AND TRIM(p_usuario_nombre) <> ''
       AND p_usuario_contrasena IS NOT NULL AND TRIM(p_usuario_contrasena) <> '' THEN
        INSERT INTO usuario (usuario_nombre, usuario_contrasena, id_empleado, estado)
        VALUES (TRIM(p_usuario_nombre), p_usuario_contrasena, p_id_empleado, 1);
    END IF;

    COMMIT;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_empleado_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_empleado_listar`(
    IN p_filtro VARCHAR(100),
    IN p_incluir_inactivos TINYINT
)
BEGIN
    SELECT
        e.id_empleado,
        e.empleado_fecha_contratacion,
        e.id_rol,
        r.rol_desc,
        e.num_identidad,
        p.persona_nombres,
        p.persona_apellidos,
        p.persona_fecha_nacimiento,
        p.persona_telefono,
        p.persona_correo,
        p.id_sexo,
        sx.sexo_desc,
        en.id_entrenador,
        en.entrenador_especialidad,
        u.id_usuario,
        u.usuario_nombre,
        e.estado
    FROM empleado e
    INNER JOIN rol r ON e.id_rol = r.id_rol
    INNER JOIN persona p ON e.num_identidad = p.num_identidad
    INNER JOIN sexo sx ON p.id_sexo = sx.id_sexo
    LEFT JOIN entrenador en ON en.id_empleado = e.id_empleado AND en.estado = 1
    LEFT JOIN usuario u ON u.id_empleado = e.id_empleado AND u.estado = 1
    WHERE (p_incluir_inactivos = 1 OR e.estado = 1)
      AND (p_filtro IS NULL OR p_filtro = ''
           OR p.num_identidad LIKE CONCAT('%', p_filtro, '%')
           OR p.persona_nombres LIKE CONCAT('%', p_filtro, '%')
           OR p.persona_apellidos LIKE CONCAT('%', p_filtro, '%')
           OR r.rol_desc LIKE CONCAT('%', p_filtro, '%'))
    ORDER BY e.id_empleado ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_empleado_obtener_foto` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_empleado_obtener_foto`(
    IN p_id_empleado INT
)
BEGIN
    SELECT e.num_identidad, p.persona_foto
    FROM empleado e
    INNER JOIN persona p ON e.num_identidad = p.num_identidad
    WHERE e.id_empleado = p_id_empleado
    LIMIT 1;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_empleado_restaurar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_empleado_restaurar`(IN p_id_empleado INT, IN p_id_usuario_admin INT)
BEGIN
    UPDATE empleado SET estado = 1 WHERE id_empleado = p_id_empleado;
    UPDATE entrenador SET estado = 1 WHERE id_empleado = p_id_empleado;
    UPDATE usuario SET estado = 1 WHERE id_empleado = p_id_empleado;
    CALL sp_bitacora_registrar('empleado', 'RESTAURAR', CONCAT('Restauración de empleado #', p_id_empleado), p_id_usuario_admin);
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_entrenador_listar_activos` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_entrenador_listar_activos`()
BEGIN
    SELECT
        en.id_entrenador,
        en.entrenador_especialidad,
        en.id_empleado,
        CONCAT(p.persona_nombres, ' ', p.persona_apellidos) AS nombre_entrenador
    FROM entrenador en
    INNER JOIN empleado e ON en.id_empleado = e.id_empleado
    INNER JOIN persona p ON e.num_identidad = p.num_identidad
    WHERE en.estado = 1 AND e.estado = 1
    ORDER BY nombre_entrenador ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_horario_clase_actualizar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_horario_clase_actualizar`(
    IN p_id_horario INT,
    IN p_dia_semana VARCHAR(45),
    IN p_hora_inicio TIME,
    IN p_hora_fin TIME,
    IN p_cupo_maximo INT,
    IN p_id_entrenador INT,
    IN p_id_clase INT
)
BEGIN
    UPDATE horario_clase
    SET horario_clase_dia_semana = TRIM(p_dia_semana),
        horario_clase_hora_inicio = p_hora_inicio,
        horario_clase_hora_fin = p_hora_fin,
        horario_clase_cupo_maximo = p_cupo_maximo,
        id_entrenador = p_id_entrenador,
        id_clase = p_id_clase
    WHERE id_horario_clase = p_id_horario;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_horario_clase_cambiar_estado` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_horario_clase_cambiar_estado`(
    IN p_id_horario INT,
    IN p_estado TINYINT
)
BEGIN
    UPDATE horario_clase SET estado = p_estado WHERE id_horario_clase = p_id_horario;

    IF p_estado = 0 THEN
        UPDATE inscripcion_clase SET estado = 0 WHERE id_horario_clase = p_id_horario AND estado = 1;
    END IF;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_horario_clase_eliminar_logico` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_horario_clase_eliminar_logico`(IN p_id_horario INT, IN p_id_usuario INT)
BEGIN
    UPDATE horario_clase SET estado = 0 WHERE id_horario_clase = p_id_horario;
    CALL sp_bitacora_registrar('horario_clase', 'ELIMINADO_LOGICO', CONCAT('Desactivación de horario #', p_id_horario), p_id_usuario);
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_horario_clase_insertar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_horario_clase_insertar`(
    IN p_dia_semana VARCHAR(45),
    IN p_hora_inicio TIME,
    IN p_hora_fin TIME,
    IN p_cupo_maximo INT,
    IN p_id_entrenador INT,
    IN p_id_clase INT,
    OUT p_id_generado INT
)
BEGIN
    INSERT INTO horario_clase (
        horario_clase_dia_semana, horario_clase_hora_inicio, horario_clase_hora_fin,
        horario_clase_cupo_maximo, id_entrenador, id_clase, estado
    ) VALUES (
        TRIM(p_dia_semana), p_hora_inicio, p_hora_fin, p_cupo_maximo, p_id_entrenador, p_id_clase, 1
    );
    SET p_id_generado = LAST_INSERT_ID();
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_horario_clase_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_horario_clase_listar`(IN p_incluir_inactivos TINYINT)
BEGIN
    SELECT
        hc.id_horario_clase,
        hc.horario_clase_dia_semana,
        hc.horario_clase_hora_inicio,
        hc.horario_clase_hora_fin,
        hc.horario_clase_cupo_maximo,
        hc.id_entrenador,
        CONCAT(pe.persona_nombres, ' ', pe.persona_apellidos) AS nombre_entrenador,
        hc.id_clase,
        c.clase_nombre,
        (
            SELECT COUNT(*)
            FROM inscripcion_clase ic
            INNER JOIN socio s ON ic.id_socio = s.id_socio
            WHERE ic.id_horario_clase = hc.id_horario_clase
              AND ic.estado = 1
              AND s.estado = 1
        ) AS inscritos_actuales,
        hc.estado
    FROM horario_clase hc
    INNER JOIN clase c ON hc.id_clase = c.id_clase
    INNER JOIN entrenador en ON hc.id_entrenador = en.id_entrenador
    INNER JOIN empleado e ON en.id_empleado = e.id_empleado
    INNER JOIN persona pe ON e.num_identidad = pe.num_identidad
    WHERE (p_incluir_inactivos = 1 OR (hc.estado = 1 AND c.estado = 1 AND en.estado = 1 AND e.estado = 1))
    ORDER BY hc.id_horario_clase ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_horario_clase_restaurar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_horario_clase_restaurar`(IN p_id_horario INT, IN p_id_usuario INT)
BEGIN
    UPDATE horario_clase SET estado = 1 WHERE id_horario_clase = p_id_horario;
    CALL sp_bitacora_registrar('horario_clase', 'RESTAURAR', CONCAT('Restauración de horario #', p_id_horario), p_id_usuario);
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_inscripcion_clase_cambiar_estado` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_inscripcion_clase_cambiar_estado`(
    IN p_id_inscripcion INT,
    IN p_estado TINYINT
)
BEGIN
    UPDATE inscripcion_clase SET estado = p_estado WHERE id_inscripcion_clase = p_id_inscripcion;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_inscripcion_clase_eliminar_logico` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_inscripcion_clase_eliminar_logico`(IN p_id_inscripcion INT, IN p_id_usuario INT)
BEGIN
    UPDATE inscripcion_clase SET estado = 0 WHERE id_inscripcion_clase = p_id_inscripcion;
    CALL sp_bitacora_registrar('inscripcion_clase', 'ELIMINADO_LOGICO', CONCAT('Baja lógica de inscripción #', p_id_inscripcion), p_id_usuario);
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_inscripcion_clase_insertar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_inscripcion_clase_insertar`(
    IN p_id_horario_clase INT,
    IN p_id_socio INT,
    OUT p_id_generado INT
)
BEGIN
    DECLARE v_cupo INT DEFAULT 0;
    DECLARE v_inscritos INT DEFAULT 0;

    SELECT horario_clase_cupo_maximo INTO v_cupo FROM horario_clase WHERE id_horario_clase = p_id_horario_clase;
    SELECT COUNT(*) INTO v_inscritos FROM inscripcion_clase WHERE id_horario_clase = p_id_horario_clase AND estado = 1;

    IF v_inscritos >= v_cupo THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Cupo máximo alcanzado para este horario de clase';
    END IF;

    IF EXISTS (SELECT 1 FROM inscripcion_clase WHERE id_horario_clase = p_id_horario_clase AND id_socio = p_id_socio) THEN
        UPDATE inscripcion_clase
        SET estado = 1, inscripcion_clase_fecha_inscripcion = CURDATE()
        WHERE id_horario_clase = p_id_horario_clase AND id_socio = p_id_socio;
        SELECT id_inscripcion_clase INTO p_id_generado
        FROM inscripcion_clase
        WHERE id_horario_clase = p_id_horario_clase AND id_socio = p_id_socio LIMIT 1;
    ELSE
        INSERT INTO inscripcion_clase (inscripcion_clase_fecha_inscripcion, id_horario_clase, id_socio, estado)
        VALUES (CURDATE(), p_id_horario_clase, p_id_socio, 1);
        SET p_id_generado = LAST_INSERT_ID();
    END IF;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_inscripcion_clase_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_inscripcion_clase_listar`(IN p_incluir_inactivos TINYINT)
BEGIN
    SELECT
        ic.id_inscripcion_clase,
        ic.inscripcion_clase_fecha_inscripcion,
        ic.id_horario_clase,
        CONCAT(c.clase_nombre, ' (', hc.horario_clase_dia_semana, ' ', TIME_FORMAT(hc.horario_clase_hora_inicio, '%H:%i'), ')') AS horario_desc,
        ic.id_socio,
        CONCAT(p.persona_nombres, ' ', p.persona_apellidos) AS nombre_socio,
        ic.estado
    FROM inscripcion_clase ic
    INNER JOIN horario_clase hc ON ic.id_horario_clase = hc.id_horario_clase
    INNER JOIN clase c ON hc.id_clase = c.id_clase
    INNER JOIN socio s ON ic.id_socio = s.id_socio
    INNER JOIN persona p ON s.num_identidad = p.num_identidad
    WHERE (p_incluir_inactivos = 1 OR (ic.estado = 1 AND s.estado = 1 AND hc.estado = 1 AND c.estado = 1))
    ORDER BY ic.id_inscripcion_clase ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_inscripcion_clase_listar_por_horario` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_inscripcion_clase_listar_por_horario`(IN p_id_horario INT)
BEGIN
    SELECT ic.id_inscripcion_clase,
           ic.inscripcion_clase_fecha_inscripcion,
           ic.id_horario_clase,
           ic.id_socio,
           CONCAT(p.persona_nombres, ' ', p.persona_apellidos) AS nombre_socio,
           ic.estado
      FROM inscripcion_clase ic
      INNER JOIN socio s ON s.id_socio = ic.id_socio
      INNER JOIN persona p ON p.num_identidad = s.num_identidad
     WHERE ic.id_horario_clase = p_id_horario
       AND ic.estado = 1
     ORDER BY ic.id_inscripcion_clase DESC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_inventario_ajustar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_inventario_ajustar`(
    IN p_id_producto INT,
    IN p_tipo VARCHAR(50),
    IN p_cantidad INT,
    IN p_motivo VARCHAR(200),
    IN p_id_usuario INT
)
BEGIN
    DECLARE v_stock INT DEFAULT 0;
    DECLARE v_tipo_norm VARCHAR(50);

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    SET v_tipo_norm = UPPER(TRIM(p_tipo));

    IF p_cantidad IS NULL OR p_cantidad <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La cantidad del ajuste debe ser mayor a 0.';
    END IF;

    IF v_tipo_norm NOT IN ('ENTRADA', 'SALIDA') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Tipo de movimiento inválido. Usa ENTRADA o SALIDA.';
    END IF;

    START TRANSACTION;
        SELECT COALESCE(inventario_stock_actual, 0) INTO v_stock
          FROM inventario
         WHERE id_producto = p_id_producto
         FOR UPDATE;

        IF v_tipo_norm = 'SALIDA' AND v_stock < p_cantidad THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Stock insuficiente para registrar la salida.';
        END IF;

        IF v_tipo_norm = 'ENTRADA' THEN
            UPDATE inventario
               SET inventario_stock_actual = inventario_stock_actual + p_cantidad
             WHERE id_producto = p_id_producto;
        ELSE
            UPDATE inventario
               SET inventario_stock_actual = inventario_stock_actual - p_cantidad
             WHERE id_producto = p_id_producto;
        END IF;

        INSERT INTO movimiento_inventario (
            movimiento_inventario_tipo, movimiento_inventario_cantidad, motivo, id_producto
        ) VALUES (
            v_tipo_norm, p_cantidad, TRIM(p_motivo), p_id_producto
        );

        CALL sp_bitacora_registrar(
            'inventario',
            CONCAT('AJUSTE_', v_tipo_norm),
            CONCAT(v_tipo_norm, ' de ', p_cantidad, ' u. en producto #', p_id_producto, ' — ', TRIM(p_motivo)),
            p_id_usuario
        );
    COMMIT;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_metodo_pago_actualizar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_metodo_pago_actualizar`(
    IN p_id INT,
    IN p_desc VARCHAR(15)
)
BEGIN
    UPDATE metodo_pago SET metodo_pago_desc = TRIM(p_desc) WHERE id_metodo_pago = p_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_metodo_pago_cambiar_estado` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_metodo_pago_cambiar_estado`(
    IN p_id INT,
    IN p_estado TINYINT
)
BEGIN
    UPDATE metodo_pago SET estado = p_estado WHERE id_metodo_pago = p_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_metodo_pago_eliminar_logico` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_metodo_pago_eliminar_logico`(IN p_id INT)
BEGIN
    UPDATE metodo_pago SET estado = 0 WHERE id_metodo_pago = p_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_metodo_pago_insertar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_metodo_pago_insertar`(
    IN p_desc VARCHAR(15),
    OUT p_id_generado INT
)
BEGIN
    INSERT INTO metodo_pago (metodo_pago_desc, estado) VALUES (TRIM(p_desc), 1);
    SET p_id_generado = LAST_INSERT_ID();
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_metodo_pago_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_metodo_pago_listar`(IN p_incluir_inactivos TINYINT)
BEGIN
    SELECT id_metodo_pago, metodo_pago_desc, estado
    FROM metodo_pago
    WHERE (p_incluir_inactivos = 1 OR estado = 1)
    ORDER BY id_metodo_pago ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_metodo_pago_restaurar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_metodo_pago_restaurar`(IN p_id INT)
BEGIN
    UPDATE metodo_pago SET estado = 1 WHERE id_metodo_pago = p_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_movimiento_inventario_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_movimiento_inventario_listar`(IN p_id_producto INT)
BEGIN
    SELECT m.id_movimiento_inventario,
           m.movimiento_inventario_tipo,
           m.movimiento_inventario_cantidad,
           m.movimiento_inventario_fecha,
           m.motivo,
           m.id_producto,
           pr.producto_nombre
      FROM movimiento_inventario m
      INNER JOIN producto pr ON pr.id_producto = m.id_producto
     WHERE p_id_producto IS NULL OR p_id_producto = 0 OR m.id_producto = p_id_producto
     ORDER BY m.movimiento_inventario_fecha DESC, m.id_movimiento_inventario DESC
     LIMIT 150;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_pago_membresia_cambiar_estado` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_pago_membresia_cambiar_estado`(
    IN p_id_pago INT,
    IN p_estado TINYINT
)
BEGIN
    UPDATE pago_membresia SET estado = p_estado WHERE id_pago_membresia = p_id_pago;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_pago_membresia_insertar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_pago_membresia_insertar`(
    IN p_monto DECIMAL(10,2),
    IN p_periodo_pago INT,
    IN p_id_metodo_pago INT,
    IN p_id_membresia INT,
    OUT p_id_generado INT
)
BEGIN
    INSERT INTO pago_membresia (
        pago_membresia_monto, pago_membresia_periodo_pago, id_metodo_pago, id_membresia, estado
    ) VALUES (
        p_monto, p_periodo_pago, p_id_metodo_pago, p_id_membresia, 1
    );
    SET p_id_generado = LAST_INSERT_ID();
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_pago_membresia_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_pago_membresia_listar`(
    IN p_filtro VARCHAR(100),
    IN p_incluir_inactivos TINYINT
)
BEGIN
    SELECT
        pg.id_pago_membresia,
        pg.pago_membresia_monto,
        pg.pago_membresia_fecha_pago,
        pg.pago_membresia_periodo_pago,
        pg.id_metodo_pago,
        mp.metodo_pago_desc,
        pg.id_membresia,
        tm.tipo_membresia_desc,
        CONCAT(p.persona_nombres, ' ', p.persona_apellidos) AS nombre_socio,
        pg.estado
    FROM pago_membresia pg
    INNER JOIN metodo_pago mp ON pg.id_metodo_pago = mp.id_metodo_pago
    INNER JOIN plan_membresia pm ON pg.id_membresia = pm.id_membresia
    INNER JOIN tipo_membresia tm ON pm.id_tipo_membresia = tm.id_tipo_membresia
    INNER JOIN socio s ON pm.id_socio = s.id_socio
    INNER JOIN persona p ON s.num_identidad = p.num_identidad
    WHERE (p_incluir_inactivos = 1 OR pg.estado = 1)
      AND (p_filtro IS NULL OR p_filtro = ''
           OR p.persona_nombres LIKE CONCAT('%', p_filtro, '%')
           OR p.persona_apellidos LIKE CONCAT('%', p_filtro, '%')
           OR mp.metodo_pago_desc LIKE CONCAT('%', p_filtro, '%')
           OR tm.tipo_membresia_desc LIKE CONCAT('%', p_filtro, '%'))
    ORDER BY pg.id_pago_membresia ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_pago_membresia_listar_por_membresia` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_pago_membresia_listar_por_membresia`(IN p_id_membresia INT)
BEGIN
    SELECT pm.id_pago_membresia,
           pm.id_membresia,
           pm.pago_membresia_monto,
           pm.pago_membresia_fecha_pago,
           pm.pago_membresia_periodo_pago,
           pm.id_metodo_pago,
           mp.metodo_pago_desc,
           pm.estado
      FROM pago_membresia pm
      INNER JOIN metodo_pago mp ON mp.id_metodo_pago = pm.id_metodo_pago
     WHERE pm.id_membresia = p_id_membresia
       AND pm.estado = 1
     ORDER BY pm.pago_membresia_fecha_pago DESC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_persona_actualizar_foto` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_persona_actualizar_foto`(
    IN p_num_identidad VARCHAR(15),
    IN p_foto_path VARCHAR(255)
)
BEGIN
    UPDATE persona
    SET persona_foto = NULLIF(TRIM(p_foto_path), '')
    WHERE num_identidad = TRIM(p_num_identidad);
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_persona_listar_fotos` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_persona_listar_fotos`()
BEGIN
    SELECT num_identidad, persona_foto
    FROM persona
    WHERE persona_foto IS NOT NULL
      AND TRIM(persona_foto) <> '';
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_persona_obtener_foto` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_persona_obtener_foto`(
    IN p_num_identidad VARCHAR(15)
)
BEGIN
    SELECT num_identidad, persona_foto
    FROM persona
    WHERE num_identidad = TRIM(p_num_identidad)
    LIMIT 1;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_plan_membresia_actualizar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_plan_membresia_actualizar`(
    IN p_id_membresia INT,
    IN p_id_tipo_membresia INT,
    IN p_fecha_inicio DATE,
    IN p_fecha_fin DATE,
    IN p_id_socio INT
)
BEGIN
    UPDATE plan_membresia
    SET id_tipo_membresia = p_id_tipo_membresia,
        membresia_fecha_inicio = p_fecha_inicio,
        membresia_fecha_fin = p_fecha_fin,
        id_socio = p_id_socio
    WHERE id_membresia = p_id_membresia;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_plan_membresia_cambiar_estado` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_plan_membresia_cambiar_estado`(
    IN p_id_membresia INT,
    IN p_estado TINYINT
)
BEGIN
    UPDATE plan_membresia SET estado = p_estado WHERE id_membresia = p_id_membresia;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_plan_membresia_eliminar_logico` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_plan_membresia_eliminar_logico`(IN p_id_membresia INT, IN p_id_usuario INT)
BEGIN
    UPDATE plan_membresia SET estado = 0 WHERE id_membresia = p_id_membresia;
    CALL sp_bitacora_registrar('plan_membresia', 'ELIMINADO_LOGICO', CONCAT('Cancelación lógica de membresía #', p_id_membresia), p_id_usuario);
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_plan_membresia_insertar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_plan_membresia_insertar`(
    IN p_id_tipo_membresia INT,
    IN p_fecha_inicio DATE,
    IN p_fecha_fin DATE,
    IN p_id_socio INT,
    OUT p_id_generado INT
)
BEGIN
    DECLARE v_dias INT DEFAULT 30;
    DECLARE v_fin DATE;

    IF p_fecha_fin IS NULL THEN
        SELECT tipo_membresia_duracion_dias INTO v_dias
        FROM tipo_membresia WHERE id_tipo_membresia = p_id_tipo_membresia;
        SET v_fin = DATE_ADD(p_fecha_inicio, INTERVAL v_dias DAY);
    ELSE
        SET v_fin = p_fecha_fin;
    END IF;

    INSERT INTO plan_membresia (
        id_tipo_membresia, membresia_fecha_inicio, membresia_fecha_fin, id_socio, estado
    ) VALUES (
        p_id_tipo_membresia, p_fecha_inicio, v_fin, p_id_socio, 1
    );
    SET p_id_generado = LAST_INSERT_ID();
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_plan_membresia_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_plan_membresia_listar`(
    IN p_filtro VARCHAR(100),
    IN p_incluir_inactivos TINYINT
)
BEGIN
    SELECT
        pm.id_membresia,
        pm.id_tipo_membresia,
        tm.tipo_membresia_desc,
        tm.tipo_membresia_precio,
        tm.tipo_membresia_descuento,
        pm.membresia_fecha_inicio,
        pm.membresia_fecha_fin,
        pm.id_socio,
        p.num_identidad,
        CONCAT(p.persona_nombres, ' ', p.persona_apellidos) AS nombre_socio,
        pm.estado,
        DATEDIFF(pm.membresia_fecha_fin, CURDATE()) AS dias_restantes,
        EXISTS (
            SELECT 1
            FROM pago_membresia pg
            WHERE pg.id_membresia = pm.id_membresia
              AND pg.estado = 1
        ) AS pagada
    FROM plan_membresia pm
    INNER JOIN tipo_membresia tm ON pm.id_tipo_membresia = tm.id_tipo_membresia
    INNER JOIN socio s ON pm.id_socio = s.id_socio
    INNER JOIN persona p ON s.num_identidad = p.num_identidad
    WHERE (p_incluir_inactivos = 1 OR (pm.estado = 1 AND s.estado = 1))
      AND (p_filtro IS NULL OR p_filtro = ''
           OR p.num_identidad LIKE CONCAT('%', p_filtro, '%')
           OR p.persona_nombres LIKE CONCAT('%', p_filtro, '%')
           OR p.persona_apellidos LIKE CONCAT('%', p_filtro, '%')
           OR tm.tipo_membresia_desc LIKE CONCAT('%', p_filtro, '%'))
    ORDER BY pm.id_membresia ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_plan_membresia_renovar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_plan_membresia_renovar`(
    IN p_id_membresia INT,
    IN p_id_tipo_membresia INT
)
BEGIN
    DECLARE v_dias INT DEFAULT 30;
    DECLARE v_fin_actual DATE;

    SELECT tipo_membresia_duracion_dias INTO v_dias
    FROM tipo_membresia
    WHERE id_tipo_membresia = p_id_tipo_membresia
    LIMIT 1;

    SELECT membresia_fecha_fin INTO v_fin_actual
    FROM plan_membresia
    WHERE id_membresia = p_id_membresia
    LIMIT 1;

    IF v_fin_actual IS NOT NULL AND v_fin_actual >= CURDATE() THEN
        UPDATE plan_membresia
        SET id_tipo_membresia = p_id_tipo_membresia,
            membresia_fecha_fin = DATE_ADD(v_fin_actual, INTERVAL v_dias DAY),
            estado = 1
        WHERE id_membresia = p_id_membresia;
    ELSE
        UPDATE plan_membresia
        SET id_tipo_membresia = p_id_tipo_membresia,
            membresia_fecha_inicio = CURDATE(),
            membresia_fecha_fin = DATE_ADD(CURDATE(), INTERVAL v_dias DAY),
            estado = 1
        WHERE id_membresia = p_id_membresia;
    END IF;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_plan_membresia_restaurar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_plan_membresia_restaurar`(IN p_id_membresia INT, IN p_id_usuario INT)
BEGIN
    UPDATE plan_membresia SET estado = 1 WHERE id_membresia = p_id_membresia;
    CALL sp_bitacora_registrar('plan_membresia', 'RESTAURAR', CONCAT('Reactivación de membresía #', p_id_membresia), p_id_usuario);
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_producto_actualizar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_producto_actualizar`(
    IN p_id_producto INT,
    IN p_codigo VARCHAR(50),
    IN p_nombre VARCHAR(45),
    IN p_precio DECIMAL(10,2),
    IN p_id_categoria INT,
    IN p_stock_actual INT,
    IN p_stock_minimo INT
)
BEGIN
    DECLARE v_stock_prev INT DEFAULT 0;
    DECLARE v_diff INT DEFAULT 0;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    UPDATE producto
    SET producto_codigo = TRIM(p_codigo),
        producto_nombre = TRIM(p_nombre),
        producto_precio = p_precio,
        id_categoria_producto = p_id_categoria
    WHERE id_producto = p_id_producto;

    SELECT COALESCE(inventario_stock_actual, 0) INTO v_stock_prev
    FROM inventario WHERE id_producto = p_id_producto LIMIT 1;

    IF EXISTS (SELECT 1 FROM inventario WHERE id_producto = p_id_producto) THEN
        UPDATE inventario
        SET inventario_stock_actual = GREATEST(0, p_stock_actual),
            inventario_stock_minimo = GREATEST(0, p_stock_minimo)
        WHERE id_producto = p_id_producto;
    ELSE
        INSERT INTO inventario (inventario_stock_actual, inventario_stock_minimo, id_producto)
        VALUES (GREATEST(0, p_stock_actual), GREATEST(0, p_stock_minimo), p_id_producto);
    END IF;

    SET v_diff = p_stock_actual - v_stock_prev;
    IF v_diff <> 0 THEN
        INSERT INTO movimiento_inventario (
            movimiento_inventario_tipo, movimiento_inventario_cantidad, motivo, id_producto
        ) VALUES (
            IF(v_diff > 0, 'ENTRADA', 'AJUSTE_SALIDA'),
            ABS(v_diff),
            'Ajuste manual desde catálogo de productos',
            p_id_producto
        );
    END IF;

    COMMIT;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_producto_ajustar_stock` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_producto_ajustar_stock`(
    IN p_id_producto INT,
    IN p_tipo VARCHAR(50),
    IN p_cantidad INT,
    IN p_motivo VARCHAR(200),
    IN p_id_usuario INT
)
BEGIN
    DECLARE v_stock INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;
        SELECT inventario_stock_actual INTO v_stock
          FROM inventario
         WHERE id_producto = p_id_producto
           FOR UPDATE;

        IF UPPER(TRIM(p_tipo)) = 'SALIDA' THEN
            IF v_stock < p_cantidad THEN
                SIGNAL SQLSTATE '45000'
                    SET MESSAGE_TEXT = 'Stock insuficiente para registrar la salida de inventario.';
            END IF;
            UPDATE inventario
               SET inventario_stock_actual = inventario_stock_actual - p_cantidad
             WHERE id_producto = p_id_producto;
        ELSE
            UPDATE inventario
               SET inventario_stock_actual = inventario_stock_actual + p_cantidad
             WHERE id_producto = p_id_producto;
        END IF;

        INSERT INTO movimiento_inventario (
            movimiento_inventario_tipo, movimiento_inventario_cantidad, motivo, id_producto
        )
        VALUES (UPPER(TRIM(p_tipo)), p_cantidad, TRIM(p_motivo), p_id_producto);

        CALL sp_bitacora_registrar(
            'inventario', 'UPDATE',
            CONCAT(UPPER(TRIM(p_tipo)), ' de ', p_cantidad, ' u. en producto #', p_id_producto),
            p_id_usuario
        );
    COMMIT;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_producto_cambiar_estado` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_producto_cambiar_estado`(
    IN p_id_producto INT,
    IN p_estado TINYINT
)
BEGIN
    UPDATE producto SET estado = p_estado WHERE id_producto = p_id_producto;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_producto_eliminar_logico` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_producto_eliminar_logico`(IN p_id_producto INT, IN p_id_usuario INT)
BEGIN
    UPDATE producto SET estado = 0 WHERE id_producto = p_id_producto;
    CALL sp_bitacora_registrar('producto', 'ELIMINADO_LOGICO', CONCAT('Desactivación lógica de producto #', p_id_producto), p_id_usuario);
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_producto_insertar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_producto_insertar`(
    IN p_codigo VARCHAR(50),
    IN p_nombre VARCHAR(45),
    IN p_precio DECIMAL(10,2),
    IN p_id_categoria INT,
    IN p_stock_inicial INT,
    IN p_stock_minimo INT,
    OUT p_id_generado INT
)
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    INSERT INTO producto (
        producto_codigo, producto_nombre, producto_precio, id_categoria_producto, estado
    ) VALUES (
        TRIM(p_codigo), TRIM(p_nombre), p_precio, p_id_categoria, 1
    );
    SET p_id_generado = LAST_INSERT_ID();

    INSERT INTO inventario (inventario_stock_actual, inventario_stock_minimo, id_producto)
    VALUES (GREATEST(0, p_stock_inicial), GREATEST(0, p_stock_minimo), p_id_generado);

    IF p_stock_inicial > 0 THEN
        INSERT INTO movimiento_inventario (
            movimiento_inventario_tipo, movimiento_inventario_cantidad, motivo, id_producto
        ) VALUES ('ENTRADA', p_stock_inicial, 'Stock inicial de producto', p_id_generado);
    END IF;

    COMMIT;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_producto_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_producto_listar`(
    IN p_filtro VARCHAR(100),
    IN p_incluir_inactivos TINYINT
)
BEGIN
    SELECT
        pr.id_producto,
        pr.producto_codigo,
        pr.producto_nombre,
        pr.producto_precio,
        pr.id_categoria_producto,
        cp.categoria_producto_nombre,
        COALESCE(inv.inventario_stock_actual, 0) AS stock_actual,
        COALESCE(inv.inventario_stock_minimo, 0) AS stock_minimo,
        pr.estado
    FROM producto pr
    INNER JOIN categoria_producto cp ON pr.id_categoria_producto = cp.id_categoria_producto
    LEFT JOIN inventario inv ON inv.id_producto = pr.id_producto
    WHERE (p_incluir_inactivos = 1 OR pr.estado = 1)
      AND (p_filtro IS NULL OR p_filtro = ''
           OR pr.producto_codigo LIKE CONCAT('%', p_filtro, '%')
           OR pr.producto_nombre LIKE CONCAT('%', p_filtro, '%')
           OR cp.categoria_producto_nombre LIKE CONCAT('%', p_filtro, '%'))
    ORDER BY pr.id_producto ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_producto_restaurar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_producto_restaurar`(IN p_id_producto INT, IN p_id_usuario INT)
BEGIN
    UPDATE producto SET estado = 1 WHERE id_producto = p_id_producto;
    CALL sp_bitacora_registrar('producto', 'RESTAURAR', CONCAT('Restauración de producto #', p_id_producto), p_id_usuario);
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_rol_actualizar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_rol_actualizar`(
    IN p_id_rol INT,
    IN p_rol_desc VARCHAR(20)
)
BEGIN
    UPDATE rol SET rol_desc = TRIM(p_rol_desc) WHERE id_rol = p_id_rol;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_rol_cambiar_estado` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_rol_cambiar_estado`(
    IN p_id_rol INT,
    IN p_estado TINYINT
)
BEGIN
    UPDATE rol SET estado = p_estado WHERE id_rol = p_id_rol;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_rol_eliminar_logico` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_rol_eliminar_logico`(IN p_id INT)
BEGIN
    UPDATE rol SET estado = 0 WHERE id_rol = p_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_rol_insertar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_rol_insertar`(
    IN p_rol_desc VARCHAR(20),
    OUT p_id_generado INT
)
BEGIN
    INSERT INTO rol (rol_desc, estado) VALUES (TRIM(p_rol_desc), 1);
    SET p_id_generado = LAST_INSERT_ID();
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_rol_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_rol_listar`(IN p_incluir_inactivos TINYINT)
BEGIN
    SELECT id_rol, rol_desc, estado
    FROM rol
    WHERE (p_incluir_inactivos = 1 OR estado = 1)
    ORDER BY id_rol ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_rol_restaurar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_rol_restaurar`(IN p_id INT)
BEGIN
    UPDATE rol SET estado = 1 WHERE id_rol = p_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_sexo_actualizar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_sexo_actualizar`(
    IN p_id_sexo INT,
    IN p_sexo_desc VARCHAR(9)
)
BEGIN
    UPDATE sexo SET sexo_desc = TRIM(p_sexo_desc) WHERE id_sexo = p_id_sexo;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_sexo_cambiar_estado` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_sexo_cambiar_estado`(
    IN p_id_sexo INT,
    IN p_estado TINYINT
)
BEGIN
    UPDATE sexo SET estado = p_estado WHERE id_sexo = p_id_sexo;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_sexo_eliminar_logico` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_sexo_eliminar_logico`(IN p_id INT)
BEGIN
    UPDATE sexo SET estado = 0 WHERE id_sexo = p_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_sexo_insertar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_sexo_insertar`(
    IN p_sexo_desc VARCHAR(9),
    OUT p_id_generado INT
)
BEGIN
    INSERT INTO sexo (sexo_desc, estado) VALUES (TRIM(p_sexo_desc), 1);
    SET p_id_generado = LAST_INSERT_ID();
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_sexo_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_sexo_listar`(IN p_incluir_inactivos TINYINT)
BEGIN
    SELECT id_sexo, sexo_desc, estado
    FROM sexo
    WHERE (p_incluir_inactivos = 1 OR estado = 1)
    ORDER BY id_sexo ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_sexo_restaurar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_sexo_restaurar`(IN p_id INT)
BEGIN
    UPDATE sexo SET estado = 1 WHERE id_sexo = p_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_socio_actualizar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_socio_actualizar`(
    IN p_id_socio INT,
    IN p_num_identidad VARCHAR(15),
    IN p_nombres VARCHAR(45),
    IN p_apellidos VARCHAR(45),
    IN p_fecha_nacimiento DATE,
    IN p_telefono VARCHAR(9),
    IN p_correo VARCHAR(100),
    IN p_id_sexo INT,
    IN p_tipo_sangre VARCHAR(5),
    IN p_alergias VARCHAR(100),
    IN p_lesiones VARCHAR(100)
)
BEGIN
    DECLARE v_hist_existe INT DEFAULT 0;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    UPDATE persona
    SET persona_nombres = TRIM(p_nombres),
        persona_apellidos = TRIM(p_apellidos),
        persona_fecha_nacimiento = p_fecha_nacimiento,
        persona_telefono = TRIM(p_telefono),
        persona_correo = TRIM(p_correo),
        id_sexo = p_id_sexo
    WHERE num_identidad = TRIM(p_num_identidad);

    SELECT COUNT(*) INTO v_hist_existe FROM historial_medico WHERE id_socio = p_id_socio;
    IF p_tipo_sangre IS NOT NULL AND TRIM(p_tipo_sangre) <> '' THEN
        IF v_hist_existe > 0 THEN
            UPDATE historial_medico
            SET historial_tipo_sangre = TRIM(p_tipo_sangre),
                historial_alergias = NULLIF(TRIM(p_alergias), ''),
                historial_lesiones = NULLIF(TRIM(p_lesiones), ''),
                estado = 1
            WHERE id_socio = p_id_socio;
        ELSE
            INSERT INTO historial_medico (
                historial_tipo_sangre, historial_alergias, historial_lesiones, id_socio, estado
            ) VALUES (
                TRIM(p_tipo_sangre), NULLIF(TRIM(p_alergias), ''), NULLIF(TRIM(p_lesiones), ''), p_id_socio, 1
            );
        END IF;
    END IF;

    COMMIT;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_socio_cambiar_estado` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_socio_cambiar_estado`(
    IN p_id_socio INT,
    IN p_estado TINYINT
)
BEGIN
    UPDATE socio SET estado = p_estado WHERE id_socio = p_id_socio;
    UPDATE historial_medico SET estado = p_estado WHERE id_socio = p_id_socio;

    IF p_estado = 0 THEN
        UPDATE plan_membresia SET estado = 0 WHERE id_socio = p_id_socio AND estado = 1;
        UPDATE inscripcion_clase SET estado = 0 WHERE id_socio = p_id_socio AND estado = 1;
    END IF;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_socio_eliminar_logico` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_socio_eliminar_logico`(IN p_id_socio INT, IN p_id_usuario INT)
BEGIN
    UPDATE socio SET estado = 0 WHERE id_socio = p_id_socio;
    CALL sp_bitacora_registrar('socio', 'ELIMINADO_LOGICO', CONCAT('Desactivación lógica de socio #', p_id_socio), p_id_usuario);
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_socio_insertar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_socio_insertar`(
    IN p_num_identidad VARCHAR(15),
    IN p_nombres VARCHAR(45),
    IN p_apellidos VARCHAR(45),
    IN p_fecha_nacimiento DATE,
    IN p_telefono VARCHAR(9),
    IN p_correo VARCHAR(100),
    IN p_id_sexo INT,
    IN p_tipo_sangre VARCHAR(5),
    IN p_alergias VARCHAR(100),
    IN p_lesiones VARCHAR(100),
    OUT p_id_socio INT
)
BEGIN
    DECLARE v_persona_existe INT DEFAULT 0;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT COUNT(*) INTO v_persona_existe FROM persona WHERE num_identidad = TRIM(p_num_identidad);
    IF v_persona_existe = 0 THEN
        INSERT INTO persona (
            num_identidad, persona_nombres, persona_apellidos,
            persona_fecha_nacimiento, persona_telefono, persona_correo,
            id_sexo, estado
        ) VALUES (
            TRIM(p_num_identidad), TRIM(p_nombres), TRIM(p_apellidos),
            p_fecha_nacimiento, TRIM(p_telefono), TRIM(p_correo),
            p_id_sexo, 1
        );
    ELSE
        UPDATE persona
        SET persona_nombres = TRIM(p_nombres),
            persona_apellidos = TRIM(p_apellidos),
            persona_fecha_nacimiento = p_fecha_nacimiento,
            persona_telefono = TRIM(p_telefono),
            persona_correo = TRIM(p_correo),
            id_sexo = p_id_sexo,
            estado = 1
        WHERE num_identidad = TRIM(p_num_identidad);
    END IF;

    INSERT INTO socio (num_identidad, estado) VALUES (TRIM(p_num_identidad), 1);
    SET p_id_socio = LAST_INSERT_ID();

    IF p_tipo_sangre IS NOT NULL AND TRIM(p_tipo_sangre) <> '' THEN
        INSERT INTO historial_medico (
            historial_tipo_sangre, historial_alergias, historial_lesiones, id_socio, estado
        ) VALUES (
            TRIM(p_tipo_sangre), NULLIF(TRIM(p_alergias), ''), NULLIF(TRIM(p_lesiones), ''), p_id_socio, 1
        );
    END IF;

    COMMIT;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_socio_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_socio_listar`(
    IN p_filtro VARCHAR(100),
    IN p_incluir_inactivos TINYINT
)
BEGIN
    SELECT
        s.id_socio,
        s.socio_fecha_registro,
        s.estado,
        p.num_identidad,
        p.persona_nombres,
        p.persona_apellidos,
        p.persona_fecha_nacimiento,
        p.persona_telefono,
        p.persona_correo,
        p.id_sexo,
        sx.sexo_desc,
        hm.id_historial,
        hm.historial_tipo_sangre,
        hm.historial_alergias,
        hm.historial_lesiones
    FROM socio s
    INNER JOIN persona p ON s.num_identidad = p.num_identidad
    INNER JOIN sexo sx ON p.id_sexo = sx.id_sexo
    LEFT JOIN historial_medico hm ON hm.id_socio = s.id_socio AND hm.estado = 1
    WHERE (p_incluir_inactivos = 1 OR s.estado = 1)
      AND (p_filtro IS NULL OR p_filtro = ''
           OR p.num_identidad LIKE CONCAT('%', p_filtro, '%')
           OR p.persona_nombres LIKE CONCAT('%', p_filtro, '%')
           OR p.persona_apellidos LIKE CONCAT('%', p_filtro, '%')
           OR p.persona_correo LIKE CONCAT('%', p_filtro, '%')
           OR p.persona_telefono LIKE CONCAT('%', p_filtro, '%'))
    ORDER BY s.id_socio ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_socio_restaurar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_socio_restaurar`(IN p_id_socio INT, IN p_id_usuario INT)
BEGIN
    UPDATE socio SET estado = 1 WHERE id_socio = p_id_socio;
    CALL sp_bitacora_registrar('socio', 'RESTAURAR', CONCAT('Restauración de socio #', p_id_socio), p_id_usuario);
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_tipo_membresia_actualizar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_tipo_membresia_actualizar`(
    IN p_id INT,
    IN p_desc VARCHAR(50),
    IN p_duracion_dias INT,
    IN p_precio DECIMAL(10,2),
    IN p_descuento DECIMAL(10,2)
)
BEGIN
    UPDATE tipo_membresia
    SET tipo_membresia_desc = TRIM(p_desc),
        tipo_membresia_duracion_dias = p_duracion_dias,
        tipo_membresia_precio = p_precio,
        tipo_membresia_descuento = COALESCE(p_descuento, 0.00)
    WHERE id_tipo_membresia = p_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_tipo_membresia_cambiar_estado` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_tipo_membresia_cambiar_estado`(
    IN p_id INT,
    IN p_estado TINYINT
)
BEGIN
    UPDATE tipo_membresia SET estado = p_estado WHERE id_tipo_membresia = p_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_tipo_membresia_eliminar_logico` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_tipo_membresia_eliminar_logico`(IN p_id INT)
BEGIN
    UPDATE tipo_membresia SET estado = 0 WHERE id_tipo_membresia = p_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_tipo_membresia_insertar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_tipo_membresia_insertar`(
    IN p_desc VARCHAR(50),
    IN p_duracion_dias INT,
    IN p_precio DECIMAL(10,2),
    IN p_descuento DECIMAL(10,2),
    OUT p_id_generado INT
)
BEGIN
    INSERT INTO tipo_membresia (
        tipo_membresia_desc,
        tipo_membresia_duracion_dias,
        tipo_membresia_precio,
        tipo_membresia_descuento,
        estado
    ) VALUES (TRIM(p_desc), p_duracion_dias, p_precio, COALESCE(p_descuento, 0.00), 1);
    SET p_id_generado = LAST_INSERT_ID();
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_tipo_membresia_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_tipo_membresia_listar`(IN p_incluir_inactivos TINYINT)
BEGIN
    SELECT
        id_tipo_membresia,
        tipo_membresia_desc,
        tipo_membresia_duracion_dias,
        tipo_membresia_precio,
        tipo_membresia_descuento,
        estado
    FROM tipo_membresia
    WHERE (p_incluir_inactivos = 1 OR estado = 1)
    ORDER BY id_tipo_membresia ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_tipo_membresia_restaurar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_tipo_membresia_restaurar`(IN p_id INT)
BEGIN
    UPDATE tipo_membresia SET estado = 1 WHERE id_tipo_membresia = p_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_usuario_autenticar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_usuario_autenticar`(
    IN p_usuario_nombre VARCHAR(50)
)
BEGIN
    SELECT
        u.id_usuario,
        u.usuario_nombre,
        u.usuario_contrasena,
        u.id_empleado,
        u.estado,
        r.id_rol,
        r.rol_desc,
        CONCAT(p.persona_nombres, ' ', p.persona_apellidos) AS nombre_completo,
        p.persona_correo
    FROM usuario u
    INNER JOIN empleado e ON u.id_empleado = e.id_empleado
    INNER JOIN rol r ON e.id_rol = r.id_rol
    INNER JOIN persona p ON e.num_identidad = p.num_identidad
    WHERE u.usuario_nombre = p_usuario_nombre
      AND u.estado = 1
      AND e.estado = 1
      AND p.estado = 1
    LIMIT 1;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_usuario_login` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_usuario_login`(
    IN p_usuario_nombre VARCHAR(50),
    IN p_contrasena_hash VARCHAR(255)
)
BEGIN
    SELECT u.id_usuario,
           u.usuario_nombre,
           u.id_empleado,
           e.id_rol,
           r.rol_desc,
           CONCAT(p.persona_nombres, ' ', p.persona_apellidos) AS nombre_completo,
           u.estado
      FROM usuario u
      INNER JOIN empleado e ON e.id_empleado = u.id_empleado
      INNER JOIN rol r ON r.id_rol = e.id_rol
      INNER JOIN persona p ON p.num_identidad = e.num_identidad
     WHERE u.usuario_nombre = p_usuario_nombre
       AND u.usuario_contrasena = p_contrasena_hash
       AND u.estado = 1
       AND e.estado = 1
       AND p.estado = 1
     LIMIT 1;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_venta_cambiar_estado` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_venta_cambiar_estado`(
    IN p_id_venta INT,
    IN p_estado TINYINT
)
BEGIN
    UPDATE venta SET estado = p_estado WHERE id_venta = p_id_venta;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_venta_eliminar_logico` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_venta_eliminar_logico`(IN p_id_venta INT, IN p_id_usuario INT)
BEGIN
    DECLARE v_estado_actual TINYINT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;
        SELECT estado INTO v_estado_actual
          FROM venta
         WHERE id_venta = p_id_venta
           FOR UPDATE;

        IF v_estado_actual = 1 THEN
            UPDATE inventario inv
              INNER JOIN detalle_venta dv ON dv.id_producto = inv.id_producto
               SET inv.inventario_stock_actual = inv.inventario_stock_actual + dv.detalle_venta_cantidad
             WHERE dv.id_venta = p_id_venta;

            INSERT INTO movimiento_inventario (
                movimiento_inventario_tipo, movimiento_inventario_cantidad, motivo, id_producto
            )
            SELECT 'ENTRADA', dv.detalle_venta_cantidad,
                   CONCAT('Devolución por anulación de venta #', p_id_venta),
                   dv.id_producto
              FROM detalle_venta dv
             WHERE dv.id_venta = p_id_venta;

            UPDATE venta SET estado = 0 WHERE id_venta = p_id_venta;
            CALL sp_bitacora_registrar('venta', 'ELIMINADO_LOGICO', CONCAT('Anulación lógica de venta #', p_id_venta), p_id_usuario);
        END IF;
    COMMIT;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_venta_insertar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_venta_insertar`(
    IN p_id_empleado INT,
    IN p_id_metodo_pago INT,
    IN p_id_socio INT,
    IN p_id_usuario INT,
    OUT p_id_venta INT
)
BEGIN
    INSERT INTO venta (venta_total, id_empleado, id_metodo_pago, id_socio, estado)
    VALUES (0.00, p_id_empleado, p_id_metodo_pago, NULLIF(p_id_socio, 0), 1);

    SET p_id_venta = LAST_INSERT_ID();
    CALL sp_bitacora_registrar('venta', 'INSERT', CONCAT('Apertura de venta #', p_id_venta), p_id_usuario);
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_venta_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_venta_listar`(
    IN p_filtro VARCHAR(100),
    IN p_incluir_inactivos TINYINT
)
BEGIN
    SELECT
        v.id_venta,
        v.venta_fecha_hora,
        v.venta_total,
        v.id_empleado,
        CONCAT(pe.persona_nombres, ' ', pe.persona_apellidos) AS nombre_empleado,
        v.id_metodo_pago,
        mp.metodo_pago_desc,
        v.id_socio,
        COALESCE(CONCAT(ps.persona_nombres, ' ', ps.persona_apellidos), 'Cliente General') AS nombre_socio,
        v.estado
    FROM venta v
    INNER JOIN empleado e ON v.id_empleado = e.id_empleado
    INNER JOIN persona pe ON e.num_identidad = pe.num_identidad
    INNER JOIN metodo_pago mp ON v.id_metodo_pago = mp.id_metodo_pago
    LEFT JOIN socio s ON v.id_socio = s.id_socio
    LEFT JOIN persona ps ON s.num_identidad = ps.num_identidad
    WHERE (p_incluir_inactivos = 1 OR v.estado = 1)
      AND (p_filtro IS NULL OR p_filtro = ''
           OR pe.persona_nombres LIKE CONCAT('%', p_filtro, '%')
           OR ps.persona_nombres LIKE CONCAT('%', p_filtro, '%')
           OR mp.metodo_pago_desc LIKE CONCAT('%', p_filtro, '%'))
    ORDER BY v.id_venta ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_venta_registrar_simple` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE PROCEDURE `sp_venta_registrar_simple`(
    IN p_id_empleado INT,
    IN p_id_metodo_pago INT,
    IN p_id_socio INT,
    IN p_id_producto INT,
    IN p_cantidad INT,
    OUT p_id_venta INT
)
BEGIN
    DECLARE v_precio DECIMAL(10,2);
    DECLARE v_stock INT DEFAULT 0;
    DECLARE v_subtotal DECIMAL(10,2);
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT producto_precio INTO v_precio FROM producto WHERE id_producto = p_id_producto AND estado = 1;
    SELECT COALESCE(inventario_stock_actual, 0) INTO v_stock FROM inventario WHERE id_producto = p_id_producto FOR UPDATE;

    IF v_stock < p_cantidad THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Stock insuficiente para completar la venta';
    END IF;

    SET v_subtotal = v_precio * p_cantidad;

    INSERT INTO venta (venta_total, id_empleado, id_metodo_pago, id_socio, estado)
    VALUES (v_subtotal, p_id_empleado, p_id_metodo_pago, NULLIF(p_id_socio, 0), 1);
    SET p_id_venta = LAST_INSERT_ID();

    INSERT INTO detalle_venta (
        detalle_venta_cantidad, detalle_venta_precio_unitario, detalle_venta_subtotal, id_producto, id_venta
    ) VALUES (p_cantidad, v_precio, v_subtotal, p_id_producto, p_id_venta);

    UPDATE inventario
    SET inventario_stock_actual = inventario_stock_actual - p_cantidad
    WHERE id_producto = p_id_producto;

    INSERT INTO movimiento_inventario (
        movimiento_inventario_tipo, movimiento_inventario_cantidad, motivo, id_producto
    ) VALUES ('SALIDA', p_cantidad, CONCAT('Venta #', p_id_venta), p_id_producto);

    COMMIT;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-08 13:16:59
