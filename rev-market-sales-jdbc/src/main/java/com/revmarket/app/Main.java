package com.revmarket.app;

import com.revmarket.service.AnalyticsService;
import com.revmarket.service.ImportService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.nio.file.Paths;
import java.util.Scanner;


public class Main {
    private static final Logger logger = LogManager.getLogger(Main.class);

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        ImportService imp = new ImportService();
        AnalyticsService an = new AnalyticsService();

        logger.info("RevMarketSales (JDBC) — MySQL App Started");
        System.out.println("RevMarketSales (JDBC) — MySQL");

        while (true) {
            System.out.println("""
        ================= MENU =================
        1) Import CSV -> staging -> merge (core)
        2) KPI Summary
        3) Top Performance (branches, cities, product lines)
        4) Customer Patterns (type, gender, payment)
        5) Sales Trends (choose: day/week/month/quarter/year)
        6) Peak Hours & Days
        7) Profitability by Product Line
        8) Discount Impact (buckets)
        9) Ratings Summary & By Product Line
        10) Recommendations
        0) Exit
        =======================================
      """);
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        logger.info("Selected: Import CSV");
                        imp.ensureStagingExists();
                        System.out.print("CSV full path: ");
                        String p = sc.nextLine();
                        logger.info("CSV Path entered: {}", p);
                        int n = imp.loadStaging(Paths.get(p));
                        imp.mergeToCore();
                        logger.info("Imported {} rows from CSV to DB", n);
                        System.out.println("Imported rows: " + n);
                        break;

                    case "2":
                        logger.info("Selected: KPI Summary");
                        System.out.println(an.kpiSummary());
                        break;

                    case "3":
                        logger.info("Selected: Top Performance");
                        System.out.println("-- Top Branches --");
                        an.topBranches(10).forEach(System.out::println);
                        System.out.println("-- Top Cities --");
                        an.topCities(10).forEach(System.out::println);
                        System.out.println("-- Top Product Lines --");
                        an.topProductLines(10).forEach(System.out::println);
                        break;

                    case "4":
                        logger.info("Selected: Customer Patterns");
                        System.out.println("-- Customer Patterns --");
                        an.customerPatterns().forEach(System.out::println);
                        break;

                    case "5":
                        System.out.print("Grain (day/week/month/quarter/year): ");
                        String grain = sc.nextLine().trim();
                        logger.info("Selected: Sales Trends for grain = {}", grain);
                        System.out.println("-- Trends (" + grain + ") --");
                        an.trends(grain).forEach(System.out::println);
                        break;

                    case "6":
                        logger.info("Selected: Peak Hours & Days");
                        System.out.println("-- Peak Hours & Days --");
                        an.peakHoursDays().forEach(System.out::println);
                        break;

                    case "7":
                        logger.info("Selected: Profitability by Product Line");
                        System.out.println("-- Profitability by Product Line --");
                        an.profitabilityByProductLine().forEach(System.out::println);
                        break;

                    case "8":
                        logger.info("Selected: Discount Impact");
                        System.out.println("-- Discount Impact (by discount_pct buckets) --");
                        an.discountImpact().forEach(System.out::println);
                        break;

                    case "9":
                        logger.info("Selected: Ratings Summary");
                        System.out.println("-- Ratings Summary --");
                        System.out.println(an.ratingsSummary());
                        System.out.println("-- Ratings by Product Line --");
                        an.ratingsByProductLine().forEach(System.out::println);
                        break;

                    case "10":
                        logger.info("Selected: Recommendations");
                        System.out.println("-- Recommendations --");
                        an.recommendations().forEach(System.out::println);
                        break;

                    case "0":
                        logger.info("Application exited by user.");
                        System.out.println("Bye!");
                        return;

                    default:
                        logger.warn("Invalid choice entered: {}", choice);
                        System.out.println("Invalid choice.");
                        break;
                }
            } catch (Exception e) {
                logger.error("Error occurred while executing choice: {}", choice, e);
                System.err.println("Error: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}
