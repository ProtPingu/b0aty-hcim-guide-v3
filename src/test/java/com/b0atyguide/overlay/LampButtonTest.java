package com.b0atyguide.overlay;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Proxy;
import java.util.HashSet;
import java.util.Set;
import net.runelite.api.Skill;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import org.junit.Test;

public class LampButtonTest
{
	private static Widget widget(int opacity, Widget... parts)
	{
		return (Widget) Proxy.newProxyInstance(Widget.class.getClassLoader(), new Class<?>[]{Widget.class}, (self, method, args) ->
			"getOpacity".equals(method.getName()) ? (Object) opacity : "getChildren".equals(method.getName()) ? parts : null);
	}

	@Test
	public void everySkillHasItsOwnButton() throws Exception
	{
		final Set<Integer> seen = new HashSet<>();
		for (Skill skill : Skill.values())
		{
			if ("OVERALL".equals(skill.name())) { continue; }
			assertEquals(InterfaceID.Xpreward.class.getField(skill.name()).getInt(null), InterfaceOverlay.lampButton(skill));
			assertTrue(seen.add(InterfaceOverlay.lampButton(skill)));
		}
	}

	@Test
	public void aFadedSkillIsNotMarked()
	{
		assertFalse(InterfaceOverlay.isFaded(widget(0, widget(0), widget(0))));
		assertTrue("too low a level", InterfaceOverlay.isFaded(widget(0, widget(0), widget(150))));
		assertFalse("not drawn yet", InterfaceOverlay.isFaded(widget(0, (Widget[]) null)));
	}
}
