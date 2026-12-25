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

import com.b0atyguide.B0atyGuideConfig;
import com.b0atyguide.data.QuestHelperSteps;
import com.b0atyguide.data.Step;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import java.util.Locale;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/**
 * Rings the way to a minigame teleport: the spell, then the minigame in its menu.
 *
 * <p>The menu's entries are numbered, not named, so the right one is found by
 * the name written on it. The Grouping tab offers the same teleports and is
 * marked the same way.
 */
@Slf4j
public class MinigameOverlay extends Overlay
{
	private static final int PADDING = 2;
	private static final int MAX_DEPTH = 5;

	/** One per spellbook; only the one in use is on screen. */
	private static final int[] SPELLS = {
		InterfaceID.MagicSpellbook.TELEPORT_MINIGAME_STANDARD,
		InterfaceID.MagicSpellbook.TELEPORT_MINIGAME_ANCIENT,
		InterfaceID.MagicSpellbook.TELEPORT_MINIGAME_ARCEUUS,
		InterfaceID.MagicSpellbook.TELEPORT_MINIGAME_LUNAR,
	};

	private final Client client;
	private final SceneTracker tracker;
	private final B0atyGuideConfig config;

	/** The name last looked for in vain, so the log says so once and not every frame. */
	private String missed;

	@Inject
	MinigameOverlay(Client client, SceneTracker tracker, B0atyGuideConfig config)
	{
		this.client = client;
		this.tracker = tracker;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		final Step step = tracker.getStep();
		if (!config.highlightSpell() || step == null || step.getMinigame() == null
			|| landed(step, tracker.getInstruction()))
		{
			return null;
		}
		final String wanted = plain(step.getMinigame());
		for (int spell : SPELLS) { ring(graphics, client.getWidget(spell)); }
		markMenu(graphics, wanted);
		markGrouping(graphics, wanted);
		return null;
	}

	/** On a step with more to do after the teleport, whether the player is past it. */
	static boolean landed(Step step, QuestHelperSteps.Instruction now)
	{
		return step.getJourney() != null && now != null && now != step.getJourney();
	}

	private void markMenu(Graphics2D graphics, String wanted)
	{
		final Widget list = client.getWidget(InterfaceID.Minigames.MINIGAMES);
		if (!shown(list)) { return; }
		final Widget scrollbar = client.getWidget(InterfaceID.Minigames.SCROLLBAR);
		for (int id = InterfaceID.Minigames.MINIGAME_21; id <= InterfaceID.Minigames.MINIGAME_1; id++)
		{
			final Widget entry = client.getWidget(id);
			if (shown(entry) && find(entry, wanted, 0) != null)
			{
				ringInList(graphics, entry, list, scrollbar);
				return;
			}
		}
		final Widget name = find(list, wanted, 0);
		if (name != null)
		{
			ringInList(graphics, name, list, scrollbar);
		}
		else if (!wanted.equals(missed))
		{
			missed = wanted;
			final StringBuilder said = new StringBuilder();
			describe(list, said, 0);
			log.warn("no \"{}\" in the minigame menu, which says:{}", wanted, said);
		}
	}

	/** Every text in an interface with its id, for the log. */
	private static void describe(Widget from, StringBuilder said, int depth)
	{
		if (from == null || depth > MAX_DEPTH) { return; }
		if (!plain(from.getText()).isEmpty() || !plain(from.getName()).isEmpty())
		{
			said.append(' ').append(from.getId()).append('[').append(from.getIndex()).append("]=")
				.append(from.getText()).append('/').append(from.getName()).append(from.isHidden() ? " hidden;" : ";");
		}
		for (Widget[] children : new Widget[][]{from.getChildren(), from.getStaticChildren(), from.getNestedChildren()})
		{
			if (children == null) { continue; }
			for (Widget child : children) { describe(child, said, depth + 1); }
		}
	}

	private void markGrouping(Graphics2D graphics, String wanted)
	{
		final Widget chosen = client.getWidget(InterfaceID.Grouping.CURRENTGAME);
		if (!shown(chosen)) { return; }
		final Widget list = client.getWidget(InterfaceID.Grouping.DROPDOWN_CONTENTS);
		if (find(chosen, wanted, 0) != null)
		{
			ring(graphics, client.getWidget(InterfaceID.Grouping.TELEPORT));
		}
		else if (shown(list))
		{
			final Widget entry = find(list, wanted, 0);
			if (entry != null)
			{
				ringInList(graphics, entry, list, client.getWidget(InterfaceID.Grouping.DROPDOWN_SCROLLBAR));
			}
		}
		else
		{
			ring(graphics, client.getWidget(InterfaceID.Grouping.DROPDOWN_TOP));
		}
	}

	/** An entry scrolled out of sight still has a place, over whatever is drawn there. */
	private void ringInList(Graphics2D graphics, Widget entry, Widget list, Widget scrollbar)
	{
		final Rectangle at = entry.getBounds();
		final Rectangle window = list.getBounds();
		if (!inSight(at, window))
		{
			ring(graphics, scrollbar);
			return;
		}
		final Shape before = graphics.getClip();
		graphics.clipRect(window.x - PADDING, window.y - PADDING,
			window.width + 2 * PADDING, window.height + 2 * PADDING);
		Ring.draw(graphics, at, config.highlightColor(), PADDING);
		graphics.setClip(before);
	}

	/** At least half of it, so there is something to read and to click. */
	static boolean inSight(Rectangle entry, Rectangle window)
	{
		final Rectangle seen = entry.intersection(window);
		return !seen.isEmpty() && seen.height * 2 >= entry.height;
	}

	private void ring(Graphics2D graphics, Widget widget)
	{
		if (shown(widget) && !widget.getBounds().isEmpty())
		{
			Ring.draw(graphics, widget.getBounds(), config.highlightColor(), PADDING);
		}
	}

	private static boolean shown(Widget widget)
	{
		return widget != null && !widget.isHidden() && widget.getBounds() != null;
	}

	/** The part of an interface that carries this name, or null. */
	static Widget find(Widget from, String wanted, int depth)
	{
		if (from == null || from.isHidden() || depth > MAX_DEPTH) { return null; }
		// The menu writes "Soul Wars" and "Isle of Souls" below it as one text.
		if (plain(from.getText()).startsWith(wanted) || plain(from.getName()).startsWith(wanted)) { return from; }
		for (Widget[] children : new Widget[][]{from.getChildren(), from.getStaticChildren(), from.getNestedChildren()})
		{
			if (children == null) { continue; }
			for (Widget child : children)
			{
				final Widget found = find(child, wanted, depth + 1);
				if (found != null) { return found; }
			}
		}
		return null;
	}

	/** Letters alone: colour tags, line breaks, apostrophes and a plural differ from place to place. */
	static String plain(String name)
	{
		if (name == null) { return ""; }
		final String letters = name.replaceAll("<[^>]*>", "").toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "");
		return letters.endsWith("s") ? letters.substring(0, letters.length() - 1) : letters;
	}
}
