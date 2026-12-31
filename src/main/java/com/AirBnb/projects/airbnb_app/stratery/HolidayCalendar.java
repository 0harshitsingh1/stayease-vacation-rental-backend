package com.AirBnb.projects.airbnb_app.stratery;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Set;

@Component
@Slf4j
public class HolidayCalendar {

    private static final String URL = "https://calendar.google.com/calendar/ical/"
            + "en.indian%23holiday%40group.v.calendar.google.com/public/basic.ics";

    private volatile Set<LocalDate> holidays = Set.of();

    public boolean isHoliday(LocalDate date) {
        return holidays.contains(date);
    }

    // runs at startup, then once a day
    @Scheduled(initialDelay = 0, fixedDelay = 24 * 60 * 60 * 1000)
    public void refresh() {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(URL))
                    .timeout(Duration.ofSeconds(15)).build();
            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());

            Set<LocalDate> found = parse(response.body());
            if (response.statusCode() == 200 && !found.isEmpty()) {
                holidays = found;
                log.info("Loaded {} holidays", found.size());
            } else {
                log.warn("No holidays loaded, status {}", response.statusCode());
            }
        } catch (Exception e) {
            log.warn("Holiday calendar refresh failed", e);
        }
    }

    private Set<LocalDate> parse(String ics) {
        Set<LocalDate> result = new HashSet<>();
        LocalDate date = null;
        boolean isPublic = false;

        for (String line : ics.replace("\r\n", "\n").replace("\n ", "").split("\n")) {
            if (line.equals("BEGIN:VEVENT")) {
                date = null;
                isPublic = false;
            } else if (line.startsWith("DTSTART;VALUE=DATE:")) {
                date = LocalDate.parse(line.substring(line.indexOf(':') + 1).trim(),
                        DateTimeFormatter.BASIC_ISO_DATE);
            } else if (line.startsWith("DESCRIPTION:Public holiday")) {
                isPublic = true;
            } else if (line.equals("END:VEVENT") && isPublic && date != null) {
                result.add(date);
            }
        }
        return result;
    }
}