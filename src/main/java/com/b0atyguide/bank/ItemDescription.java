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
package com.b0atyguide.bank;

import net.runelite.client.util.Text;

/** An instruction as a tooltip: RuneLite draws one line per {@code </br>} and never wraps. */
final class ItemDescription
{
	private static final int LINE = 48;
	private static final int MAX_LINES = 6;

	private ItemDescription()
	{
	}

	static String wrap(String text)
	{
		final StringBuilder out = new StringBuilder();
		int width = 0;
		int lines = 1;
		for (String word : text.trim().split("\\s+"))
		{
			if (width > 0 && width + 1 + word.length() > LINE)
			{
				if (lines == MAX_LINES)
				{
					return out.append("...").toString();
				}
				out.append("</br>");
				lines++;
				width = 0;
			}
			else if (width > 0)
			{
				out.append(' ');
				width++;
			}
			// The guide writes "->" and "<-", which the tooltip would read as a tag.
			out.append(Text.escapeJagex(word));
			width += word.length();
		}
		return out.toString();
	}
}
