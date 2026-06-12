CREATE TABLE position_templates (
  id BIGINT PRIMARY KEY,
  position_code VARCHAR(100) NOT NULL,
  template_name VARCHAR(255),
  weight_config JSON NOT NULL,
  description TEXT,
  enabled BOOLEAN DEFAULT TRUE,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_position_templates_position_code (position_code),
  INDEX idx_position_templates_enabled (enabled)
);

CREATE TABLE comparison_reports (
  id BIGINT PRIMARY KEY,
  competition_id BIGINT NULL,
  left_team_id BIGINT NULL,
  right_team_id BIGINT NULL,
  position VARCHAR(100),
  left_player_id BIGINT NULL,
  right_player_id BIGINT NULL,
  left_score DECIMAL(5,2),
  right_score DECIMAL(5,2),
  conclusion VARCHAR(500),
  detail_payload JSON,
  generated_at DATETIME,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_comparison_reports_competition_id (competition_id),
  INDEX idx_comparison_reports_teams (left_team_id, right_team_id),
  INDEX idx_comparison_reports_position (position),
  INDEX idx_comparison_reports_generated_at (generated_at)
);
