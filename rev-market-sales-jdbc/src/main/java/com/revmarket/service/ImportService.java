package com.revmarket.service;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.revmarket.config.Db;
import java.io.*;
import java.math.*;
import java.nio.file.*;
import java.sql.*;
import java.time.*;
import java.time.format.*;

public class ImportService {
    public void ensureStagingExists() throws Exception {
        String ddl = """
      create table if not exists `stg_sales_raw` (
        `Invoice ID` varchar(100),
        `Branch` varchar(50),
        `City` varchar(255),
        `Customer` enum('Member','Normal'),
        `Gender` enum('Male','Female'),
        `Product line` varchar(255),
        `Unit price` decimal(12,2),
        `Quantity` int,
        `Tax 5%` decimal(12,2),
        `Total` decimal(12,2),
        `Date` date,
        `Time` time,
        `payment_method` enum('Cash','Card','Ewallet'),
        `cogs` decimal(12,2),
        `gross margin percentage` decimal(5,2),
        `gross income` decimal(12,2),
        `Rating` decimal(3,1)
      )
    """;
        try (Connection con = Db.get(); Statement st = con.createStatement()) { st.execute(ddl); con.commit(); }
    }

    public int loadStaging(Path csv) throws Exception {
        DateTimeFormatter dmy = DateTimeFormatter.ofPattern("M/d/yyyy");
        try (CSVReader r = new CSVReaderBuilder(Files.newBufferedReader(csv)).withSkipLines(1).build();
             Connection con = Db.get();
             PreparedStatement ps = con.prepareStatement(
                     "insert into `stg_sales_raw`(`Invoice ID`,`Branch`,`City`,`Customer`,`Gender`,`Product line`,`Unit price`,`Quantity`,`Tax 5%`,`Total`,`Date`,`Time`,`payment_method`,`cogs`,`gross margin percentage`,`gross income`,`Rating`) " +
                             "values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)")) {
            String[] a; int n=0;
            while ((a = r.readNext()) != null) {
                ps.setString(1, a[0]); ps.setString(2, a[1]); ps.setString(3, a[2]);
                ps.setString(4, a[3]); ps.setString(5, a[4]); ps.setString(6, a[5]);
                ps.setBigDecimal(7, new BigDecimal(a[6])); ps.setInt(8, Integer.parseInt(a[7]));
                ps.setBigDecimal(9, new BigDecimal(a[8])); ps.setBigDecimal(10, new BigDecimal(a[9]));
                ps.setDate(11, java.sql.Date.valueOf(LocalDate.parse(a[10], dmy)));
                LocalTime parsedTime;
                try {
                    DateTimeFormatter time12h = DateTimeFormatter.ofPattern("hh:mm:ss a");
                    parsedTime = LocalTime.parse(a[11], time12h);
                } catch (DateTimeParseException e) {
                    try {
                        DateTimeFormatter time24h = DateTimeFormatter.ofPattern("H:mm");
                        parsedTime = LocalTime.parse(a[11], time24h);
                    } catch (DateTimeParseException ex) {
                        throw new RuntimeException("Failed to parse time: " + a[11]);
                    }
                }
                ps.setTime(12, java.sql.Time.valueOf(parsedTime));

                ps.setString(13, a[12]); ps.setBigDecimal(14, new BigDecimal(a[13]));
                ps.setBigDecimal(15, new BigDecimal(a[14])); ps.setBigDecimal(16, new BigDecimal(a[15]));
                ps.setBigDecimal(17, new BigDecimal(a[16]));
                ps.addBatch(); if (++n % 1000 == 0) ps.executeBatch();
            }
            ps.executeBatch(); con.commit(); return n;
        }
    }

    public void mergeToCore() throws Exception {
        try (Connection con = Db.get(); Statement st = con.createStatement()) {
            st.addBatch("insert ignore into city(name) select distinct `City` from `stg_sales_raw` where `City` is not null");
            st.addBatch("""
        insert ignore into branch(code, city_id)
        select distinct s.`Branch`, (select id from city c where c.name = s.`City`)
        from `stg_sales_raw` s where s.`Branch` is not null
      """);
            st.addBatch("insert ignore into product_line(name) select distinct `Product line` from `stg_sales_raw` where `Product line` is not null");
            st.addBatch("""
        insert ignore into product(sku, name, product_line_id, unit_price, cogs_unit)
        select distinct concat('SKU-', s.`Product line`), s.`Product line`, pl.id,
                        coalesce(s.`Unit price`,0), coalesce(s.`cogs`,0)
        from `stg_sales_raw` s join product_line pl on pl.name = s.`Product line`
      """);
            st.addBatch("""
        insert ignore into customer(cust_code, type, gender)
        select distinct concat('CUST-', md5(concat_ws('|', s.`Customer`, s.`Gender`, s.`City`))),
                        s.`Customer`, s.`Gender`
        from `stg_sales_raw` s
      """);
            st.addBatch("""
    insert ignore into sale(
      invoice_id, branch_id, customer_id, product_id, quantity, unit_price,
      discount_pct, tax, total, cogs, rating, payment_method, sold_at
    )
    select
      s.`Invoice ID`,
      (select id from branch b where b.code = s.Branch),
      (select id from customer c where c.cust_code = concat('CUST-', md5(concat_ws('|', s.Customer, s.Gender, s.City)))),
      (select p.id from product p join product_line pl on p.product_line_id = pl.id where pl.name = s.`Product line` limit 1),
      s.Quantity, s.`Unit price`, 0, s.`Tax 5%`, s.Total, s.cogs, s.Rating, s.payment_method,
      timestamp(s.Date, s.Time)
    from stg_sales_raw s
""");

            st.executeBatch(); con.commit();
        }
    }
}
