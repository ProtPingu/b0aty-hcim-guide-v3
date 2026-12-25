package com.b0atyguide.bank;

import com.b0atyguide.B0atyGuideConfig;
import java.util.Arrays;
import java.util.Locale;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.FontID;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarClientID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetPositionMode;
import net.runelite.api.widgets.WidgetSizeMode;
import net.runelite.api.widgets.WidgetTextAlignment;
import net.runelite.api.widgets.WidgetType;
import net.runelite.client.util.Text;

/**
 * The number the step needs, shown when the bank asks how many.
 *
 * <p>Only words. The player types it: RuneLite counts a plugin that puts text
 * in the chatbox as autotyping, whoever clicked, and Jagex bans made input.
 */
@Singleton
public final class AmountBox
{
	/** The box opens a tick or so after the click; a later one is about something else. */
	private static final int TICKS = 5;
	private static final int HEIGHT = 20;
	private static final int FROM_BOTTOM = 14;

	private final Client client;
	private final B0atyGuideConfig config;
	private final BankHelper bankHelper;
	private Widget line;
	private int itemId = -1;
	private int banked;
	private int clickedOn;

	@Inject
	AmountBox(Client client, B0atyGuideConfig config, BankHelper bankHelper)
	{
		this.client = client;
		this.config = config;
		this.bankHelper = bankHelper;
	}

	/** The player clicked an option on an item in the bank. */
	public void clicked(String option, int shownId, int quantity)
	{
		itemId = isAsking(option) ? shownId : -1;
		banked = quantity;
		clickedOn = client.getTickCount();
	}

	static boolean isAsking(String option)
	{
		return option != null && "withdraw-x".equals(Text.removeTags(option).trim().toLowerCase(Locale.ROOT));
	}

	static boolean isAmount(String title)
	{
		return title != null && Text.removeTags(title).toLowerCase(Locale.ROOT).contains("amount");
	}

	/** The part of the chatbox that asks for something opened or shut. On the client thread, once it is drawn. */
	public void changed()
	{
		clear();
		if (!config.offerAmount() || itemId < 0 || client.getTickCount() - clickedOn > TICKS
			|| client.getVarcIntValue(VarClientID.MESLAYERMODE) <= 0) { return; }
		final Widget box = client.getWidget(InterfaceID.Chatbox.MES_LAYER);
		final Widget title = client.getWidget(InterfaceID.Chatbox.MES_TEXT);
		if (box == null || box.isHidden() || title == null || !isAmount(title.getText())) { return; }
		final int needed = Math.min(bankHelper.stillNeeded(itemId), banked);
		itemId = -1;
		if (needed > 0) { show(box, needed); }
	}

	private void show(Widget box, int needed)
	{
		final Widget[] there = box.getDynamicChildren();
		if (line == null || there == null || !Arrays.asList(there).contains(line))
		{
			line = box.createChild(-1, WidgetType.TEXT);
		}
		final Widget text = line;
		text.setText("You need " + needed);
		text.setTextColor(config.highlightColor().getRGB() & 0xffffff);
		text.setFontId(FontID.BOLD_12);
		text.setXPositionMode(WidgetPositionMode.ABSOLUTE_CENTER);
		text.setYPositionMode(WidgetPositionMode.ABSOLUTE_BOTTOM);
		text.setOriginalX(0);
		text.setOriginalY(FROM_BOTTOM);
		text.setWidthMode(WidgetSizeMode.MINUS);
		text.setOriginalWidth(0);
		text.setOriginalHeight(HEIGHT);
		text.setXTextAlignment(WidgetTextAlignment.CENTER);
		text.setYTextAlignment(WidgetTextAlignment.CENTER);
		text.setHidden(false);
		text.revalidate();
	}

	public void clear()
	{
		if (line != null) { line.setHidden(true); }
	}
}
