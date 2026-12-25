package com.b0atyguide.overlay;

import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Map;
import org.junit.Test;

/** The items of a step, found in the guide's own words for them. */
public class NamesInTextTest
{
	private static String found(String text, String name, String... others)
	{
		final String[] all = Arrays.copyOf(others, others.length + 1);
		all[others.length] = name;
		final Map<String, int[]> at = NamesInText.find(text, Arrays.asList(all));
		return at.containsKey(name) ? text.substring(at.get(name)[0], at.get(name)[1]) : null;
	}

	@Test
	public void findsThemAsTheGuideWritesThem()
	{
		assertEquals("Bronze Axe", found("Withdraw: Knife, Bronze Axe, Tinderbox", "Bronze axe"));
		assertEquals("Ropes", found("Withdraw: Coins, 2x Ropes, Vial", "Rope"));
		assertEquals("Air Staff", found("Withdraw: Coins, Air Staff, Water Runes", "Staff of air"));
		assertEquals("Marks of Grace", found("Withdraw: Coins, 60 Marks of Grace", "Mark of grace"));
	}

	@Test
	public void doesNotTakePartOfSomethingElse()
	{
		assertNull(found("Withdraw: Potion, Teapot", "Pot"));
		assertNull(found("Withdraw: Bucket of water", "Bucket", "Bucket of water"));
		assertEquals("Bucket", found("Withdraw: Bucket of water, Bucket", "Bucket", "Bucket of water"));
		// Two items next to each other are not one.
		assertNull(found("Withdraw: Fire Staff, Air Runes", "Staff of air"));
	}
}
