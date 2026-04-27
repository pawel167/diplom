package com.example.diplom.service;

import java.time.LocalDate;

public record ReportRow(
        String studentName,
        String groupName,
        String specialtyName,
        String zoneName,
        String reasonDescription,
        LocalDate dateStarted,
        LocalDate dateEnded
) {
}
