CREATE TABLE IF NOT EXISTS transaction
(
    id                text primary key,
    payload           text,
    last_updated_time timestamp with time zone          default now(),
    last_updater_id   int,
    created_time      timestamp with time zone not null default now(),
    creator_id        int
);

CREATE TABLE IF NOT EXISTS application
(
    id                serial primary key,
    type              varchar(32)              not null,
    name              varchar(255)             not null,
    description       text,
    ae_title          varchar(16),
    url               text                     not null,
    authentication    text                   ,
    enabled           boolean                  not null default true,
    config            text,
    last_updated_time timestamp with time zone          default now(),
    last_updater_id   int,
    created_time      timestamp with time zone not null default now(),
    creator_id        int
);
CREATE INDEX idx_application_type ON application (type);

-- queue
CREATE TABLE IF NOT EXISTS event_queue
(
    id                serial primary key,
    transaction_id    text                     not null,
    type              varchar(32)              not null,
    app_id            int                      not null,
    payload           text,
    status            varchar(32)              not null default 'NOT_STARTED',
    num_of_retries    int                      not null default 0,
    scheduled_time    timestamp with time zone not null default now(),
    failed_reason     text,

    last_updated_time timestamp with time zone          default now(),
    last_updater_id   int,
    created_time      timestamp with time zone not null default now(),
    creator_id        int
);
