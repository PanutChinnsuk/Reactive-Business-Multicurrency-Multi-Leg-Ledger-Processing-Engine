
CREATE TABLE IF NOT EXISTS `payment_service_idempotency` (
  `id` varchar(255) NOT NULL,
  `content` json NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`)
);