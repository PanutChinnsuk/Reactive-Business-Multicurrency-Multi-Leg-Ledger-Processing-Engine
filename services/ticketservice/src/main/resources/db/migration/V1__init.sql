SET FOREIGN_KEY_CHECKS = 0;




CREATE TABLE IF NOT EXISTS `tickets` (
  `id` varchar(255) NOT NULL,
  `customer_id` varchar(255) NOT NULL,
  `type` varchar(45) NOT NULL,
  `status` varchar(45) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `version` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idtickets_UNIQUE` (`id`),
  KEY `fk_tickets_customer_id_idx` (`customer_id`),
  CONSTRAINT `fk_tickets_customer_id_idx` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`)

);



SET FOREIGN_KEY_CHECKS = 1;