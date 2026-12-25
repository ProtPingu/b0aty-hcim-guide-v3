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
package com.b0atyguide.path;

import com.b0atyguide.data.Step;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.inject.Singleton;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.events.PluginMessage;

/**
 * The quickest way to a step that is a long way off: which teleport, which fairy ring.
 *
 * <p>Worked out by the Shortest Path plugin, which knows what the player has
 * unlocked, wears and carries runes for. It is asked with its documented
 * {@code query} message, which shows nothing. Only when the answer uses a
 * teleport or some other lift is its route put on screen; a walk keeps this
 * plugin's own line.
 *
 * <p>Client thread only.
 */
@Singleton
public final class QuickRoute
{
	private static final String NAMESPACE = "shortestpath";
	/** Nearer than this there is nothing to gain. */
	private static final int FAR = 40;
	/** Asked again once the player has moved this far, which taking a teleport always does. */
	private static final int MOVED = 40;
	/** A door, a ladder and a shortcut join places nearer than this. */
	private static final int LIFT = 60;
	private static final int ANSWER_TICKS = 25;
	private static final int TRIES = 3;
	private static final int SAME_PLACE = 10;
	/** Dungeons are drawn this far north of the ground above them. */
	private static final int UNDERGROUND = 6400;

	private static final Pattern RING = Pattern.compile("[A-D] [I-L] [P-S]( - [A-D] [I-L] [P-S])*");
	private static final Pattern OBJECT_ID = Pattern.compile("\\s+\\d+$");
	private static final Pattern VERB = Pattern.compile(
		"^(?:Travel|Configure|Glider|Charter|Quick-Travel|Enter|Pull|Ride|Use|Fly|Pay-fare)\\s+(?=\\S)");

	private Set<WorldPoint> goals = Collections.emptySet();
	private String carrying;
	private WorldPoint askedFrom;
	private int asked;
	private int tries;
	/** Ticks since a question that has not been answered; -1 when none is open. */
	private int waiting = -1;
	private boolean again;
	private List<String> legs = Collections.emptyList();
	private String ring;
	/** Where the answer leads, until its route has been put on screen. */
	private WorldPoint toShow;
	/** The route this put on screen. */
	private WorldPoint sent;

	/**
	 * Once a tick.
	 *
	 * @param on whether Shortest Path is there and the setting is
	 * @param places where to go
	 * @param shown what Shortest Path's line leads to now, whoever asked for it
	 * @param draw whether the line is this plugin's to draw; during a quest it is Quest Helper's
	 * @param carried anything that changes when what is carried does
	 * @return a message to send, or null
	 */
	public PluginMessage tick(boolean on, Collection<WorldPoint> places, WorldPoint shown,
		boolean draw, WorldPoint player, String carried)
	{
		if (!on || player == null)
		{
			final boolean mine = shown != null && shown.equals(sent);
			reset();
			return mine ? ShortestPathBridge.clearMessage() : null;
		}
		final Set<WorldPoint> wanted = new HashSet<>(places);
		if (!wanted.equals(goals))
		{
			goals = wanted;
			forgetAnswer();
			askedFrom = null;
			tries = 0;
			if (sent != null && !near(goals, sent))
			{
				final boolean mine = sent.equals(shown);
				sent = null;
				if (mine) { return ShortestPathBridge.clearMessage(); }
			}
		}
		if (goals.isEmpty() || distance(goals, player) < FAR)
		{
			forgetAnswer();
			askedFrom = null;
			return null;
		}
		if (waiting >= 0 && ++waiting > ANSWER_TICKS)
		{
			waiting = -1;
			again = true;
		}
		if (toShow != null)
		{
			final WorldPoint target = toShow;
			toShow = null;
			// Never over a route the player asked for themselves.
			if (draw && !target.equals(shown) && (shown == null || shown.equals(sent) || near(goals, shown)))
			{
				sent = target;
				return new PluginMessage(NAMESPACE, "path", Collections.singletonMap("target", target));
			}
		}
		final boolean moved = askedFrom == null || flat(askedFrom, player) >= MOVED
			|| !Objects.equals(carrying, carried);
		if (moved) { tries = 0; }
		if (waiting >= 0 && !moved || !moved && !(again && tries < TRIES)) { return null; }
		again = false;
		tries++;
		waiting = 0;
		askedFrom = player;
		carrying = carried;
		asked++;
		final Map<String, Object> data = new HashMap<>();
		data.put("id", id());
		data.put("start", player);
		data.put("target", goals);
		return new PluginMessage(NAMESPACE, "query", data);
	}

	/** Every message on the bus. */
	public void onMessage(PluginMessage message)
	{
		if (!NAMESPACE.equals(message.getNamespace()) || !"result".equals(message.getName())
			|| message.getData() == null || waiting < 0 || !id().equals(message.getData().get("id")))
		{
			return;
		}
		waiting = -1;
		final Map<String, Object> answer = message.getData();
		if ("CANCELLED".equals(answer.get("reason")))
		{
			// Another route was asked for in the meantime.
			again = true;
			return;
		}
		legs = Collections.emptyList();
		ring = null;
		toShow = null;
		if (!Boolean.TRUE.equals(answer.get("reached"))) { return; }
		read(answer.get("transports"));
		if (!legs.isEmpty() && answer.get("target") instanceof WorldPoint)
		{
			toShow = (WorldPoint) answer.get("target");
		}
	}

