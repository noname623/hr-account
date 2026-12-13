--liquibase formatted sql
--changeset hr:period-requests
create table hr_period_request (
 id uuid primary key, kind varchar(12) not null check (kind in ('sickLeave','absence')),
 employee_id uuid not null references hr_employee(id), submitted_by varchar(255) not null,
 start_date date not null, end_date date, description text, created_at timestamptz not null default now(),
 decision varchar(12) not null default 'pending' check (decision in ('pending','approved','rejected')),
 reviewed_by varchar(255), reviewed_at timestamptz
);
create index hr_request_kind_employee on hr_period_request(kind,employee_id);
create table hr_request_document (
 id uuid primary key, request_id uuid not null references hr_period_request(id),
 filename text not null, content bytea not null
);
create index hr_request_document_parent on hr_request_document(request_id);
