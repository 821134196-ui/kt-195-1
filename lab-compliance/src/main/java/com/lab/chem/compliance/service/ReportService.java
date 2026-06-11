package com.lab.chem.compliance.service;

public interface ReportService {

    byte[] generateRegulatoryReport(String reportType, String period);

    byte[] generateStockReport(String period);
}
