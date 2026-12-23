

CREATE TABLE IF NOT EXISTS `transaction_service_audits` (
  `id` varchar(255) NOT NULL,
  `by_user` varchar(255) NOT NULL,
  `operation` varchar(100) NOT NULL,
  `at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`)

);