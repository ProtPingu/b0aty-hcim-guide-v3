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
import com.b0atyguide.path.QuickRoute;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/** At a fairy ring: the code to dial, and its line in the travel log to click instead. */
public class FairyRingOverlay extends Overlay
{
	private static final int PADDING = 2;
	private static final int GAP = 8;

	private final Client client;
	private final SceneTracker tracker;
	private final QuickRoute route;
	private final B0atyGuideConfig config;

	@Inject
	FairyRingOverlay(Client client, SceneTracker tracker, QuickRoute route, B0atyGuideConfig config)
	{
		this.client = client;
		this.tracker = tracker;
		this.route = route;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		final String code = config.quickestRoute() ? route.ringFor(tracker.getStep()) : null;
		if (code == null) { return null; }
		final Widget confirm = client.getWidget(InterfaceID.Fairyrings.CONFIRM);
		if (shown(confirm)) { write(graphics, "Dial " + code, confirm.getBounds()); }
		final Widget contents = client.getWidget(InterfaceID.FairyringsLog.CONTENTS);
		if (!shown(contents)) { return null; }
		final Widget row = row(contents, code);
		if (row == null) { return null; }
		if (!MinigameOverlay.inSight(row.getBounds(), contents.getBounds()))
		{
			final Widget scrollbar = client.getWidget(InterfaceID.FairyringsLog.SCROLLBAR);
			if (shown(scrollbar)) { Ring.draw(graphics, scrollbar.getBounds(), config.highlightColor(), PADDING); }
			return null;
		}
		final Shape before = graphics.getClip();
		final Rectangle window = contents.getBounds();
		graphics.clipRect(window.x - PADDING, window.y - PADDING,
			window.width + 2 * PADDING, window.height + 2 * PADDING);
		Ring.draw(graphics, row.getBounds(), config.highlightColor(), PADDING);
		graphics.setClip(before);
		return null;
	}

	private Widget row(Widget contents, String code)
	{
		// Four codes in a row is the fairy hideout, which has a line of its own.
		if (code.contains("-"))
		{
			final Widget hideout = client.getWidget(InterfaceID.FairyringsLog.HIDEOUT);
			return shown(hideout) ? hideout : null;
		}
		final Widget favourites = client.getWidget(InterfaceID.FairyringsLog.FAVES);
		for (Widget from : new Widget[]{favourites, contents})
		{
			if (!shown(from)) { continue; }
			for (Widget[] rows : new Widget[][]{from.getStaticChildren(), from.getDynamicChildren()})
			{
				if (rows == null) { continue; }
				for (Widget row : rows)
				{
					if (shown(row) && isCode(row.getText(), code)) { return row; }
				}
			}
		}
		return null;
	}

	/** Shortest Path writes in front of the code, so only its end is looked at. */
	static boolean isCode(String text, String code)
	{
		return text != null && text.replaceAll("<[^>]*>", "").trim().endsWith(code);
	}

	private void write(Graphics2D graphics, String text, Rectangle over)
	{
		final Font previous = graphics.getFont();
		graphics.setFont(FontManager.getRunescapeBoldFont());
		final FontMetrics metrics = graphics.getFontMetrics();
		final int x = over.x + (over.width - metrics.stringWidth(text)) / 2;
		final int y = over.y - GAP;
		graphics.setColor(Color.BLACK);
		graphics.drawString(text, x + 1, y + 1);
		graphics.setColor(config.highlightColor());
		graphics.drawString(text, x, y);
		graphics.setFont(previous);
	}

	private static boolean shown(Widget widget)
	{
		return widget != null && !widget.isHidden() && widget.getBounds() != null && !widget.getBounds().isEmpty();
	}
}
