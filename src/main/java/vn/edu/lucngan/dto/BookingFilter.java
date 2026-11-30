package vn.edu.lucngan.dto;

import java.time.LocalDate;
import vn.edu.lucngan.entity.BookingStatus;

public record BookingFilter(
        String search,
        String digits,
        BookingStatus status,
        LocalDate from,
        LocalDate to,
        boolean archived,
        String modeFilter
) {
    public BookingFilter(String search, String digits, BookingStatus status, LocalDate from, LocalDate to, boolean archived) {
        this(search, digits, status, from, to, archived, "");
    }
}
