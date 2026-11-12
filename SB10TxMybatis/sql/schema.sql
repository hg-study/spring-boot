-- =======================================
-- 테스트 DB 스키마
-- DataSource 실습에서 사용하는 testdb 의 테이블
-- =======================================

create database if not exists testdb;
use testdb;

-- 메모 테이블. id 는 자동 증가 (insert 할 때 null 을 넣으면 번호가 붙음)
create table if not exists tbl_memo(
    id bigint primary key auto_increment,
    title varchar(255),
    writer varchar(100),
    text varchar(1000),
    createAt datetime
);

-- 도서 테이블 (연습문제)
create table if not exists tbl_book(
    id bigint primary key,
    title varchar(255),
    author varchar(100),
    price int
);

-- 상품 테이블 (MyBatis 연습문제)
create table if not exists tbl_product(
    id bigint primary key,
    pname varchar(100),
    price int,
    stock int
);
