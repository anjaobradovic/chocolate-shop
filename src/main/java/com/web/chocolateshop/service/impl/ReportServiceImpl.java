package com.web.chocolateshop.service.impl;

import com.web.chocolateshop.dao.OrderDao;
import com.web.chocolateshop.dto.OrderReportRow;
import com.web.chocolateshop.model.Order;
import com.web.chocolateshop.model.OrderItem;
import com.web.chocolateshop.service.ReportService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl implements ReportService {

    private final OrderDao orderDao;

    public ReportServiceImpl(OrderDao orderDao) {
        this.orderDao = orderDao;
    }

    @Override
    public List<OrderReportRow> ordersReport(LocalDate from, LocalDate to, String sortBy, String dir) {

        if (from == null || to == null) {
            return List.of();
        }
        if (to.isBefore(from)) {
            // swap da ne puca UI
            LocalDate tmp = from;
            from = to;
            to = tmp;
        }

        LocalDateTime fromDt = from.atStartOfDay();
        LocalDateTime toExclusive = to.plusDays(1).atStartOfDay();

        List<Order> orders = orderDao.findAllInPeriodWithItems(fromDt, toExclusive);

        List<OrderReportRow> rows = new ArrayList<>();

        for (Order o : orders) {
            List<OrderItem> items = (o.getItems() == null) ? List.of() : o.getItems();

            int totalProducts = items.size(); // broj stavki
            int totalQuantity = items.stream().mapToInt(OrderItem::getQuantity).sum();

            int distinctProducts = (int) items.stream()
                    .map(it -> it.getProduct() != null ? it.getProduct().getId() : null)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet())
                    .size();

            BigDecimal total = (o.getTotal() == null) ? BigDecimal.ZERO : o.getTotal();

            String username = (o.getCustomer() == null) ? "" : o.getCustomer().getUsername();

            rows.add(new OrderReportRow(
                    o.getId(),
                    o.getCreatedAt(),
                    username,
                    totalProducts,
                    totalQuantity,
                    total,
                    distinctProducts
            ));
        }

        rows.sort(buildComparator(sortBy, dir));
        return rows;
    }

    private Comparator<OrderReportRow> buildComparator(String sortBy, String dir) {
        boolean desc = "desc".equalsIgnoreCase(dir);

        Comparator<OrderReportRow> cmp;

        String key = (sortBy == null) ? "createdAt" : sortBy.trim().toLowerCase();

        switch (key) {
            case "orderid":
                cmp = Comparator.comparing(OrderReportRow::getOrderId, Comparator.nullsLast(Long::compareTo));
                break;
            case "customer":
                cmp = Comparator.comparing(OrderReportRow::getCustomerUsername, Comparator.nullsLast(String::compareToIgnoreCase));
                break;
            case "totalproducts":
                cmp = Comparator.comparingInt(OrderReportRow::getTotalProducts);
                break;
            case "totalquantity":
                cmp = Comparator.comparingInt(OrderReportRow::getTotalQuantity);
                break;
            case "ordertotal":
                cmp = Comparator.comparing(OrderReportRow::getOrderTotal, Comparator.nullsLast(BigDecimal::compareTo));
                break;
            case "distinctproducts":
                cmp = Comparator.comparingInt(OrderReportRow::getDistinctProducts);
                break;
            case "createdat":
            default:
                cmp = Comparator.comparing(OrderReportRow::getCreatedAt, Comparator.nullsLast(LocalDateTime::compareTo));
                break;
        }

        return desc ? cmp.reversed() : cmp;
    }
}