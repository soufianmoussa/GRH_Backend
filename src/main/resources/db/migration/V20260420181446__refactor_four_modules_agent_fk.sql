-- 1. Add agent_id columns
ALTER TABLE anciennetes ADD COLUMN agent_id BIGINT;
ALTER TABLE communications ADD COLUMN agent_id BIGINT;
ALTER TABLE services_anterieurs ADD COLUMN agent_id BIGINT;
ALTER TABLE avancements ADD COLUMN agent_id BIGINT;

-- 2. Migrate data by matching matricule
UPDATE anciennetes a SET agent_id = ag.id FROM agent ag WHERE a.matricule = ag.matricule;
UPDATE communications c SET agent_id = ag.id FROM agent ag WHERE c.matricule = ag.matricule;
UPDATE services_anterieurs sa SET agent_id = ag.id FROM agent ag WHERE sa.matricule = ag.matricule;
UPDATE avancements av SET agent_id = ag.id FROM agent ag WHERE av.matricule = ag.matricule;

-- 3. Enforce NOT NULL on agent_id
ALTER TABLE anciennetes ALTER COLUMN agent_id SET NOT NULL;
ALTER TABLE communications ALTER COLUMN agent_id SET NOT NULL;
ALTER TABLE services_anterieurs ALTER COLUMN agent_id SET NOT NULL;
ALTER TABLE avancements ALTER COLUMN agent_id SET NOT NULL;

-- 4. Add foreign key constraints
ALTER TABLE anciennetes ADD CONSTRAINT fk_anciennetes_agent FOREIGN KEY (agent_id) REFERENCES agent(id);
ALTER TABLE communications ADD CONSTRAINT fk_communications_agent FOREIGN KEY (agent_id) REFERENCES agent(id);
ALTER TABLE services_anterieurs ADD CONSTRAINT fk_services_anterieurs_agent FOREIGN KEY (agent_id) REFERENCES agent(id);
ALTER TABLE avancements ADD CONSTRAINT fk_avancements_agent FOREIGN KEY (agent_id) REFERENCES agent(id);

-- 5. Drop the old matricule columns
ALTER TABLE anciennetes DROP COLUMN matricule;
ALTER TABLE communications DROP COLUMN matricule;
ALTER TABLE services_anterieurs DROP COLUMN matricule;
ALTER TABLE avancements DROP COLUMN matricule;
