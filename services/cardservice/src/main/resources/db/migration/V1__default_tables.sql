SET FOREIGN_KEY_CHECKS = 0;



CREATE TABLE IF NOT EXISTS `cards` (
  `id` varchar(255) NOT NULL,
  `account_id` varchar(255) NOT NULL,
  `card_number` varchar(255) NOT NULL,
  `number_index` varchar(255) NOT NULL,
  `status` varchar(45) NOT NULL,
  `issued_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `version` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idcards_UNIQUE` (`id`),
  UNIQUE KEY `number_index_UNIQUE` (`number_index`),
  KEY `fk_cards_account_id_idx` (`account_id`),
  CONSTRAINT `fk_cards_account_id_id` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`id`)

);

CREATE TABLE IF NOT EXISTS `card_credentials` (
  `id` varchar(255) NOT NULL,
  `expiry` timestamp NOT NULL,
  `ccv` varchar(255) NOT NULL,
  `encrypt_version` BIGINT NOT NULL,
  `version` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idcard_credentials_UNIQUE` (`id`),
  KEY `fk_card_credentials_card_id_idx` (`id`),
  CONSTRAINT `fk_card_credentials_card_id` FOREIGN KEY (`id`) REFERENCES `cards` (`id`)

);



SET FOREIGN_KEY_CHECKS = 1;