-- =====================================================
-- V2_1__attendance_rules.sql (Phase 2.2)
-- Configurable Attendance Rules Engine
-- =====================================================
-- Per-employee shift assignment (default = employee.companyId.default shift)
CREATE TABLE IF NOT EXISTS shift_assignments (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  employee_id       UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
  shift_id          UUID NOT NULL REFERENCES shifts(id) ON DELETE RESTRICT,
  effective_from    DATE NOT NULL,
  effective_to      DATE,
  reason            TEXT,
  created_by        UUID,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_shift_assign UNIQUE (employee_id, effective_from)
);
CREATE INDEX IF NOT EXISTS idx_shift_assign_emp ON shift_assignments(employee_id, effective_to);

-- Overtime rules: rate, daily cap, weekly cap, requires approval
CREATE TABLE IF NOT EXISTS overtime_rules (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id        UUID REFERENCES companies(id) ON DELETE CASCADE,
  name              VARCHAR(120) NOT NULL,
  rule_type         VARCHAR(30) NOT NULL,         -- FLAT_RATE | MULTIPLIER | COMBO
  flat_rate_per_hr  NUMERIC(10,2),                 -- e.g. 200 INR
  multiplier        NUMERIC(4,2),                  -- e.g. 1.50
  daily_cap_minutes INTEGER       DEFAULT 240,
  weekly_cap_minutes INTEGER      DEFAULT 1200,
  requires_approval BOOLEAN       DEFAULT true,
  is_active         BOOLEAN       DEFAULT true,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_overtime_type CHECK (rule_type IN ('FLAT_RATE','MULTIPLIER','COMBO'))
);

-- Geo-fence zones for site check-in (optional, MVP stub)
CREATE TABLE IF NOT EXISTS geo_fence_zones (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id        UUID REFERENCES companies(id) ON DELETE CASCADE,
  name              VARCHAR(120) NOT NULL,
  latitude          NUMERIC(10,6) NOT NULL,
  longitude         NUMERIC(10,6) NOT NULL,
  radius_meters     INTEGER NOT NULL DEFAULT 150,
  is_active         BOOLEAN NOT NULL DEFAULT true,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_geo_fence_company ON geo_fence_zones(company_id, is_active);

-- Late-coming policy: penalty minutes & auto-deduction rule
CREATE TABLE IF NOT EXISTS late_policies (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id        UUID REFERENCES companies(id) ON DELETE CASCADE,
  name              VARCHAR(120) NOT NULL,
  grace_minutes     INTEGER NOT NULL DEFAULT 15,
  penalty_per_occurrence NUMERIC(10,2) DEFAULT 0,
  max_occurrences_per_month INTEGER DEFAULT 3,
  is_active         BOOLEAN NOT NULL DEFAULT true,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Feature flags
INSERT INTO feature_flags (flag_key, is_enabled, description, scope)
VALUES
  ('feature.attendance.shifts',   true, 'Per-employee shift assignment + late-grace rule (Phase 2.2).', 'GLOBAL'),
  ('feature.attendance.overtime', true, 'Overtime rule configuration and daily/weekly caps (Phase 2.2).', 'GLOBAL'),
  ('feature.attendance.geo_fence',true, 'Geo-fence zone stub for site check-in (Phase 2.2).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;
