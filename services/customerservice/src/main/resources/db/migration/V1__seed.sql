SET FOREIGN_KEY_CHECKS = 0;


CREATE TABLE IF NOT EXISTS `customer_contact_verification_codes` (
  `id` varchar(255) NOT NULL,
  `customer_id` varchar(255) NOT NULL,
  `code` varchar(45) NOT NULL,
  `verifying_contact_type` varchar(45) NOT NULL,
  `verifying` varchar(255) NOT NULL,
  `expires_at` timestamp NOT NULL,
  `revoked` tinyint(1) NOT NULL,
  `version` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`),
  UNIQUE KEY `customer_contact_verification_codescol_UNIQUE` (`code`),
  KEY `fk_customer_contact_verification_codes_customer_Id_idx` (`customer_id`),
  CONSTRAINT `fk_customer_contact_verification_codes_customer_Id` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`)
);




CREATE TABLE IF NOT EXISTS `customer_emails` (
  `id` varchar(255) NOT NULL,
  `email` varchar(255) NOT NULL,
  `verified` tinyint(1) NOT NULL,
  `version` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `customer_id_UNIQUE` (`id`),
  UNIQUE KEY `email_UNIQUE` (`email`),
  CONSTRAINT `fk_customer_emails_customer_id` FOREIGN KEY (`id`) REFERENCES `customers` (`id`)
);

LOCK TABLES `customer_emails` WRITE;

INSERT IGNORE INTO `customer_emails` VALUES ('TEST','TEST@gmail.com',0,0);

UNLOCK TABLES;


CREATE TABLE IF NOT EXISTS `customer_phones` (
  `id` varchar(255) NOT NULL,
  `phone` varchar(50) NOT NULL,
  `verified` tinyint(1) NOT NULL,
  `version` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `phone_UNIQUE` (`phone`),
  CONSTRAINT `fk_customer_phones_customer_id` FOREIGN KEY (`id`) REFERENCES `customers` (`id`)
);

LOCK TABLES `customer_phones` WRITE;

INSERT IGNORE INTO `customer_phones` VALUES ('TEST','TEST',0,0);

UNLOCK TABLES;





CREATE TABLE IF NOT EXISTS `customer_profiles` (
  `id` varchar(255) NOT NULL,
  `firstname` varchar(100) NOT NULL,
  `lastname` varchar(100) NOT NULL,
  `address` varchar(255) NOT NULL,
  `age` int NOT NULL,
  `gender` varchar(45) NOT NULL,
  `citizen_id` varchar(100) NOT NULL,
  `version` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `customer_id_UNIQUE` (`id`),
  CONSTRAINT `fk_customer_profiles_customer_id` FOREIGN KEY (`id`) REFERENCES `customers` (`id`)
);


LOCK TABLES `customer_profiles` WRITE;

INSERT IGNORE INTO `customer_profiles` VALUES ('TEST','TEST','TEST','TEST',20,'MALE','TEST',0);

UNLOCK TABLES;


CREATE TABLE IF NOT EXISTS `customer_type_list` (
  `id` varchar(255) NOT NULL,
  `type_enum` varchar(45) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`),
  UNIQUE KEY `type_enum_UNIQUE` (`type_enum`)
);

LOCK TABLES `customer_type_list` WRITE;

INSERT IGNORE INTO `customer_type_list` VALUES ('1c95b5e5-ed25-48ec-92d3-4b3da21451d8','REGULAR');

UNLOCK TABLES;




CREATE TABLE IF NOT EXISTS `customer_types` (
  `id` varchar(255) NOT NULL,
  `customer_id` varchar(255) NOT NULL,
  `customer_type_list_element_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`),
  KEY `fk_customer_types_customer_id_idx` (`customer_id`),
  KEY `fk_customer_types_customer_type_enum_id_idx` (`customer_type_list_element_id`),
  CONSTRAINT `fk_customer_types_customer_id` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`),
  CONSTRAINT `fk_customer_types_customer_type_list_element_id` FOREIGN KEY (`customer_type_list_element_id`) REFERENCES `customer_type_list` (`id`)
);


CREATE TABLE IF NOT EXISTS `customer_user_activation_codes` (
  `id` varchar(255) NOT NULL,
  `customer_id` varchar(255) NOT NULL,
  `code` varchar(255) NOT NULL,
  `expires_at` timestamp NOT NULL,
  `version` bigint NOT NULL,
  `revoked` tinyint(1) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `code_UNIQUE` (`code`),
  KEY `fk_customer_user_activation_codes_customer_id_idx` (`customer_id`),
  CONSTRAINT `fk_customer_user_activation_codes_customer_id` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`)
);


CREATE TABLE IF NOT EXISTS `customers` (
  `id` varchar(255) NOT NULL,
  `user_id` varchar(255) DEFAULT NULL,
  `status` varchar(45) NOT NULL,
  `version` bigint NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`),
  KEY `fk_customers_user_id_idx` (`user_id`),
  CONSTRAINT `fk_customers_user_id` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
);

LOCK TABLES `customers` WRITE;

INSERT IGNORE INTO `customers` VALUES ('TEST','TEST','ACTIVE_WITH_USER',0,'2026-03-04 13:30:09');

UNLOCK TABLES;



SET FOREIGN_KEY_CHECKS = 1;