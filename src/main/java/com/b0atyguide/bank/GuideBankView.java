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

import java.util.function.IntPredicate;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginManager;
import net.runelite.client.plugins.banktags.BankTagsPlugin;
import net.runelite.client.plugins.banktags.BankTagsService;
import net.runelite.client.plugins.banktags.TagManager;

/**
 * Narrows the open bank to one step's items, through RuneLite's own Bank Tags.
 *
 * <p>The tag is virtual and only ours: the player's tags are not written to. A
 * tab or search the player opens themselves wins until the bank is next opened.
 *
 * <p>Client thread only.
 */
@Singleton
public class GuideBankView
{
	private static final String TAG = "guide list";
	private static final String TAB_KEY = "tab";

	@Inject
	private PluginManager plugins;

	@Inject
	private TagManager tags;

	@Inject
	private ConfigManager configManager;

	/** The step shown since the bank was opened. */
	private String shownFor;

	/** What the player last asked for with the button in this bank, or null. */
	private Boolean asked;

	/** Whether the bank is showing only our list now. */
	public boolean isShowing()
	{
		final BankTagsService service = service();
		return service != null && TAG.equals(service.getActiveTag());
	}

	/** Without Bank Tags there is nothing to narrow the bank with. */
	public boolean isAvailable() { return service() != null; }

	/** True or false once the button has been pressed since the bank was opened, else null. */
	public Boolean getAsked() { return asked; }

	/** The button: the list wins over whatever tab is open now. */
	public void showAsked(String stepId, IntPredicate wanted)
	{
		asked = true;
		shownFor = null;
		show(stepId, wanted);
	}

	/** The button again: the whole bank, and it stays that way until it is next opened. */
	public void hideAsked()
	{
		asked = false;
		close(true);
	}

	/** Whether this step's list has been put up since the bank was opened. */
	public boolean isFor(String stepId) { return stepId.equals(shownFor); }

	public void show(String stepId, IntPredicate wanted)
	{
		final BankTagsService service = service();
		if (service == null || stepId.equals(shownFor)) { return; }
		// Moving on to the next list must not pull the player out of a tab of their own.
		final String active = service.getActiveTag();
		final boolean theirs = shownFor != null && active != null && !TAG.equals(active);
		shownFor = stepId;
		if (theirs) { return; }

		tags.registerTag(TAG, wanted::test);
		// Bank Tags remembers the last tab opened. That should stay the player's.
		final String remembered = configManager.getConfiguration(BankTagsPlugin.CONFIG_GROUP, TAB_KEY);
		service.openBankTag(TAG, BankTagsService.OPTION_NO_LAYOUT);
		configManager.setConfiguration(BankTagsPlugin.CONFIG_GROUP, TAB_KEY, remembered == null ? "" : remembered);
	}

	/** Next time the bank opens, start from the list again. */
	public void bankClosed()
	{
		shownFor = null;
		asked = null;
	}

	/** Give the whole bank back, if it is ours that is showing. */
	public void close(boolean bankOpen)
	{
		shownFor = null;
		final BankTagsService service = bankOpen ? service() : null;
		if (service != null && TAG.equals(service.getActiveTag())) { service.closeBankTag(); }
	}

	public void shutDown(boolean bankOpen)
	{
		close(bankOpen);
		asked = null;
		tags.unregisterTag(TAG);
	}

	/** Null while the player has Bank Tags switched off: the marks work without it. */
	private BankTagsService service()
	{
		for (Plugin plugin : plugins.getPlugins())
		{
			if (plugin instanceof BankTagsService)
			{
				return plugins.isPluginEnabled(plugin) ? (BankTagsService) plugin : null;
			}
		}
		return null;
	}
}
