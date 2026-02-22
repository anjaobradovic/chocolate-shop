package com.web.chocolateshop.service;

import com.web.chocolateshop.dto.OrderReportRow;

import java.time.LocalDate;
import java.util.List;

public interface ReportService {
    List<OrderReportRow> ordersReport(LocalDate from, LocalDate to, String sortBy, String dir);
}