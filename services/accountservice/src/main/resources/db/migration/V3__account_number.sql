
ALTER TABLE account_profiles
ADD account_number varchar(255) NOT NULL;

UPDATE account_profiles
SET account_number = FLOOR(1000000000 + RAND() * 9000000000)
WHERE account_number IS NULL OR account_number = '' OR account_number = ' ';

ALTER TABLE account_profiles
ADD CONSTRAINT uq_account_number UNIQUE (account_number);