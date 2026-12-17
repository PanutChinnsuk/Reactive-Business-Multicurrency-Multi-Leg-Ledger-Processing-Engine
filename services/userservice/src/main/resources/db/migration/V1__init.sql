SET FOREIGN_KEY_CHECKS = 0;


CREATE TABLE IF NOT EXISTS `user_credential_profiles` (
  `id` varchar(255) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `pin_hash` varchar(255) DEFAULT NULL,
  `recovery_password_hash` varchar(255) DEFAULT NULL,
  `version` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id_UNIQUE` (`id`),
  CONSTRAINT `fk_user_credential_profiles_user_id` FOREIGN KEY (`id`) REFERENCES `users` (`id`)
);

CREATE TABLE IF NOT EXISTS `user_profiles` (
  `id` varchar(255) NOT NULL,
  `username` varchar(255) NOT NULL,
  `version` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id_UNIQUE` (`id`),
  UNIQUE KEY `username_UNIQUE` (`username`),
  CONSTRAINT `fk_user_profiles_user_id` FOREIGN KEY (`id`) REFERENCES `users` (`id`)
);

LOCK TABLES `user_profiles` WRITE;

INSERT IGNORE INTO `user_profiles` VALUES ('TEST','TEST',0);

UNLOCK TABLES;



CREATE TABLE IF NOT EXISTS `user_role_list` (
  `id` varchar(255) NOT NULL,
  `role_enum` varchar(45) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `role_UNIQUE` (`role_enum`)
);



LOCK TABLES `user_role_list` WRITE;

INSERT IGNORE INTO `user_role_list` VALUES ('bab1d343-acce-4065-ad9d-492742bd285c','ADMINISTRATOR'),('d5822698-2288-4c78-aba3-6d2ccbd0abbc','REGISTRATOR'),('86e008b7-0873-4ad2-9a28-7f9cafd38680','USER');

UNLOCK TABLES;



CREATE TABLE IF NOT EXISTS `user_roles` (
  `id` varchar(255) NOT NULL,
  `user_id` varchar(255) NOT NULL,
  `user_role_list_element_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_role_id_UNIQUE` (`id`),
  KEY `fk_user_roles_user_id_idx` (`user_id`),
  KEY `fk_user_roles_user_role_enum_id_idx` (`user_role_list_element_id`),
  CONSTRAINT `fk_user_roles_user_id` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  CONSTRAINT `fk_user_roles_user_role_list_element_id` FOREIGN KEY (`user_role_list_element_id`) REFERENCES `user_role_list` (`id`)
);




CREATE TABLE IF NOT EXISTS `users` (
  `id` varchar(255) NOT NULL,
  `status` varchar(45) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `version` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id_UNIQUE` (`id`)
);


LOCK TABLES `users` WRITE;

INSERT IGNORE INTO `users` VALUES ('TEST','ACTIVE','2026-03-04 13:30:09',0);

UNLOCK TABLES;




SET FOREIGN_KEY_CHECKS = 1;