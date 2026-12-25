package com.b0atyguide.overlay;

import java.util.Collections;
import java.util.List;
import net.runelite.api.coords.WorldPoint;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

/** Scenery of the same name that is another one: the castle's trapdoor is not the H.A.M. hideout's. */
public class NamesakeTest
{
	private static final List<WorldPoint> HIDEOUT = Collections.singletonList(new WorldPoint(3166, 3252, 0));
	private static final WorldPoint CASTLE = new WorldPoint(3209, 3216, 0);

	@Test
	public void theCastlesTrapdoorIsNotTheHideouts()
	{
		assertFalse(SceneTracker.namedHere(HIDEOUT, false, CASTLE, 25));
		assertTrue(SceneTracker.namedHere(HIDEOUT, false, new WorldPoint(3168, 3250, 0), 25));
	}

	@Test
	public void withSeveralPlacesOrNoneAnyWillDo()
	{
		assertTrue(SceneTracker.namedHere(HIDEOUT, true, CASTLE, 25));
		assertTrue(SceneTracker.namedHere(Collections.emptyList(), false, CASTLE, 25));
	}
}
