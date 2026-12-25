package com.b0atyguide.overlay;

import static org.junit.Assert.*;
import net.runelite.client.ui.FontManager;
import com.b0atyguide.StepBoxSize;
import com.b0atyguide.data.GuideLoader;
import com.b0atyguide.data.Section;
import com.b0atyguide.data.Step;
import com.b0atyguide.look.Look;
import com.google.gson.Gson;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

/** Nothing the box says ends up outside it. */
public class StepCardTest
{
	private static final int ROOM = 1600;
	private static final int TALL = 5000;

	private final StepCard card = new StepCard();

	private static BufferedImage paint(StepCard card, int fontSize, int least, int most, Dimension[] size)
	{
		final BufferedImage image = new BufferedImage(ROOM, TALL, BufferedImage.TYPE_INT_ARGB);
		final Graphics2D graphics = image.createGraphics();
		graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, fontSize));
		size[0] = card.draw(graphics, least, most, Color.CYAN);
		graphics.dispose();
		return image;
	}

	private static void assertInside(String what, BufferedImage image, Dimension size)
	{
		assertTrue(what + " is " + size, size.width < ROOM && size.height < TALL);
		final int[] pixels = image.getRGB(0, 0, ROOM, TALL, null, 0, ROOM);
		for (int i = 0; i < pixels.length; i++)
		{
			if (pixels[i] != 0 && (i % ROOM > size.width || i / ROOM > size.height))
			{
				fail(what + " draws at " + i % ROOM + "," + i / ROOM + " outside " + size);
			}
		}
	}

	@Test
	public void theLongestStepsFitAtEverySize() throws Exception
	{
		final Step longest = new GuideLoader(new Gson()).loadBundled().getSections().stream()
			.map(Section::getSteps).flatMap(List::stream)
			.max((a, b) -> a.getText().length() - b.getText().length()).get();
		for (int fontSize : new int[]{11, 16, 24})
		{
			for (int[] widths : new int[][]{{160, 230}, {220, 340}, {120, 120}, {500, 500}})
			{
				card.start("A bank with a name that is much too long for the top of the box", 3, 20);
				card.text(longest.getText(), Look.SNOW);
				card.text("https://example.com/" + "long".repeat(30), Look.SNOW);
				card.say("Looking for", "Somebody whose name goes on and on for longer than a line", Color.CYAN);
				card.marked("Withdraw: Coins, Saw", Look.SNOW, Arrays.asList(new int[]{15, 20}, new int[]{10, 15}), Look.BEAK);
				final Dimension[] size = new Dimension[1];
				assertInside(fontSize + "pt, " + widths[0] + "-" + widths[1],
					paint(card, fontSize, widths[0], widths[1], size), size[0]);
			}
		}
	}

	@Test
	public void itGrowsAndShrinksWithWhatItSays()
	{
		final Dimension[] size = new Dimension[1];
		card.start("Bank 4", 1, 20);
		card.text("Talk to Aubury", Look.SNOW);
		paint(card, 16, 160, 230, size);
		final int small = size[0].height;
		card.start("Bank 4", 1, 20);
		card.text("Talk to Aubury", Look.SNOW);
		card.say("Still need", "Coins, Saw", Look.BEAK);
		paint(card, 16, 160, 230, size);
		assertTrue(size[0].height > small);
		card.start("Bank 4", 2, 20);
		card.text("Talk to Aubury", Look.SNOW);
		paint(card, 16, 160, 230, size);
		assertEquals(small, size[0].height);
	}

	/** A box this size is a hint in the corner, not a window over the game. */
	@Test
	public void anOrdinaryWithdrawStepStaysSmall()
	{
		final Dimension[] size = new Dimension[1];
		card.start("Bank 4", 1, 20);
		card.text("Withdraw: Coins, Saw, Hammer, Knife, Bronze Axe, Research Package, Tinderbox (7 Inventory Slots)", Look.SNOW);
		// In the font the small box is really drawn in.
		final Graphics2D graphics = new BufferedImage(400, 400, BufferedImage.TYPE_INT_ARGB).createGraphics();
		graphics.setFont(FontManager.getRunescapeSmallFont());
		size[0] = card.draw(graphics, StepBoxSize.SMALL.getLeast(), StepBoxSize.SMALL.getMost(), Color.CYAN);
		graphics.dispose();
		assertTrue(size[0].toString(), size[0].width <= 230 && size[0].height <= 90);
	}

	/** "Looking for Poisoned Sheep", on a step to drop the sheep feed. */
	@Test
	public void nothingIsLookedForThatIsNowhere()
	{
		final com.google.gson.Gson gson = new com.google.gson.Gson();
		final String named = "{\"name\":\"Poisoned Sheep\",\"ids\":%s,\"points\":%s}";
		final Class<com.b0atyguide.data.Target> as = com.b0atyguide.data.Target.class;
		assertFalse(CurrentStepOverlay.canBeFound(null));
		assertFalse(CurrentStepOverlay.canBeFound(gson.fromJson(String.format(named, "[]", "[]"), as)));
		assertTrue(CurrentStepOverlay.canBeFound(gson.fromJson(String.format(named, "[1]", "[]"), as)));
		assertTrue(CurrentStepOverlay.canBeFound(gson.fromJson(String.format(named, "[]", "[[1,2,0]]"), as)));
	}
}
