package com.example.sirh.modules.leave.service;

import com.example.sirh.modules.leave.dto.PublicHolidayDto;
import com.example.sirh.modules.leave.entity.JourFerie;
import com.example.sirh.modules.leave.repository.JourFerieRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Holiday provider that reads from the local database first.
 * Falls back to the external Nager API if no data is found in the DB.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PublicHolidayService {

    private static final String NAGER_API_URL =
            "https://date.nager.at/api/v3/PublicHolidays/{year}/MA";

    private final JourFerieRepository jourFerieRepository;
    private final RestTemplate restTemplate;

    /** Cache: year → set of holiday dates */
    private final Map<Integer, Set<LocalDate>> cache = new ConcurrentHashMap<>();

    /**
     * Returns the set of public holiday dates for a given year.
     * Reads from the local database; falls back to external API if empty.
     */
    public Set<LocalDate> getHolidays(int year) {
        return cache.computeIfAbsent(year, this::loadHolidays);
    }

    /**
     * Returns all holiday dates covering the range [start, end].
     */
    public Set<LocalDate> getHolidaysForRange(LocalDate start, LocalDate end) {
        Set<LocalDate> holidays = new HashSet<>();
        for (int y = start.getYear(); y <= end.getYear(); y++) {
            holidays.addAll(getHolidays(y));
        }
        return holidays;
    }

    /**
     * Clears the in-memory cache (call after admin adds/removes holidays).
     */
    public void clearCache() {
        cache.clear();
    }

    public void clearCache(int year) {
        cache.remove(year);
    }

    private Set<LocalDate> loadHolidays(int year) {
        // 1. Try local database
        List<JourFerie> dbHolidays = jourFerieRepository.findByYear(year);
        if (!dbHolidays.isEmpty()) {
            log.info("Loaded {} holidays for year {} from database", dbHolidays.size(), year);
            return dbHolidays.stream()
                    .map(JourFerie::getDate)
                    .collect(Collectors.toSet());
        }

        // 2. Fallback to external API
        log.info("No holidays in DB for year {}, falling back to Nager API", year);
        return fetchFromExternalApi(year);
    }

    private Set<LocalDate> fetchFromExternalApi(int year) {
        try {
            PublicHolidayDto[] response = restTemplate.getForObject(
                    NAGER_API_URL, PublicHolidayDto[].class, year);

            if (response == null) {
                log.warn("Nager API returned null for year {}", year);
                return Collections.emptySet();
            }

            Set<LocalDate> dates = new HashSet<>();
            for (PublicHolidayDto dto : response) {
                dates.add(LocalDate.parse(dto.getDate()));
            }
            log.info("Fetched {} public holidays from Nager API for year {}", dates.size(), year);
            return dates;
        } catch (Exception e) {
            log.error("Failed to fetch public holidays for year {}: {}", year, e.getMessage());
            return Collections.emptySet();
        }
    }
}
