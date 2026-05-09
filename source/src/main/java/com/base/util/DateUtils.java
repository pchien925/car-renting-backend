package com.base.util;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Date;

public class DateUtils {

	private DateUtils() {}

	public static Date normalizeToStartOfDayUTC(Date date) {
		return Date.from(
				date.toInstant()
						.atZone(ZoneOffset.UTC)
						.toLocalDate()
						.atStartOfDay(ZoneOffset.UTC)
						.toInstant()
		);
	}

	public static Date normalizeToEndOfDayUTC(Date date) {
		return Date.from(
				date.toInstant()
						.atZone(ZoneOffset.UTC)
						.toLocalDate()
						.atTime(23, 59, 59)
						.toInstant(ZoneOffset.UTC)
		);
	}

	public static LocalDate toLocalDateUTC(Date date) {
		return date.toInstant().atZone(ZoneOffset.UTC).toLocalDate();
	}

	public static Date todayUTC() {
		return normalizeToStartOfDayUTC(new Date());
	}
}