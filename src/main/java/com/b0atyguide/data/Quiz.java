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
package com.b0atyguide.data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** One question the game asks in a window of its own, with every option and the right one. */
public final class Quiz
{
	private String question;
	private List<String> options;
	private String answer;

	/**
	 * Which of the options on screen is right, or -1.
	 *
	 * <p>By the question first. Should the game word one a little differently
	 * from the wiki, the same set of options still says which question it is.
	 */
	public static int right(List<Quiz> quiz, String asked, List<String> shown)
	{
		final List<String> offered = new ArrayList<>();
		for (String option : shown) { offered.add(words(option)); }
		for (Quiz one : quiz)
		{
			if (!words(asked).isEmpty() && words(one.question).equals(words(asked)))
			{
				return offered.indexOf(words(one.answer));
			}
		}
		final List<String> set = sorted(offered);
		for (Quiz one : quiz)
		{
			final List<String> known = new ArrayList<>();
			for (String option : one.options) { known.add(words(option)); }
			if (sorted(known).equals(set)) { return offered.indexOf(words(one.answer)); }
		}
		return -1;
	}

	private static List<String> sorted(List<String> words)
	{
		final List<String> sorted = new ArrayList<>(words);
		Collections.sort(sorted);
		return sorted;
	}

	private static String words(String text)
	{
		return text == null ? ""
			: text.replaceAll("<[^>]*>", "").replaceAll("[^\\p{L}\\p{N}]", "").toLowerCase(Locale.ROOT);
	}
}
