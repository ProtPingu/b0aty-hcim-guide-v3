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
package com.b0atyguide.quest;

import java.lang.reflect.InvocationTargetException;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginManager;

/**
 * Runs the installed Quest Helper for the quest the guide is on, and closes it
 * again where the guide gets off.
 *
 * <p>Quest Helper decides which of its branches applies from conditions this
 * plugin can only partly read. Letting it do that itself is exact for every
 * quest; when it is missing, switched off or has changed shape, the plugin's
 * own copy of the steps carries on as before.
 *
 * <p>Hub plugins live in their own class loader, so there is no type to compile
 * against and its few public methods are looked up by name.
 */
@Slf4j
@Singleton
public class QuestGuide
{
	private static final String PLUGIN = "com.questhelper.QuestHelperPlugin";
	private static final String QUESTS = "com.questhelper.questinfo.QuestHelperQuest";
	/** Quest Helper closes everything as a login settles, so one try is not always enough. */
	private static final int TRIES = 4;
	private static final int TICKS_BETWEEN_TRIES = 3;
	/**
	 * How long after the guide gets off a quest one that is open is still its doing.
	 *
	 * <p>Quest Helper opens a quest by itself as the game says it has started,
	 * which is just as a "start this quest" step ends and the guide closes it.
	 */
	private static final int TICKS_TO_SETTLE = 10;

	/** The few things asked of Quest Helper, apart so the rules can be tested without it. */
	interface Helper
	{
		/** Its helper for this quest, or null. */
		Object find(String key) throws ReflectiveOperationException;

		Object selected() throws ReflectiveOperationException;

		void start(Object quest) throws ReflectiveOperationException;

		void stop() throws ReflectiveOperationException;
	}

	private final PluginManager pluginManager;
	private Plugin plugin;
	private Helper helper;
	private boolean broken;

	private String asked;
	private Object ours;
	/** Every quest the guide has had open. A new login or world does not make them the player's. */
	private final Set<Object> run = Collections.newSetFromMap(new IdentityHashMap<>());
	private int settling;
	private boolean reopens;
	private boolean seenRunning;
	private int tries;
	private int wait;
	private boolean guiding;
	private boolean closed;

	@Inject
	QuestGuide(PluginManager pluginManager)
	{
		this.pluginManager = pluginManager;
	}

	/** Whether Quest Helper is showing the way right now, so this plugin should not as well. */
	public boolean isGuiding()
	{
		return guiding;
	}

	/** Whether a quest was closed since last asked. */
	public boolean takeClosed()
	{
		final boolean was = closed;
		closed = false;
		return was;
	}

	/** Once a game tick: the quest the guide is on, or null when it is not on one. */
	public void follow(String key)
	{
		if (broken)
		{
			return;
		}
		try
		{
			final Helper found = installed();
			if (found == null)
			{
				forget();
				return;
			}
			follow(key, found);
		}
		catch (ReflectiveOperationException | LinkageError | RuntimeException e)
		{
			log.warn("Quest Helper cannot be driven, using the built-in quest steps", e);
			broken = true;
			forget();
		}
	}

	void follow(String key, Helper with) throws ReflectiveOperationException
	{
		final Object selected = with.selected();
		if (key == null)
		{
			// Only what the guide opened, or what opened itself as the guide
			// closed that. A quest the player picked is theirs.
			if (asked != null)
			{
				forget();
			}
			if (settling > 0)
			{
				settling--;
				if (selected != null && (run.contains(selected) || reopens))
				{
					with.stop();
					closed = true;
					reopens = true;
				}
			}
			return;
		}
		if (!key.equals(asked))
		{
			// More of the same quest comes under the same key, and skips this.
			forget();
			asked = key;
			ours = with.find(key);
			tries = TRIES;
			if (ours != null)
			{
				run.add(ours);
			}
			else if (selected != null && run.contains(selected))
			{
				with.stop();
				closed = true;
			}
		}
		if (ours == null)
		{
			return;
		}
		if (selected == ours)
		{
			seenRunning = true;
			guiding = true;
			return;
		}
		guiding = false;
		if (seenRunning && selected != null && run.contains(selected))
		{
			// An earlier quest of the guide's came back over the one it is on.
			seenRunning = false;
			tries = Math.max(tries, 1);
			wait = 0;
		}
		// Closed or swapped by the player after it ran, or over: leave it be.
		if (seenRunning || tries == 0 || wait-- > 0)
		{
			return;
		}
		tries--;
		wait = TICKS_BETWEEN_TRIES;
		with.start(ours);
	}

	/** A new login: Quest Helper has closed everything too. */
	public void forget()
	{
		asked = null;
		ours = null;
		seenRunning = false;
		tries = 0;
		wait = 0;
		guiding = false;
		settling = TICKS_TO_SETTLE;
		reopens = false;
	}

	/** The plugin is stopping; leave nothing of ours open. */
	public void close()
	{
		follow(null);
		run.clear();
		plugin = null;
		helper = null;
		broken = false;
	}

	private Helper installed() throws ReflectiveOperationException
	{
		if (plugin != null && pluginManager.getPlugins().contains(plugin))
		{
			return pluginManager.isPluginActive(plugin) ? helper : null;
		}
		plugin = null;
		helper = null;
		for (Plugin candidate : pluginManager.getPlugins())
		{
			if (PLUGIN.equals(candidate.getClass().getName()))
			{
				helper = new Installed(candidate);
				plugin = candidate;
				return pluginManager.isPluginActive(candidate) ? helper : null;
			}
		}
		return null;
	}

	/** "THE_RESTLESS_GHOST" and "therestlessghost" are the same quest. */
	static String keyOf(String constant)
	{
		return constant.replaceAll("[^A-Za-z0-9]", "").toLowerCase(Locale.ROOT);
	}

	private static final class Installed implements Helper
	{
		private final Object plugin;
		private final Map<String, Object> quests = new HashMap<>();

		Installed(Object plugin) throws ReflectiveOperationException
		{
			this.plugin = plugin;
			final Class<?> type = Class.forName(QUESTS, true, plugin.getClass().getClassLoader());
			for (Object quest : type.getEnumConstants())
			{
				quests.put(keyOf(((Enum<?>) quest).name()), quest);
			}
		}

		@Override
		public Object find(String key) throws ReflectiveOperationException
		{
			final Object quest = quests.get(key);
			return quest == null ? null : call(quest, "getQuestHelper");
		}

		@Override
		public Object selected() throws ReflectiveOperationException
		{
			return call(plugin, "getSelectedQuest");
		}

		@Override
		public void start(Object quest) throws ReflectiveOperationException
		{
			final Object manager = call(plugin, "getQuestManager");
			final Class<?> type = Class.forName("com.questhelper.questhelpers.QuestHelper", true,
				plugin.getClass().getClassLoader());
			// False: leave the sidebar on this plugin's own panel.
			manager.getClass().getMethod("startUpQuest", type, boolean.class).invoke(manager, quest, false);
		}

		@Override
		public void stop() throws ReflectiveOperationException
		{
			final Object manager = call(plugin, "getQuestManager");
			manager.getClass().getMethod("shutDownQuest", boolean.class).invoke(manager, true);
		}

		private static Object call(Object on, String method)
			throws NoSuchMethodException, IllegalAccessException, InvocationTargetException
		{
			return on.getClass().getMethod(method).invoke(on);
		}
	}
}
