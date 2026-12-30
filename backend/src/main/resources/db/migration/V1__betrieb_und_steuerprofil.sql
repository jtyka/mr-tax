create table betrieb (
    id           bigint generated always as identity primary key,
    name         text not null,
    steuernummer text
);

create table steuerprofil (
    betrieb_id                 bigint not null references betrieb,
    jahr                       integer not null check (jahr >= 2026),
    besteuerungsart            text not null check (besteuerungsart in ('IST', 'SOLL', 'KLEINUNTERNEHMER')),
    voranmeldung               text not null check (voranmeldung in ('MONATLICH', 'VIERTELJAEHRLICH', 'KEINE')),
    dauerfristverlaengerung    boolean not null default false,
    vorsteuer_in_voranmeldung  boolean not null default false,
    primary key (betrieb_id, jahr)
);

comment on column steuerprofil.vorsteuer_in_voranmeldung is
    'false: Vorsteuer außer § 13b wird erst in der Umsatzsteuererklärung angesetzt';
