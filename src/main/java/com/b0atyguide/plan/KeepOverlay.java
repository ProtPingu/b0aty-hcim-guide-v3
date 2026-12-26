package com.b0atyguide.plan;

import com.b0atyguide.look.Look;
import com.b0atyguide.overlay.Ring;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.Point;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.WidgetItem;
import net.runelite.client.ui.overlay.WidgetItemOverlay;
import net.runelite.client.ui.overlay.tooltip.Tooltip;
import net.runelite.client.ui.overlay.tooltip.TooltipManager;

/** Says what an item in the bag is still wanted for, while the mouse is on it, and marks what is not wanted in the bank. */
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
		showOnBank();
	}

	@Override
	public void renderItemOverlay(Graphics2D graphics, int itemId, WidgetItem item)
	{
		final Rectangle bounds = item.getCanvasBounds();
		if (bounds == null) { return; }
		final boolean inBank = item.getWidget() != null && item.getWidget().getId() >>> 16 == InterfaceID.BANKMAIN;
		// A placeholder is nothing to clear out.
		final String done = item.getQuantity() < 1 ? null : planner.doneWith(itemId);
		if (inBank && done != null)
		{
			Ring.draw(graphics, bounds, Look.MIST, 1);
			Ring.drawWord(graphics, bounds, "Done", Look.MIST);
		}
		final Point mouse = client.getMouseCanvasPosition();
		if (mouse == null || client.isMenuOpen() || !bounds.contains(mouse.getX(), mouse.getY())) { return; }
		if (done != null)
		{
			tooltips.add(new Tooltip("Not needed any more: " + done));
			return;
		}
		if (inBank) { return; }
		final String wanted = planner.keepFor(itemId, item.getQuantity());
		if (wanted != null) { tooltips.add(new Tooltip("Keep " + wanted)); }
	}
}
