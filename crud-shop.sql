drop database if exists shop_crud;

CREATE DATABASE shop_crud CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

use shop_crud;

CREATE TABLE users(
                      id int auto_increment primary key,
                      username varchar(50) UNIQUE  not null,
                      pwd varchar(500) not null,
                      birthday  date not null,
                      city varchar(50) not null
);

CREATE TABLE roles (
                       id	 smallint auto_increment primary key,
                       user_id int not null,
                       role_name varchar(50) not null,
                       constraint fk_user_id foreign key (user_id) references users(id) on delete cascade
);

CREATE TABLE carts(
                      id int auto_increment primary key,
                      product_name varchar(100) not null,
                      product_price decimal(15,2) not null,
                      qty int not null,
                      user_id int not null,
                      constraint fk_cr_user_id foreign key (user_id) references users(id) on delete cascade
);