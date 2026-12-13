--liquibase formatted sql
--changeset hr:request-manager-review
alter table hr_period_request add column manager_id uuid references hr_employee(id);
alter table hr_period_request add column manager_reviewed_at timestamptz;
create index hr_request_manager on hr_period_request(manager_id);
