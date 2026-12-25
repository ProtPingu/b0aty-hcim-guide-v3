package com.b0atyguide.plan;

import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.Point;
import net.runelite.api.widgets.WidgetItem;
import net.runelite.client.ui.overlay.WidgetItemOverlay;
import net.runelite.client.ui.overlay.tooltip.Tooltip;
import net.runelite.client.ui.overlay.tooltip.TooltipManager;

/** Says what an item in the bag is still wanted for, while the mouse is on it. */
public class KeepOverlay extends WidgetItemOverlay
{
	private final Client client;
	private final Planner planner;
	private final TooltipManager tooltips;

	@Inject
	KeepOverlay(Client client, Planner planner, TooltipManager tooltips)
	{
		this.client = client;
		this.planner = planner;
		this.tooltips = tooltips;
		showOnInventory();
	}

	@Override
	public void renderItemOverlay(Graphics2D graphics, int itemId, WidgetItem item)
	{
		final Point mouse = client.getMouseCanvasPosition();
		if (mouse == null || client.isMenuOpen() || !item.getCanvasBounds().contains(mouse.getX(), mouse.getY())) { return; }
		final String wanted = planner.keepFor(itemId, item.getQuantity());
		if (wanted != null) { tooltips.add(new Tooltip("Keep " + wanted)); }
	}
}
