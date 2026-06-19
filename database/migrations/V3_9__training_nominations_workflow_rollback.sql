DROP TABLE IF EXISTS training_nominations;
DELETE FROM feature_flags WHERE flag_key = 'feature.training.nominations';
