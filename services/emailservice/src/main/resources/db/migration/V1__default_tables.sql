SET FOREIGN_KEY_CHECKS = 0;



CREATE TABLE IF NOT EXISTS `email_events` (
  `id` varchar(255) NOT NULL,
  `to_email` varchar(255) NOT NULL,
  `content` JSON NOT NULL,
  `expires_at` timestamp NOT NULL,
  `status` varchar(45) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idemail_events_UNIQUE` (`id`)
);

SET FOREIGN_KEY_CHECKS = 1;