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

import java.awt.Color;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import javax.inject.Singleton;
import net.runelite.client.events.PluginMessage;

/**
 * Has Shortest Path draw its line in the guide's highlight colour.
 *
 * <p>Quest Helper sends its routes there, and they came out in that plugin's red
 * beside everything else in the guide's own colour. Its message protocol takes
 * settings to use for now, which leaves the player's saved ones alone. A clear
 * drops them again, so they are sent once more after one, and now and then in
 * case it was restarted.
 *
 * <p>Client thread only.
 */
@Singleton
public final class RouteColour
{
	private static final String NAMESPACE = "shortestpath";
	private static final String CONFIG = "config";
	private static final String PATH = "colourPath";
	private static final String CALCULATING = "colourPathCalculating";
	/** The spell to cast or the cloak to rub, which it rings for the next part of the way. */
	private static final String CLICK = "colourBankPickupHighlight";
	private static final int AGAIN_TICKS = 5;

	/** Settings another plugin asked for: sending ours alone would undo them. */
	private Map<Object, Object> others = Collections.emptyMap();
	private PluginMessage sent;
	private int wait;
	private boolean active;

	/** Every message on the bus, this one's own included. */
	public void onMessage(PluginMessage message)
	{
		if (message == sent || !NAMESPACE.equals(message.getNamespace())) { return; }
		if ("clear".equals(message.getName()))
		{
			others = Collections.emptyMap();
			wait = 0;
		}
		else if ("path".equals(message.getName()) && message.getData() != null
			&& message.getData().get(CONFIG) instanceof Map)
		{
			others = new HashMap<>((Map<?, ?>) message.getData().get(CONFIG));
			wait = 0;
		}
	}

	/**
	 * Once a tick.
	 *
	 * @param colour what to draw it in, or null to leave it alone
	 * @param own the colours the player has saved there, to put back
	 * @return a message to send, or null
	 */
	public PluginMessage tick(Color colour, Map<String, Color> own)
	{
		if (colour == null) { return restore(own); }
		if (active && --wait > 0) { return null; }
		active = true;
		wait = AGAIN_TICKS;
		final Map<Object, Object> settings = new HashMap<>(others);
		settings.putIfAbsent(PATH, colour);
		// It turns this one for a moment each time it works a route out.
		settings.putIfAbsent(CALCULATING, colour);
		settings.putIfAbsent(CLICK, colour);
		return message(settings);
	}

	/** Its own colours again, or null when they were never changed. */
	public PluginMessage restore(Map<String, Color> own)
	{
		if (!active) { return null; }
		active = false;
		wait = 0;
		final Map<Object, Object> settings = new HashMap<>(own);
		settings.putAll(others);
		return settings.isEmpty() ? null : message(settings);
	}

	/** Send at once, for a colour just picked. */
	public void changed() { wait = 0; }

	private PluginMessage message(Map<Object, Object> settings)
	{
		final Map<String, Object> data = new HashMap<>();
		// No route is asked for, which it reads as leaving the one there is.
		data.put("start", null);
		data.put("target", null);
		data.put(CONFIG, settings);
		sent = new PluginMessage(NAMESPACE, "path", data);
		return sent;
	}
}
