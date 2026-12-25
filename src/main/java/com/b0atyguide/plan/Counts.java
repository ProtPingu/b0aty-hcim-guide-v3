package com.b0atyguide.plan;

import java.util.LinkedHashMap;
import java.util.Map;

/** How many of each, as the text it is saved in: "a:1,b:2". */
final class Counts
{
	private Counts() { }

	static Map<String, Integer> read(String stored)
	{
		final Map<String, Integer> counts = new LinkedHashMap<>();
		if (stored == null) { return counts; }
		for (String part : stored.split(","))
		{
			final int colon = part.indexOf(':');
			if (colon < 1) { continue; }
			try { counts.put(part.substring(0, colon), Math.max(0, Integer.parseInt(part.substring(colon + 1)))); }
			catch (NumberFormatException ignored) { /* one bad row is not worth the rest */ }
		}
		return counts;
	}

	static String write(Map<?, Integer> counts)
	{
		final StringBuilder text = new StringBuilder();
		counts.forEach((key, count) -> text.append(text.length() == 0 ? "" : ",").append(key).append(':').append(count));
		return text.toString();
	}
}
