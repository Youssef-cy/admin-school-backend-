package com.Company.SMS.Report.DTO;

import java.util.List;
import java.util.Map;

public class CustomReportRequest {
    private String reportType;
    private List<String> fields;
    private Map<String, Object> filters;
    private String sortBy;
    private String sortDirection;
    private String exportType;

    public CustomReportRequest() {
    }

    public CustomReportRequest(String reportType, List<String> fields, Map<String, Object> filters, String sortBy, String sortDirection, String exportType) {
        this.reportType = reportType;
        this.fields = fields;
        this.filters = filters;
        this.sortBy = sortBy;
        this.sortDirection = sortDirection;
        this.exportType = exportType;
    }

    public String getReportType() {
        return reportType;
    }

    public void setReportType(String reportType) {
        this.reportType = reportType;
    }

    public List<String> getFields() {
        return fields;
    }

    public void setFields(List<String> fields) {
        this.fields = fields;
    }

    public Map<String, Object> getFilters() {
        return filters;
    }

    public void setFilters(Map<String, Object> filters) {
        this.filters = filters;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public String getSortDirection() {
        return sortDirection;
    }

    public void setSortDirection(String sortDirection) {
        this.sortDirection = sortDirection;
    }

    public String getExportType() {
        return exportType;
    }

    public void setExportType(String exportType) {
        this.exportType = exportType;
    }
}
