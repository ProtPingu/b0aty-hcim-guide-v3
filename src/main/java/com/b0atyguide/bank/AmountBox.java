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
import net.runelite.api.widgets.JavaScriptCallback;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetPositionMode;
import net.runelite.api.widgets.WidgetSizeMode;
import net.runelite.api.widgets.WidgetTextAlignment;
import net.runelite.api.widgets.WidgetType;
import net.runelite.client.util.Text;

/**
 * The number the step needs, to click when the bank asks how many.
 *
 * <p>Clicking it fills the box in. Nothing leaves the bank until the player
 * presses Enter, so the withdrawal stays theirs.
 */
@Singleton
public final class AmountBox
{
	/** The box opens a tick or so after the click; a later one is about something else. */
	private static final int TICKS = 5;
	private static final int HEIGHT = 20;
	private static final int FROM_BOTTOM = 14;
	private static final int WHITE = 0xffffff;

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
		if (needed > 0) { offer(box, needed); }
	}

	private void offer(Widget box, int needed)
	{
		final Widget[] there = box.getDynamicChildren();
		if (line == null || there == null || !Arrays.asList(there).contains(line))
		{
			line = box.createChild(-1, WidgetType.TEXT);
		}
		final Widget text = line;
		final int colour = config.highlightColor().getRGB() & 0xffffff;
		text.setText("Click to enter " + needed);
		text.setTextColor(colour);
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
		text.setAction(0, "Enter " + needed);
		text.setHasListener(true);
		text.setOnMouseOverListener((JavaScriptCallback) event -> text.setTextColor(WHITE));
		text.setOnMouseLeaveListener((JavaScriptCallback) event -> text.setTextColor(colour));
		text.setOnOpListener((JavaScriptCallback) event -> type(needed));
		text.setHidden(false);
		text.revalidate();
	}

	private void type(int amount)
	{
		final Widget input = client.getWidget(InterfaceID.Chatbox.MES_TEXT2);
		if (input == null || client.getVarcIntValue(VarClientID.MESLAYERMODE) <= 0) { return; }
		client.setVarcStrValue(VarClientID.MESLAYERINPUT, String.valueOf(amount));
		// The star is the box's own cursor.
		input.setText(amount + "*");
	}

	public void clear()
	{
		if (line != null) { line.setHidden(true); }
	}
}
