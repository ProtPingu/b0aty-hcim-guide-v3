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
import com.b0atyguide.data.QuestHelperSteps;
import com.b0atyguide.data.Step;
import java.util.Collections;
import javax.inject.Singleton;
import net.runelite.api.coords.WorldPoint;

/**
 * The obstacle to click next on an agility step.
 *
 * <p>Off every known roof means the start of the lap, which is right on the
 * ground and wrong halfway along a tightrope: up there the obstacle being
 * crossed is kept until the player lands somewhere.
 */
@Singleton
public final class CourseProgress
{
	private QuestHelperSteps.Instruction course;
	private QuestHelperSteps.Instruction last;

	/** Null when the step is not laps of a course. */
	public QuestHelperSteps.Instruction next(Guide guide, Step step, WorldPoint at)
	{
		final QuestHelperSteps.Instruction now = guide == null || step == null || step.getCourse() == null
			? null : guide.getCourses().get(step.getCourse());
		if (now == null)
		{
			course = null;
			last = null;
			return null;
		}
		if (now != course) { last = now; }
		course = now;
		final QuestHelperSteps.Instruction part = now.now(at, Collections.emptyMap(), null);
		if (part != now || at == null || at.getPlane() == 0) { last = part; }
		return last;
	}
}