	private void read(Object transports)
	{
		if (!(transports instanceof Collection)) { return; }
		final List<String> found = new ArrayList<>();
		for (Object one : (Collection<?>) transports)
		{
			if (!(one instanceof Map)) { continue; }
			final Map<?, ?> transport = (Map<?, ?>) one;
			final String leg = describe(text(transport.get("objectInfo")), text(transport.get("displayInfo")),
				transport.get("origin"), transport.get("destination"));
			// Two things standing on one tile that lead to the same place are one leg.
			if (leg == null || found.contains(leg)) { continue; }
			found.add(leg);
			if (ring == null && leg.startsWith(RING_LEG)) { ring = leg.substring(RING_LEG.length()); }
		}
		legs = Collections.unmodifiableList(found);
	}

	private static final String RING_LEG = "Fairy ring: ";

	/** What to say about one hop, or null for a door or a ladder on the way. */
	static String describe(String object, String info, Object from, Object to)
	{
		if (object.toLowerCase(java.util.Locale.ROOT).contains("fairy ring"))
		{
			// The log has no line for Zanaris itself; B K S goes to the same place.
			final Matcher code = RING.matcher(info.replace("ZANARIS", "B K S"));
			return code.find() ? RING_LEG + code.group() : null;
		}
		if (object.isEmpty())
		{
			return info.isEmpty() ? null : info;
		}
		if (!(from instanceof WorldPoint) || !(to instanceof WorldPoint)
			|| flat((WorldPoint) from, (WorldPoint) to) < LIFT)
		{
			return null;
		}
		final String name = VERB.matcher(OBJECT_ID.matcher(object).replaceFirst("")).replaceFirst("");
		return info.isEmpty() || name.startsWith(info) ? name : name + " (" + info + ")";
	}

	/** Each teleport and lift still ahead, in order; empty when walking is as quick. */
	public List<String> getLegs()
	{
		return legs;
	}

	/** Whether Shortest Path's line is showing this route, so nothing else should point elsewhere. */
	public boolean isLeading()
	{
		return !legs.isEmpty() && sent != null;
	}

	/** The code to dial: the route's, or the one the step itself names. "C K S", or null. */
	public String ringFor(Step step)
	{
		if (step != null && step.getFairyRing() != null)
		{
			return String.join(" ", step.getFairyRing().split(""));
		}
		return ring;
	}

	/**
	 * Whether the step leaves it to the player how to get there.
	 *
	 * <p>"Take the Lady of the Waves" is a diary task: the quickest way would
	 * arrive without doing it.
	 */
	public static boolean mayChoose(Step step)
	{
		if (step == null) { return false; }
		if (step.getFairyRing() != null) { return true; }
		return step.getTravel() == null && step.getTeleport() == null && step.getSpell() == null
			&& step.getMinigame() == null && step.getJourney() == null && step.getCourse() == null
			&& (ANY_WAY.matcher(step.getText()).find() || !OWN_WAY.matcher(step.getText()).find());
	}

	private static final Pattern ANY_WAY = Pattern.compile("(?i)\\bteleport (?:anywhere|to a bank)\\b");

	private static final Pattern OWN_WAY = Pattern.compile("(?i)\\b(?:teleport|teletab|boat|ship|ferry|charter|"
		+ "canoe|glider|balloon|mine ?cart|carpet|spirit tree|fairy ring|lever|portal|obelisk|shortcut|waves|quetzal|"
		+ "renu|chronicle|home tele|run to|walk to)\\b|->");

	public void reset()
	{
		goals = Collections.emptySet();
		askedFrom = null;
		sent = null;
		again = false;
		tries = 0;
		forgetAnswer();
	}

	private void forgetAnswer()
	{
		legs = Collections.emptyList();
		ring = null;
		toShow = null;
		waiting = -1;
	}

	private String id()
	{
		return "b0atyguide-" + asked;
	}

	private static String text(Object value)
	{
		return value == null ? "" : value.toString().trim();
	}

	private static boolean near(Collection<WorldPoint> places, WorldPoint at)
	{
		return places.stream().anyMatch(place -> straight(place, at) <= SAME_PLACE);
	}

	private static int distance(Collection<WorldPoint> places, WorldPoint at)
	{
		return places.stream().mapToInt(place -> flat(place, at)).min().orElse(Integer.MAX_VALUE);
	}

	private static int straight(WorldPoint a, WorldPoint b)
	{
		return Math.max(Math.abs(a.getX() - b.getX()), Math.abs(a.getY() - b.getY()));
	}

	/** A cellar is right below its house. */
	private static int flat(WorldPoint a, WorldPoint b)
	{
		return Math.min(straight(a, b), Math.max(Math.abs(a.getX() - b.getX()),
			Math.abs(Math.abs(a.getY() - b.getY()) - UNDERGROUND)));
	}
}
