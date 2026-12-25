package com.b0atyguide.overlay;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.awt.Rectangle;
import java.lang.reflect.Proxy;
import net.runelite.api.widgets.Widget;
import org.junit.Test;

public class MinigameOverlayTest
{
	private static Widget widget(String text, boolean hidden, Widget... children)
	{
		return (Widget) Proxy.newProxyInstance(Widget.class.getClassLoader(), new Class<?>[]{Widget.class},
			(proxy, method, args) ->
			{
				switch (method.getName())
				{
					case "getText": return text;
					case "isHidden": return hidden;
					case "getChildren": return children;
					case "equals": return proxy == args[0];
					default: return null;
				}
			});
	}

	@Test
	public void theEntryIsFoundByTheNameWrittenOnIt()
	{
		// One text for the name and the line under it, as the menu has it.
		final Widget name = widget("<col=ff981f>Soul Wars</col><br><col=9f9f9f>Isle of Souls</col>", false);
		final Widget entry = widget("", false, widget("", false), name);
		assertEquals(name, MinigameOverlay.find(entry, MinigameOverlay.plain("Soul Wars"), 0));
		assertNull(MinigameOverlay.find(entry, MinigameOverlay.plain("Castle Wars"), 0));
	}

	@Test
	public void aNameInTheLineBelowIsNotTheEntry()
	{
		final Widget entry = widget("Barrows<br>Requires Shades of Mort'ton", false);
		assertNull(MinigameOverlay.find(entry, MinigameOverlay.plain("Shades of Mort'ton"), 0));
	}

	@Test
	public void nothingHiddenIsFound()
	{
		assertNull(MinigameOverlay.find(widget("Soul Wars", true), MinigameOverlay.plain("Soul Wars"), 0));
	}

	@Test
	public void spellingsOfOneNameAgree()
	{
		assertEquals(MinigameOverlay.plain("Giants' Foundry"), MinigameOverlay.plain("Giants<br>Foundry"));
		assertEquals(MinigameOverlay.plain("TzHaar Fight Pit"), MinigameOverlay.plain("Tzhaar Fight Pits"));
		assertFalse(MinigameOverlay.plain("Clan Wars").equals(MinigameOverlay.plain("Castle Wars")));
	}

	@Test
	public void anEntryScrolledAwayIsNotRinged()
	{
		final Rectangle window = new Rectangle(0, 0, 400, 300);
		assertTrue(MinigameOverlay.inSight(new Rectangle(10, 100, 180, 40), window));
		assertTrue(MinigameOverlay.inSight(new Rectangle(10, 275, 180, 40), window));
		assertFalse(MinigameOverlay.inSight(new Rectangle(10, 290, 180, 40), window));
		assertFalse(MinigameOverlay.inSight(new Rectangle(10, 500, 180, 40), window));
	}

	@Test
	public void theRingGoesOnceTheTeleportHasLanded()
	{
		final com.b0atyguide.data.Step step = new com.google.gson.Gson().fromJson(
			"{\"minigame\":\"Soul Wars\",\"journey\":{\"kind\":\"object\",\"text\":\"Cast it\",\"whenIn\":["
				+ "{\"kind\":\"object\",\"text\":\"Portal\",\"when\":{\"zone\":[[10,10,0,20,20,0]]}}]}}",
			com.b0atyguide.data.Step.class);
		assertFalse(MinigameOverlay.landed(step, step.getJourney()));
		assertTrue(MinigameOverlay.landed(step, step.getJourney().getWhenIn().get(0)));
		assertFalse("nothing known yet", MinigameOverlay.landed(step, null));
	}
}
