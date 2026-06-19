-- V2_13__advanced_reporting.sql
-- Custom report templates + scheduled reports + feature flags

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.reports.advanced',        true, 'Advanced reporting with custom templates (Phase 3.10).', 'GLOBAL'),
  ('feature.reports.scheduled',       true, 'Scheduled report generation (Phase 3.10).', 'GLOBAL'),
  ('feature.reports.export.csv',      true, 'CSV export for reports (Phase 3.10).', 'GLOBAL'),
  ('feature.reports.export.pdf',      true, 'PDF export for reports (Phase 3.10).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

CREATE TABLE IF NOT EXISTS report_templates (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL,
    created_by UUID NOT NULL,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    data_source VARCHAR(60) NOT NULL,
    filters JSONB,
    columns JSONB,
    sort_by VARCHAR(100),
    sort_order VARCHAR(10) DEFAULT 'ASC',
    is_active BOOLEAN DEFAULT true,
    is_public BOOLEAN DEFAULT false,
    last_run_at TIMESTAMP,
    run_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_rt_company ON report_templates(company_id);
CREATE INDEX IF NOT EXISTS idx_rt_creator ON report_templates(created_by);

CREATE TABLE IF NOT EXISTS scheduled_reports (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    template_id UUID NOT NULL REFERENCES report_templates(id) ON DELETE CASCADE,
    company_id UUID NOT NULL,
    name VARCHAR(200) NOT NULL,
    schedule_cron VARCHAR(100) NOT NULL,
    schedule.timezone VARCHAR(80) DEFAULT 'UTC',
    recipients TEXT,
    format VARCHAR(20) DEFAULT 'CSV',
    is_active BOOLEAN DEFAULT true,
    last_run_at TIMESTAMP,
    next_run_at TIMESTAMP,
    last_status VARCHAR(30),
    last_error TEXT,
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_sr_template ON scheduled_reports(template_id);
CREATE INDEX IF NOT EXISTS idx_sr_company ON scheduled_reports(company_id);
CREATE INDEX IF NOT EXISTS idx_sr_active ON scheduled_reports(is_active, next_run_at);

CREATE TABLE IF NOT EXISTS report_runs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    template_id UUID REFERENCES report_templates(id) ON DELETE SET NULL,
    scheduled_id UUID REFERENCES scheduled_reports(id) ON DELETE SET NULL,
    company_id UUID NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'RUNNING',
    format VARCHAR(20) DEFAULT 'CSV',
    row_count INT DEFAULT 0,
    file_path VARCHAR(500),
    file_size_bytes BIGINT,
    error_message TEXT,
    started_at TIMESTAMP DEFAULT now(),
    completed_at TIMESTAMP,
    triggered_by UUID
);
CREATE INDEX IF NOT EXISTS idx_rr_template ON report_runs(template_id);
CREATE INDEX IF NOT EXISTS idx_rr_company ON report_runs(company_id);
CREATE INDEX IF NOT EXISTS idx_rr_status ON report_runs(status);
