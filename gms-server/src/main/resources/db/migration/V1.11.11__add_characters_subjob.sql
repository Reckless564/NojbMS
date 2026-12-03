ALTER TABLE characters
    ADD COLUMN subjob int NOT NULL DEFAULT 0 COMMENT '子职业标记，暗影双刀=1(Dual Blade sub job flag)' AFTER job;
