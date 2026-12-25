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

import com.b0atyguide.B0atyGuideConfig;
import com.b0atyguide.data.Step;
import com.b0atyguide.progress.InventoryActionProgress;
import com.b0atyguide.overlay.SceneTracker;
import com.b0atyguide.overlay.Ring;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.Point;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetUtil;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.WidgetItem;
import net.runelite.client.ui.overlay.WidgetItemOverlay;
import net.runelite.client.ui.overlay.tooltip.Tooltip;
import net.runelite.client.ui.overlay.tooltip.TooltipManager;

/**
 * Rings items in the bank that the current bank's withdraw list asks for and
 * the player is not carrying.
 *
 * <p>Only ever draws on things that are missing. Marking everything on the list
 * would highlight most of the bank tab and say nothing; marking only the gap is
 * the useful signal, and it disappears as the gap closes.
 */
public class WithdrawOverlay extends WidgetItemOverlay
{
	private static final int PADDING = 1;
	private final ItemHighlightTargets targets = new ItemHighlightTargets();

	@Inject
	private WithdrawTracker tracker;

	@Inject
	private BankHelper helper;

	@Inject
	private SceneTracker scene;

	@Inject
	private B0atyGuideConfig config;

	@Inject
	private InventoryActionProgress actionProgress;

	@Inject
	private Client client;

	@Inject
	private TooltipManager tooltips;

	@Inject
	WithdrawOverlay()
	{
		showOnBank();
		showOnInventory();
		showOnEquipment();
	}

	@Override
	public void renderItemOverlay(Graphics2D graphics, int itemId, WidgetItem item)
	{
		// Several different things, drawn the same way: something still to
		// withdraw, the item this step travels with, and what the quest is
		// waiting on. Only the first is "missing" -- the player usually has the
		// other two -- so they are separate questions.
		if (in(item, InterfaceID.WORNITEMS))
		{
			// "Ardy Cloak", when it is on the player's back: its teleport is on the worn item.
			// Nothing else is looked for there, or what was just put on would still say "Wear".
			if (config.showTeleportItem() && tracker.isTeleport(itemId))
			{
				mark(graphics, item, "Teleport", scene.getStep() == null ? "" : scene.getStep().getText());
			}
			// Plague robes to drop are worn to the end of the quest, and have to come off first.
			else if (config.highlightWithdrawItems() && "Drop".equals(targets.partWord(scene.getStep(), itemId)))
			{
				mark(graphics, item, "Off", scene.getStep().getText());
			}
			return;
		}
		final boolean inBank = in(item, InterfaceID.BANKMAIN);
		if (inBank ? renderBankPlan(graphics, itemId, item) : renderDeposit(graphics, itemId, item))
		{
			return;
		}
		final boolean travel = !inBank && config.showTeleportItem() && tracker.isTeleport(itemId);

		// What Quest Helper would ring for the step the quest is on. In the
		// inventory, where the player is about to click it, and only for the
		// instruction in force -- the rest of the quest's shopping list is not
		// what they need right now.
		final String quest = !inBank && config.showQuestSteps()
			&& questMarksItems(scene.getStep())
			? targets.questWord(scene.getInstruction(), itemId) : null;

		// Explicit interaction operands only. Products and supplies do not tell
		// the player to click an item; a completed recipe stops ringing inputs.
		final String itself = !inBank && config.highlightWithdrawItems()
			&& !actionProgress.finished(scene.getStep()) && !isSettled(scene.getStep(), itemId)
			? targets.useWord(scene.getStep(), itemId) : null;

		// "Drop Glough's Key", "Sell Silk". Rung for as long as it is carried,
		// whatever else the step is about.
		final String parting = !inBank && config.highlightWithdrawItems()
			? targets.partWord(scene.getStep(), itemId) : null;

		// Only in the bank. Ringing a withdraw item in the inventory too means
		// the ones already taken out keep glowing while the player works down
		// the list, which reads as "still missing" when it is the opposite.
		final boolean needed = config.highlightWithdrawItems()
			&& tracker.isMissing(itemId)
			&& (!planned() || tracker.getQuestIds().contains(itemId))
			&& inBank;

		if (!travel && !needed && quest == null && itself == null && parting == null)
		{
			return;
		}

		final Rectangle bounds = item.getCanvasBounds();
		if (bounds == null)
		{
			return;
		}

		Ring.draw(graphics, bounds, config.highlightColor(), PADDING);
		if (inBank || !config.describeHighlightedItems())
		{
			return;
		}

		// The guide's own step outranks the quest running underneath it.
		final String word = parting != null ? parting
			: itself != null ? itself
			: quest != null ? quest : "Teleport";
		Ring.drawWord(graphics, bounds, word, config.highlightColor());
		if (hovered(bounds))
		{
			final boolean fromQuest = parting == null && itself == null && quest != null;
			// The travel item comes from another tracker, a tick apart from this one.
			final String told = fromQuest ? scene.getInstruction().getText()
				: scene.getStep() == null ? "" : scene.getStep().getText();
			if (!told.isEmpty()) { tooltips.add(new Tooltip(ItemDescription.wrap(told))); }
		}
	}

