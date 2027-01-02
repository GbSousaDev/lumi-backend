package com.Lumi.br.LUMI.dto;

public record ProjectStatsResponse(
        Long id,
        String name,
        String description,
        String color,
        String status,
        long tasksCount,
        long completedCount,
        int progress
) {}
