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

import com.b0atyguide.data.Step;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.NPC;
import net.runelite.client.plugins.slayer.SlayerPluginService;

/**
 * The monsters of the player's Slayer task, for steps that say to do it.
 *
 * <p>The guide cannot name them, because the task is whatever the master gave.
 * RuneLite's own Slayer plugin knows; with that switched off there is nothing.
 */
@Singleton
public class SlayerTask
{
	private final SlayerPluginService slayer;

	@Inject
	SlayerTask(SlayerPluginService slayer)
	{
		this.slayer = slayer;
	}

	public List<NPC> targets(Step step)
	{
		final List<NPC> targets = step == null || !step.isSlayerTask() ? null : slayer.getTargets();
		return targets == null ? Collections.emptyList() : new ArrayList<>(targets);
	}

	/** "43 Hill Giants", or null when the step is not about a task or none is known. */
	public String left(Step step)
	{
		final String task = step == null || !step.isSlayerTask() ? null : slayer.getTask();
		return task == null || task.isEmpty() || slayer.getRemainingAmount() <= 0
			? null : slayer.getRemainingAmount() + " " + task;
	}
}
