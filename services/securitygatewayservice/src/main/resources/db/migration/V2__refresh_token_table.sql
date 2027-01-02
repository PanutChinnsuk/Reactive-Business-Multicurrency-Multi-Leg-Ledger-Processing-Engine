SET FOREIGN_KEY_CHECKS = 0;


CREATE TABLE IF NOT EXISTS `security_access_refresh_sessions` (
  `id` varchar(255) NOT NULL,
  `session_id` varchar(255) NOT NULL,
  `user_id` varchar(255) NOT NULL,
  `revoked` tinyint(1) NOT NULL,
  `expires_at` timestamp NOT NULL,
  `version` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`),
  KEY `fk_security_access_refresh_sessions_user_id_idx` (`user_id`),
  KEY `fk_security_access_refresh_sessions_session_id_idx` (`session_id`),
  CONSTRAINT `fk_security_access_refresh_sessions_user_id_id` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  CONSTRAINT `fk_security_access_refresh_sessions_session_id_id` FOREIGN KEY (`session_id`) REFERENCES `security_access_sessions` (`id`)
);




SET FOREIGN_KEY_CHECKS = 1;