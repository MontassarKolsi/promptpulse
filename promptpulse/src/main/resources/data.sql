-- PromptPulse seed data (safe to re-run: guarded with INSERT IGNORE)
-- Engineers
INSERT IGNORE INTO engineers (id, full_name, team, monthly_token_limit, active) VALUES
  (1, 'Nour Ben Salem', 'Platform', 10000, 1),
  (2, 'Yassine Trabelsi', 'Data', 16000, 1),
  (3, 'Meriem Jlassi', 'Security', 8000, 1);

-- AI models
INSERT IGNORE INTO llm_models (id, provider, model_name, active) VALUES
  (1, 'OpenAI', 'ChatGPT', 1),
  (2, 'Anthropic', 'Claude', 1),
  (3, 'DeepSeek', 'DeepSeek', 1);

-- Engineer → model access
INSERT IGNORE INTO engineer_models (engineer_id, model_id) VALUES
  (1, 1), (1, 2), (2, 2), (3, 3), (3, 2);

-- Usage logs (current month so quotas are meaningful)
INSERT IGNORE INTO usage_logs
  (id, engineer_id, model_id, input_tokens, output_tokens, purpose, used_at) VALUES
  (1, 1, 1, 4000, 1000, 'Code review',     NOW()),
  (2, 1, 2, 1500,  500, 'Documentation',   NOW()),
  (3, 2, 2, 3000, 1000, 'Log analysis',    NOW()),
  (4, 3, 3, 3000, 1000, 'Security audit',  NOW()),
  (5, 3, 2, 3000, 1000, 'Incident summary', NOW());