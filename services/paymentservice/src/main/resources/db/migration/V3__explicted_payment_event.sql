
ALTER TABLE payment_events
ADD topic_type varchar(45);

ALTER TABLE payment_events
ADD kafka_worker varchar(45);