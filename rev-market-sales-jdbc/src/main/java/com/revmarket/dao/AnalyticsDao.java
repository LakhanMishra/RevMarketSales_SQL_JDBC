package com.revmarket.dao;

import com.revmarket.model.KpiSummary;
import java.util.List;
import java.util.Map;

public interface AnalyticsDao {

    KpiSummary kpiSummary() throws Exception;

    List<String> topBranches(int limit) throws Exception;
    List<String> topCities(int limit) throws Exception;
    List<String> topProductLines(int limit) throws Exception;

    List<String> customerPatterns() throws Exception;

    List<String> trends(String grain) throws Exception;

    List<String> peakHoursDays() throws Exception;

    List<String> profitabilityByProductLine() throws Exception;

    List<String> discountImpact() throws Exception;

    String ratingsSummary() throws Exception;

    List<String> ratingsByProductLine() throws Exception;       // by category

}


