-- V2_6__recruitment_enhancements.sql rollback
DROP TABLE IF EXISTS offer_letters CASCADE;
DROP TABLE IF EXISTS candidate_pipelines CASCADE;
DROP TABLE IF EXISTS job_postings CASCADE;

DELETE FROM feature_flags WHERE flag_key IN (
  'feature.recruitment.pipeline',
  'feature.recruitment.postings',
  'feature.recruitment.offers'
);
