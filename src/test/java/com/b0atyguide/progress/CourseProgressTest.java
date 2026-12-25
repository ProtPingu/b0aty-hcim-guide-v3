package com.b0atyguide.progress;

import static org.junit.Assert.*;
import com.b0atyguide.data.Guide;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import net.runelite.api.coords.WorldPoint;
import org.junit.Before;
import org.junit.Test;

/** The shipped courses, walked the way a player goes round them. */
public class CourseProgressTest
{
	private final CourseProgress progress = new CourseProgress();
	private Guide guide;

	@Before
	public void load() throws Exception
	{
		try (Reader reader = new InputStreamReader(
			Guide.class.getResourceAsStream("/com/b0atyguide/guide.json"), StandardCharsets.UTF_8))
		{
			guide = new Gson().fromJson(reader, Guide.class);
		}
	}

	private Step step(String id)
	{
		return guide.getSections().stream().flatMap(section -> section.getSteps().stream())
			.filter(step -> id.equals(step.getId())).findFirst().get();
	}

	private List<Integer> at(String id, int x, int y, int plane)
	{
		return progress.next(guide, step(id), new WorldPoint(x, y, plane)).getIds();
	}

	@Test
	public void draynorLightsTheNextObstacle()
	{
		final String draynor = "0f6d8ccd8b";
		assertEquals("the wall, from the road", List.of(11404), at(draynor, 3110, 3270, 0));
		assertEquals(List.of(11405), at(draynor, 3102, 3279, 3));
		assertEquals(List.of(11406), at(draynor, 3090, 3276, 3));
		assertEquals("still crossing", List.of(11406), at(draynor, 3080, 3270, 3));
		assertEquals("fell off, so round again", List.of(11404), at(draynor, 3085, 3270, 0));
	}

	@Test
	public void aCourseWithoutAnOrderIsMarkedOnEveryFloor()
	{
		final String gnome = "f0e1191175";
		assertTrue(at(gnome, 2474, 3436, 0).contains(23145));
		assertTrue(progress.next(guide, step(gnome), new WorldPoint(2475, 3420, 2)).isSpread());
		assertEquals(Integer.valueOf(2),
			progress.next(guide, step(gnome), new WorldPoint(2475, 3420, 2)).getPoint().get(2));
	}

	@Test
	public void otherStepsAreLeftAlone()
	{
		assertNull(progress.next(guide, step("1d41a5add4"), new WorldPoint(3102, 3279, 3)));
		assertNull(progress.next(guide, null, null));
	}
}
