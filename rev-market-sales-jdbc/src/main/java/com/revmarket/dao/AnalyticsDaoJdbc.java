package com.revmarket.dao;

import com.revmarket.config.Db;
import com.revmarket.dao.AnalyticsDao;
import com.revmarket.model.KpiSummary;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnalyticsDaoJdbc implements AnalyticsDao {

    @Override public KpiSummary kpiSummary() throws Exception {
        String sql = "select round(sum(total),2), round(sum(gross_income),2), round(avg(rating),2) from sale";
        try (Connection con = Db.get(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            rs.next();
            return new KpiSummary(rs.getBigDecimal(1), rs.getBigDecimal(2), rs.getBigDecimal(3));
        }
    }

    @Override public List<String> topBranches(int limit) throws Exception {
        String sql = "select b.code, round(sum(s.total),2) sales, round(sum(s.gross_income),2) profit from sale s join branch b on s.branch_id=b.id group by b.code order by sales desc limit ?";
        try (Connection con = Db.get(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                List<String> out = new ArrayList<>();
                while (rs.next()) out.add(rs.getString(1)+" | sales=₹"+rs.getBigDecimal(2)+" | profit=₹"+rs.getBigDecimal(3));
                return out;
            }
        }
    }

    @Override public List<String> topCities(int limit) throws Exception {
        String sql = "select c.name, round(sum(s.total),2) sales, round(sum(s.gross_income),2) profit from sale s join branch b on s.branch_id=b.id join city c on b.city_id=c.id group by c.name order by sales desc limit ?";
        try (Connection con = Db.get(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                List<String> out = new ArrayList<>();
                while (rs.next()) out.add(rs.getString(1)+" | sales=₹"+rs.getBigDecimal(2)+" | profit=₹"+rs.getBigDecimal(3));
                return out;
            }
        }
    }

    @Override public List<String> topProductLines(int limit) throws Exception {
        String sql = "select pl.name, round(sum(s.total),2) sales, round(sum(s.gross_income),2) profit from sale s join product p on s.product_id=p.id join product_line pl on p.product_line_id=pl.id group by pl.name order by sales desc limit ?";
        try (Connection con = Db.get(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                List<String> out = new ArrayList<>();
                while (rs.next()) out.add(rs.getString(1)+" | sales=₹"+rs.getBigDecimal(2)+" | profit=₹"+rs.getBigDecimal(3));
                return out;
            }
        }
    }

    @Override public List<String> customerPatterns() throws Exception {
        String sql = "select c.type, c.gender, s.payment_method, count(*) txns, round(sum(s.total),2) sales, round(avg(s.rating),2) avg_rating from sale s join customer c on s.customer_id=c.id group by c.type, c.gender, s.payment_method order by sales desc, txns desc";
        try (Connection con = Db.get(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            List<String> out = new ArrayList<>();
            while (rs.next()) {
                out.add(String.format("type=%s | gender=%s | payment=%s | txns=%d | sales=₹%s | rating=%s",
                        rs.getString(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getBigDecimal(5), rs.getBigDecimal(6)));
            }
            return out;
        }
    }

    @Override
    public List<String> trends(String grain) throws Exception {
        String groupExpr;
        switch (grain.toLowerCase()) {
            case "day":
                groupExpr = "date(sold_at)";
                break;
            case "week":
                groupExpr = "date_format(sold_at, '%x-W%v')";
                break;
            case "month":
                groupExpr = "date_format(sold_at, '%Y-%m-01')";
                break;
            case "quarter":
                groupExpr = "concat(year(sold_at), '-q', quarter(sold_at))";
                break;
            case "year":
                groupExpr = "cast(year(sold_at) as char)";
                break;
            default:
                throw new IllegalArgumentException("Invalid grain. Use day|week|month|quarter|year");
        }
        String sql = "select %s as bucket, round(sum(total),2) sales, round(sum(gross_income),2) profit, round(avg(rating),2) avg_rating from sale group by bucket order by bucket".formatted(groupExpr);
        try (Connection con = Db.get(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            List<String> out = new ArrayList<>();
            while (rs.next()) {
                out.add(rs.getString(1) + " | sales=₹" + rs.getBigDecimal(2) +
                        " | profit=₹" + rs.getBigDecimal(3) + " | rating=" + rs.getBigDecimal(4));
            }
            return out;
        }
    }

    @Override public List<String> peakHoursDays() throws Exception {
        String sql = "select dayname(sold_at) as dow, hour(sold_at) as hr, count(*) txns, round(sum(total),2) sales from sale group by dow, hr order by sales desc, txns desc";
        try (Connection con = Db.get(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            List<String> out = new ArrayList<>();
            while (rs.next()) out.add("dow="+rs.getString(1)+" | hr="+rs.getInt(2)+" | txns="+rs.getInt(3)+" | sales=₹"+rs.getBigDecimal(4));
            return out;
        }
    }

    @Override public List<String> profitabilityByProductLine() throws Exception {
        String sql = "select pl.name, round(sum(s.total),2) sales, round(sum(s.cogs),2) cogs, round(sum(s.gross_income),2) profit, round(avg(case when s.total>0 then s.gross_income/s.total end)*100,2) as margin_pct from sale s join product p on s.product_id=p.id join product_line pl on p.product_line_id=pl.id group by pl.name order by profit desc";
        try (Connection con = Db.get(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            List<String> out = new ArrayList<>();
            while (rs.next()) {
                out.add(String.format("%s | sales=₹%s | cogs=₹%s | profit=₹%s | margin%%=%s",
                        rs.getString(1), rs.getBigDecimal(2), rs.getBigDecimal(3), rs.getBigDecimal(4), rs.getBigDecimal(5)));
            }
            return out;
        }
    }

    @Override public List<String> discountImpact() throws Exception {
        String sql = "select case when discount_pct < 5 then '0-4.99' when discount_pct < 10 then '5-9.99' when discount_pct < 15 then '10-14.99' when discount_pct < 20 then '15-19.99' when discount_pct < 25 then '20-24.99' when discount_pct < 50 then '25-49.99' else '50+' end as bucket, count(*) txns, round(sum(total),2) sales, round(sum(gross_income),2) profit, round(avg(case when total>0 then gross_income/total end)*100,2) as avg_margin_pct from sale group by bucket order by case bucket when '0-4.99' then 1 when '5-9.99' then 2 when '10-14.99' then 3 when '15-19.99' then 4 when '20-24.99' then 5 when '25-49.99' then 6 else 7 end";
        try (Connection con = Db.get(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            List<String> out = new ArrayList<>();
            while (rs.next()) {
                out.add(String.format("disc=%s%% | txns=%d | sales=₹%s | profit=₹%s | avg_margin%%=%s",
                        rs.getString(1), rs.getInt(2), rs.getBigDecimal(3), rs.getBigDecimal(4), rs.getBigDecimal(5)));
            }
            return out;
        }
    }

    @Override public String ratingsSummary() throws Exception {
        String sql = "select round(avg(rating),2) avg_rating, count(*) txns from sale";
        try (Connection con = Db.get(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            rs.next(); return "Avg Rating="+rs.getBigDecimal(1)+" | Transactions="+rs.getInt(2);
        }
    }

    @Override public List<String> ratingsByProductLine() throws Exception {
        String sql = "select pl.name, round(avg(s.rating),2) avg_rating, count(*) txns from sale s join product p on s.product_id=p.id join product_line pl on p.product_line_id=pl.id group by pl.name order by avg_rating desc, txns desc";
        try (Connection con = Db.get(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            List<String> out = new ArrayList<>();
            while (rs.next()) out.add(rs.getString(1)+" | avg_rating="+rs.getBigDecimal(2)+" | txns="+rs.getInt(3));
            return out;
        }
    }
}
