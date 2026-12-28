create table expense_groups (
    id bigint generated always as identity primary key,
    name varchar(100) not null
);

create table members (
    id bigint generated always as identity primary key,
    group_id bigint not null references expense_groups(id) on delete cascade,
    name varchar(100) not null
);

create table expenses (
    id bigint generated always as identity primary key,
    group_id bigint not null references expense_groups(id) on delete cascade,
    paid_by bigint not null references members(id),
    description varchar(200) not null,
    amount numeric(10,2) not null check (amount > 0)
);

create table expense_shares (
    id bigint generated always as identity primary key,
    expense_id bigint not null references expenses(id) on delete cascade,
    member_id bigint not null references members(id),
    amount numeric(10,2) not null check (amount >= 0),
    unique (expense_id, member_id)
);

alter table expense_groups add column code varchar(10) unique, add column created_at timestamp;
update expense_groups set code = 'G' || id where code is null;
alter table expense_groups alter column code set not null;