	/**
	 * Whether the quest's own items are marked as well as the step's.
	 *
	 * <p>"Use Knife on Banana" is about the knife and nothing else. "Complete the quest (Use page on
	 * Kharedst's Memoirs)" is the whole quest first, and its book to read went unmarked.
	 */
	static boolean questMarksItems(Step step)
	{
		return step == null || step.getInventoryAction() == null || step.isQuestFollow();
	}

	private boolean isSettled(Step step, int itemId)
	{
		return step != null && step.getInventoryAction() != null
			&& step.getInventoryAction().isSettled(itemId, tracker.carried());
	}

	/** The step has a list of its own, so later steps' items can wait. */
	private boolean planned()
	{
		return helper.getAdvice() != null;
	}

	/** An item to take out, with how many, or one to drag to another slot. */
	private boolean renderBankPlan(Graphics2D graphics, int itemId, WidgetItem item)
	{
		if (config.highlightInterfaces() && helper.isToMove(itemId))
		{
			mark(graphics, item, "Drag", helper.getPart().getSay());
			return true;
		}
		if (!config.highlightWithdrawItems())
		{
			return false;
		}
		final int plain = helper.plain(itemId);
		for (Fetch wanted : helper.getFetch())
		{
			if (wanted.getIds().contains(plain))
			{
				mark(graphics, item, wanted.getWord(), "Withdraw " + wanted.getName() + ", needed for this step");
				return true;
			}
		}
		final BankAdvice advice = helper.getAdvice();
		if (advice == null)
		{
			return false;
		}
		final String word = advice.takeWord(plain);
		if (word == null)
		{
			return false;
		}
		mark(graphics, item, word, advice.takeDescription(plain));
		return true;
	}

	/** Something carried to a bank that this step does not need. */
	private boolean renderDeposit(Graphics2D graphics, int itemId, WidgetItem item)
	{
		final int over = helper.surplus(helper.plain(itemId));
		if (over > 0 && helper.isBankOpen())
		{
			mark(graphics, item, "Put back " + over, "That is " + over + " more than this step needs");
			return true;
		}
		final BankAdvice advice = helper.getAdvice();
		if (advice == null || !config.markDeposits() || !advice.isDeposit(helper.plain(itemId)))
		{
			return false;
		}
		final String word = advice.depositWord(helper.plain(itemId));
		mark(graphics, item, word, word.equals("Deposit") ? "Not needed for this step" : word + ", the rest stays with you");
		return true;
	}

	private void mark(Graphics2D graphics, WidgetItem item, String word, String description)
	{
		final Rectangle bounds = item.getCanvasBounds();
		if (bounds == null)
		{
			return;
		}
		Ring.draw(graphics, bounds, config.highlightColor(), PADDING);
		if (!config.describeHighlightedItems())
		{
			return;
		}
		Ring.drawWord(graphics, bounds, word, config.highlightColor());
		if (hovered(bounds))
		{
			tooltips.add(new Tooltip(ItemDescription.wrap(description)));
		}
	}

	private boolean hovered(Rectangle bounds)
	{
		final Point mouse = client.getMouseCanvasPosition();
		return mouse != null && bounds.contains(mouse.getX(), mouse.getY()) && !client.isMenuOpen();
	}

	/** Release selected guide data on profile changes and plugin shutdown. */
	public void clear()
	{
		targets.clear();
	}

	/**
	 * Whether this slot is in the bank, or among what is worn, rather than the inventory.
	 *
	 * <p>One overlay draws over all of them, so the container has to be asked.
	 */
	private static boolean in(WidgetItem item, int container)
	{
		final Widget widget = item.getWidget();
		return widget != null
			&& WidgetUtil.componentToInterface(widget.getId()) == container;
	}
}
