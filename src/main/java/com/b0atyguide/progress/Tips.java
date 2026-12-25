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
package com.b0atyguide.progress;

import com.b0atyguide.data.Guide;
import com.b0atyguide.data.Section;
import com.b0atyguide.data.Step;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The lines of the guide that say something and ask for nothing.
 *
 * <p>There is no moment at which "Max hit 8" is done, so nothing could tick it
 * and the guide stood still there. They tick themselves instead, and are shown
 * with the step they are about, which is when they are of use.
 */
public final class Tips
{
	private Tips() { }

	/** What the tips next to a step say, in the guide's order. */
	public static List<String> about(Guide guide, Step current)
	{
		if (guide == null || current == null || current.isTip()) { return Collections.emptyList(); }
		final List<Step> steps = new ArrayList<>();
		for (Section section : guide.getSections()) { steps.addAll(section.getSteps()); }
		final int at = steps.indexOf(current);
		final List<String> said = new ArrayList<>();
		if (at < 0) { return said; }
		int first = at;
		while (first > 0 && steps.get(first - 1).isTip()) { first--; }
		for (int i = first; i < at; i++)
		{
			if (steps.get(i).isTipBelow()) { said.add(steps.get(i).getText()); }
		}
		for (int i = at + 1; i < steps.size() && steps.get(i).isTip(); i++)
		{
			if (steps.get(i).isTipAbove()) { said.add(steps.get(i).getText()); }
		}
		return said;
	}

	/** Tick every tip the guide has come to; says whether there was any. */
	public static boolean tick(Progress progress, Guide guide)
	{
		boolean any = false;
		Step step = progress.firstIncompleteStep(guide);
		while (step != null && step.isTip())
		{
			progress.setComplete(step.getId(), true);
			any = true;
			step = progress.firstIncompleteStep(guide);
		}
		return any;
	}
}
