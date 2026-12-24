
CREATE TABLE IF NOT EXISTS `payment_events` (
  `id` varchar(255) NOT NULL,
  `principal_account_id` varchar(45) NOT NULL,
  `target_account_id` varchar(255) NOT NULL,
  `amount` decimal(19,4) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`),

  KEY `fk_payment_requests_principal_account_id_idx` (`principal_account_id`),
  KEY `fk_payment_requests_target_account_id_idx` (`target_account_id`),
  CONSTRAINT `fk_payment_requests_principal_account_id_idx` FOREIGN KEY (`principal_account_id`) REFERENCES `accounts` (`id`),
  CONSTRAINT `fk_payment_requests_target_account_id_idx` FOREIGN KEY (`target_account_id`) REFERENCES `accounts` (`id`)
);