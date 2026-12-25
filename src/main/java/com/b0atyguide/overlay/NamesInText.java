/*
 * Copyright (c) 2026, Previn <https://github.com/previns>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON
 * ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.b0atyguide.overlay;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finds items in the guide's own sentence, so they can be coloured there
 * rather than listed again under it.
 *
 * <p>The guide writes "Air Staff" for a Staff of air and "Ropes" for a Rope, so
 * a name counts as found when all its words are in one item of the sentence.
 */
final class NamesInText
{
	private static final Pattern WORD = Pattern.compile("[\\p{L}\\d'’()]+");
	private static final Pattern ITEM = Pattern.compile("[^,;:&+.]+");
	private static final Set<String> SMALL_WORDS = new HashSet<>(Arrays.asList("of", "the", "a", "an", "and", "x"));

	private NamesInText()
	{
	}

	/** Where each name is, as start and end. A name that is not there has no entry. */
	static Map<String, int[]> find(String text, Collection<String> names)
	{
		final List<String> longestFirst = new ArrayList<>(new HashSet<>(names));
		// "Bucket of water" has to have its words before "Bucket" looks for one.
		longestFirst.sort((a, b) -> a.length() == b.length() ? a.compareTo(b) : b.length() - a.length());
		final Map<String, int[]> found = new LinkedHashMap<>();
		for (String name : longestFirst)
		{
			int[] at = asWritten(text, name, found.values());
			if (at == null) { at = byWords(text, name, found.values()); }
			if (at != null) { found.put(name, at); }
		}
		return found;
	}

	private static int[] asWritten(String text, String name, Collection<int[]> taken)
	{
		final Matcher matcher = Pattern.compile("(?<![\\p{L}])" + Pattern.quote(name) + "(?:e?s)?(?![\\p{L}])",
			Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE).matcher(text);
		while (matcher.find())
		{
			if (isFree(matcher.start(), matcher.end(), taken)) { return new int[]{matcher.start(), matcher.end()}; }
		}
		return null;
	}

	private static int[] byWords(String text, String name, Collection<int[]> taken)
	{
		final Set<String> wanted = new HashSet<>();
		final Matcher parts = WORD.matcher(name);
		while (parts.find()) { wanted.add(plain(parts.group())); }
		wanted.removeAll(SMALL_WORDS);
		// One word alone says too little when it is not written the same.
		if (wanted.size() < 2) { return null; }
		final Matcher items = ITEM.matcher(text);
		while (items.find())
		{
			final Set<String> left = new HashSet<>(wanted);
			int start = -1;
			int end = -1;
			final Matcher words = WORD.matcher(items.group());
			while (words.find())
			{
				if (!left.remove(plain(words.group()))) { continue; }
				if (start < 0) { start = items.start() + words.start(); }
				end = items.start() + words.end();
			}
			if (left.isEmpty() && isFree(start, end, taken)) { return new int[]{start, end}; }
		}
		return null;
	}

	private static String plain(String word)
	{
		final String lower = word.toLowerCase(Locale.ROOT);
		return lower.length() > 3 && lower.endsWith("s") ? lower.substring(0, lower.length() - 1) : lower;
	}

	private static boolean isFree(int start, int end, Collection<int[]> taken)
	{
		return taken.stream().noneMatch(span -> start < span[1] && span[0] < end);
	}
}
