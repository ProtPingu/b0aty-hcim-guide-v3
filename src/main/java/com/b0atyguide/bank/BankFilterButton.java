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

import com.b0atyguide.overlay.GuideIcon;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.SoundEffectID;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.JavaScriptCallback;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetType;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.game.SpriteManager;
import net.runelite.client.game.SpriteOverride;

/**
 * The button in the bank that switches between the step's items and everything.
 *
 * <p>Sits beside the one Quest Helper adds, and looks and works the same way.
 *
 * <p>Client thread only.
 */
@Singleton
public class BankFilterButton
{
	/** Quest Helper's own button starts at 408. */
	private static final int X = 381;
	private static final int Y = 5;
	private static final int SIZE = 25;
	private static final int INSET = 3;
	private static final int BUTTON = 195;
	private static final int BUTTON_PRESSED = 196;
	private static final String NAME = "<col=ff9040>Pingu's guide</col>";

	/** Quest Helper and Bank Tags close their own view on this wording. */
	private static final String ACTION = "View tag tab";

	/** Ours alone: the client numbers its own overrides from the other end. */
	private static final int ICON = -0xB0A7;

	private static final class Icon implements SpriteOverride
	{
		@Override
		public int getSpriteId() { return ICON; }

		@Override
		public String getFileName() { return GuideIcon.BANK_RESOURCE; }
	}

	private final SpriteOverride[] icons = {new Icon()};

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private SpriteManager sprites;

	private Widget background;
	private Widget icon;
	private boolean iconLoaded;
	private Runnable onPress;

	/** Each tick the bank is open: put the button there if it is not, and show its state. */
	public void update(boolean pressed, Runnable whenPressed)
	{
		onPress = whenPressed;
		final Widget parent = client.getWidget(InterfaceID.Bankmain.UNIVERSE);
		if (parent == null) { return; }
		if (!isIn(parent, background))
		{
			if (!iconLoaded)
			{
				sprites.addSpriteOverrides(icons);
				iconLoaded = true;
			}
			background = add(parent, X, Y, SIZE, BUTTON);
			background.setName(NAME);
			background.setAction(1, ACTION);
			// Later, not now: this runs inside the game's own script for the click.
			background.setOnOpListener((JavaScriptCallback) event -> clientThread.invokeLater(this::press));
			background.setHasListener(true);
			icon = add(parent, X + INSET, Y + INSET, SIZE - 2 * INSET, ICON);
		}
		final int sprite = pressed ? BUTTON_PRESSED : BUTTON;
		if (background.getSpriteId() != sprite)
		{
			background.setSpriteId(sprite);
			background.revalidate();
		}
	}

	private void press()
	{
		if (onPress == null) { return; }
		client.playSoundEffect(SoundEffectID.UI_BOOP);
		onPress.run();
	}

	/** The bank throws its children away whenever it is rebuilt. */
	private static boolean isIn(Widget parent, Widget child)
	{
		return child != null && parent.getChild(child.getIndex()) == child;
	}

	private static Widget add(Widget parent, int x, int y, int size, int sprite)
	{
		final Widget widget = parent.createChild(-1, WidgetType.GRAPHIC);
		widget.setOriginalX(x);
		widget.setOriginalY(y);
		widget.setOriginalWidth(size);
		widget.setOriginalHeight(size);
		widget.setSpriteId(sprite);
		widget.revalidate();
		return widget;
	}

	public void remove()
	{
		onPress = null;
		if (background != null)
		{
			background.setHidden(true);
			icon.setHidden(true);
			background = null;
			icon = null;
		}
	}

	public void shutDown()
	{
		remove();
		if (iconLoaded)
		{
			sprites.removeSpriteOverrides(icons);
			iconLoaded = false;
		}
	}
}
