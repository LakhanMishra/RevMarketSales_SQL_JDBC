create database if not exists revmarket;
use revmarket;

create table if not exists city (
  id bigint primary key auto_increment,
  name varchar(255) not null unique
);

create table if not exists branch (
  id bigint primary key auto_increment,
  code varchar(50) not null unique,
  city_id bigint not null,
  constraint fk_branch_city foreign key (city_id) references city(id)
);

create table if not exists customer (
  id bigint primary key auto_increment,
  cust_code varchar(100) not null unique,
  type enum('Member','Normal') not null,
  gender enum('Male','Female') not null
);

create table if not exists product_line (
  id bigint primary key auto_increment,
  name varchar(255) not null unique
);

create table if not exists product (
  id bigint primary key auto_increment,
  sku varchar(100) not null unique,
  name varchar(255) not null,
  product_line_id bigint not null,
  unit_price decimal(12,2) not null,
  cogs_unit decimal(12,2) not null,
  constraint fk_product_pl foreign key (product_line_id) references product_line(id)
);

create table if not exists sale (
  id bigint primary key auto_increment,
  invoice_id varchar(100) not null,
  branch_id bigint not null,
  customer_id bigint not null,
  product_id bigint not null,
  quantity int not null,
  unit_price decimal(12,2) not null,
  discount_pct decimal(5,2) not null default 0,
  tax decimal(12,2) not null,
  total decimal(12,2) not null,
  cogs decimal(12,2) not null,
  gross_income decimal(12,2) as (total - cogs) stored,
  rating decimal(3,1),
  payment_method enum('Cash','Credit card','Ewallet') not null,
  sold_at datetime not null,
  constraint fk_sale_branch foreign key (branch_id) references branch(id),
  constraint fk_sale_customer foreign key (customer_id) references customer(id),
  constraint fk_sale_product foreign key (product_id) references product(id)
);

create index idx_sale_branch on sale(branch_id);
create index idx_sale_sold_at on sale(sold_at);
create index idx_sale_product on sale(product_id);
create index idx_sale_payment on sale(payment_method);
create index idx_sale_branch_time on sale(branch_id, sold_at);
