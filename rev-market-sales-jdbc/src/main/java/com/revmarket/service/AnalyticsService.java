package com.revmarket.service;

import com.revmarket.dao.AnalyticsDao;
import com.revmarket.dao.AnalyticsDaoJdbc;
import com.revmarket.model.KpiSummary;
import java.util.List;

public class AnalyticsService {
    private final AnalyticsDao dao = new AnalyticsDaoJdbc();

    public KpiSummary kpiSummary() throws Exception { return dao.kpiSummary(); }

    public List<String> topBranches(int limit) throws Exception { return dao.topBranches(limit); }
    public List<String> topCities(int limit) throws Exception { return dao.topCities(limit); }
    public List<String> topProductLines(int limit) throws Exception { return dao.topProductLines(limit); }

    public List<String> customerPatterns() throws Exception { return dao.customerPatterns(); }

    public List<String> trends(String grain) throws Exception { return dao.trends(grain); }

    public List<String> peakHoursDays() throws Exception { return dao.peakHoursDays(); }

    public List<String> profitabilityByProductLine() throws Exception { return dao.profitabilityByProductLine(); }

    public List<String> discountImpact() throws Exception { return dao.discountImpact(); }

    public String ratingsSummary() throws Exception { return dao.ratingsSummary(); }

    public List<String> ratingsByProductLine() throws Exception { return dao.ratingsByProductLine(); }

    public List<String> recommendations() throws Exception {
        return List.of(
                "Stock more of top product lines and best-selling branches.",
                "Run promotions in off-peak hours/days identified by 'Peak Hours & Days'.",
                "Target marketing based on high-spend customer segments (type/gender/payment).",
                "Improve service in segments with lower average ratings.",
                "Track margin% by product line: push high-margin items; negotiate COGS for low-margin lines."
        );
    }
}
