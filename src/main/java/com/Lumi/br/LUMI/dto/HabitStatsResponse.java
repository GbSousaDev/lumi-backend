package com.Lumi.br.LUMI.dto;

import java.util.List;

public record HabitStatsResponse(
        Long id,
        String name,
        String description,
        String color,
        Boolean active,
        boolean completedToday,
        int streak,
        int completedLast7Days,
        List<String> completedDatesLast7Days
) {}
