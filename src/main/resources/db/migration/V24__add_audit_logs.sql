CREATE TABLE audit_logs (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  workspace_id UUID NOT NULL,
  actor_id UUID NOT NULL,
  action VARCHAR(60) NOT NULL,
  detail JSONB,
  actor_ip VARCHAR(45),
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_audit_logs_ws_time ON audit_logs(workspace_id, created_at DESC);
-- 보존 기간 90일 — 매일 자정 정리 잡이 삭제
