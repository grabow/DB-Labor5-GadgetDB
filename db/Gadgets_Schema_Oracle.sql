create table users (
    email varchar2(100),
    passwd varchar2(100)
);

create table gadgets (
    url varchar2(1000),
    email varchar2(100) not null,
    keywords varchar2(400),
    description varchar2(2000),
    cover blob
);

create table bewertung (
    email varchar2(100),
    url varchar2(1000),
    gefallen integer,
    kommentar varchar2(100)
);

alter table users add constraint pk_users primary key (email);
alter table gadgets add constraint pk_gadgets primary key (url);
alter table bewertung add constraint pk_bewertung primary key (email, url);

alter table bewertung add constraint fk_bewertung1 foreign key (url) references gadgets(url) on delete cascade;
alter table bewertung add constraint fk_bewertung2 foreign key (email) references users(email) on delete cascade;
alter table gadgets add constraint fk_gadget foreign key (email) references users(email);
