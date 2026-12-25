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
package com.b0atyguide.overlay;

import com.b0atyguide.data.Approach;
import com.b0atyguide.data.Destination;
import com.b0atyguide.data.Step;
import com.b0atyguide.data.Target;
import com.b0atyguide.path.RealPoint;
import com.b0atyguide.path.WaysOut;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.ObjectComposition;
import net.runelite.api.TileObject;
import net.runelite.api.coords.WorldPoint;

/**
 * The way up or down, when the step's target is on another floor.
 *
 * <p>"Go upstairs and talk to Duke Horacio" resolves to Duke Horacio at plane
 * 1. Stood on plane 0 the player cannot walk there, cannot see him, and the
 * arrow points at a spot on the ground floor where nothing is. What they
 * actually need is the staircase.
 *
 * <p>Two sources, in order:
 *
 * <ol>
 *   <li>The step's own {@code approach}, worked out at build time from the
 *       Quest Helper for the quest the step names. That is the staircase the
 *       quest actually uses. Only trusted when the object is really in the
 *       scene, matched by id -- the build cannot know what the player can see.
 *   <li>Failing that, the nearest object the game says can be climbed, found
 *       through {@link ObjectComposition#getActions()} rather than a list of
 *       names. Asking the game is authoritative; a name list silently misses
 *       whatever it forgot.
 * </ol>
 *
 * <p>The fallback picks the nearest, which is right in open country and wrong
 * in Lumbridge castle, where several staircases sit within a few tiles. That is
 * exactly why the curated source is tried first -- and why either way it is
 * drawn as a "way up" hint rather than as the step's target.
 */
@Singleton
public class ApproachTracker
{
	private static final String CLIMB_UP = "up";
	private static final String CLIMB_DOWN = "down";

	/**
	 * Only consider stairs this close. Beyond it the nearest climbable object
	 * is more likely to belong to a different building than to the route.
	 */
	private static final int MAX_TILES = 25;

	/** A tile further from what is above counts for this many further from the player. */
	private static final int GOAL_COUNTS = 3;

	/**
	 * How near a target has to be for its floor to be the thing in the way.
	 *
	 * <p>Wider than the loaded scene on purpose: a target at the edge of it is
	 * still somewhere the player can see, and its stairs are still the answer.
	 */
	private static final int SAME_PLACE = 128;

	/**
	 * How near the ground above a dungeon has to be before the closest ladder
	 * is a fair guess at the way in.
	 *
	 * <p>Much tighter than {@link #SAME_PLACE}. A cave often stretches a long
	 * way from its entrance, so guessing from further off picks a ladder that
	 * belongs to a different cellar. A recorded entrance needs no guess and
	 * keeps the wider reach.
	 */
	private static final int CELLAR_REACH = 32;

	/**
	 * How far from the recorded coordinate a climbable object may sit and still
	 * be the one meant. Small: this is correcting for an id that names a
	 * sibling variant, not searching for a different staircase.
	 */
	private static final int KNOWN_POINT_SLACK = 3;

	@Inject
	private Client client;

	@Inject
	private SceneTracker tracker;

	private TileObject approach;

	/** What to click to get outside, in the menu's words, or null when not leaving. */
	private String leavingBy;
	private WaysOut.Way leavingWay;
	private WorldPoint leavingFrom;
	private WorldPoint climbingTo;
	private WorldPoint climbingFrom;

	/** What the held approach was found for; null means it is not valid. */
	private String lastStepId;
	private WorldPoint lastScanFrom;
	private Object lastInstruction;

	/**
	 * Where the map keeps its basements, dungeons and caves.
	 *
	 * <p>Everything walkable on the surface is south of this.
	 */
	private static final int UNDERGROUND_Y = 6400;

	/** The stairs or ladder to take, or null when the target is reachable. */
	public TileObject getApproach()
	{
		return approach;
	}

	/** "Climb-up Ladder" while the player has to get out first, or null. */
	public String getLeavingBy()
	{
		return leavingBy;
	}

	/** The route knows the real way, so the nearest stairs are not it. */
	public void dropGuess()
	{
		approach = null;
		leavingBy = null;
	}

	/**
	 * Point at the way out of a basement, a dungeon or an upper floor.
	 *
	 * <p>Asked for by the route, once it knows the step is somewhere else.
	 *
	 * @param way the one to take, or null to settle for the nearest climb
	 * @return the thing to click, or null while it is not in the scene
	 */
	public TileObject leaveBy(WaysOut.Way way, WorldPoint here)
	{
		if (here.equals(leavingFrom) && way == leavingWay)
		{
			return approach;
		}
		leavingFrom = here;
		leavingWay = way;
		leavingBy = null;
		approach = null;
		if (way != null)
		{
			leavingBy = way.getAction();
			approach = at(way);
		}
		else if (here.getPlane() > 0 || here.getY() >= UNDERGROUND_Y)
		{
			final boolean below = WaysOut.underground(here);
			final TileObject climb = nearestClimbable(here, null, below ? CLIMB_UP : CLIMB_DOWN);
			if (climb != null && !WaysOut.leadsToWilderness(
				RealPoint.of(client, climb.getWorldLocation())))
			{
				final ObjectComposition composition = SceneObjects.definitionOf(client, climb);
				leavingBy = (below ? "Climb-up " : "Climb-down ")
					+ (composition == null ? "" : composition.getName());
				approach = climb;
			}
		}
		return approach;
	}

	/**
	 * The stairs up to the one place of several that the route settled on, such as the bank at the top of Lumbridge
	 * Castle for "bank anywhere". Which one that is, is not known here: most of them are on the ground.
	 *
	 * @return the thing to climb, or null while it is not in the scene or none is needed
	 */
	public TileObject climbTo(WorldPoint goal, WorldPoint here)
	{
		if (goal.getPlane() <= here.getPlane() || goal.getY() >= UNDERGROUND_Y || here.getY() >= UNDERGROUND_Y
			|| goal.distanceTo2D(here) > SAME_PLACE)
		{
			return null;
		}
		if (!goal.equals(climbingTo) || !here.equals(climbingFrom))
		{
			climbingTo = goal;
			climbingFrom = here;
			approach = nearestClimbable(here, Arrays.asList(goal.getX(), goal.getY(), goal.getPlane()), CLIMB_UP);
		}
		return approach;
	}

	private TileObject at(WaysOut.Way way)
	{
		final Nearest exact = new Nearest();
		final Nearest other = new Nearest();
		SceneObjects.forEach(client, object ->
		{
			final int distance = knownPointDistance(way.getFrom(),
				RealPoint.of(client, object.getWorldLocation()));
			if (distance == Integer.MAX_VALUE)
			{
				return;
			}
			if (object.getId() == way.getId())
			{
				exact.offer(object, distance);
			}
			else if (climbs(object, way.getAction().contains("down") ? CLIMB_DOWN : CLIMB_UP))
			{
				other.offer(object, distance);
			}
		});
		return exact.object != null ? exact.object : other.object;
	}

	public void clear()
	{
		onSceneChanged();
	}

	/**
	 * Call from a game tick.
	 *
	 * <p>Like the bank scan, this walks the whole scene, so it is limited to
	 * the moments its answer can change: a different step, or the player having
	 * moved. Stairs do not wander.
	 */
	public void update()
	{
		final Step step = tracker.getStep();
		final String stepId = step == null ? null : step.getId();
		final WorldPoint at = RealPoint.of(client, client.getLocalPlayer());
		if (Objects.equals(stepId, lastStepId)
			&& tracker.getNavigationInstruction() == lastInstruction
			&& Objects.equals(at, lastScanFrom))
		{
			return;
		}
		lastStepId = stepId;
		lastScanFrom = at;
		lastInstruction = tracker.getNavigationInstruction();

		rescan();
	}

	/** The scene is rebuilt on a loading screen, so anything held is stale. */
	public void onSceneChanged()
	{
		approach = null;
		stopLeaving();
		lastStepId = null;
		lastScanFrom = null;
		lastInstruction = null;
	}

	/**
	 * One object appeared or went away somewhere in the loaded scene.
	 *
	 * <p>Only a way up or down -- or the exact object a step's approach names --
	 * can change the answer. Anything else used to send the next tick through
	 * every object in the scene twice over, looking for stairs that were never
	 * going to be there.
	 */
	public void onSceneObjectChanged(TileObject object)
	{
		if (object == null)
		{
			return;
		}
		final Step step = tracker.getStep();
		final Approach known = step == null ? null : step.getApproach();
		if ((known != null && known.getIds().contains(object.getId()))
			|| climbs(object, "up") || climbs(object, "down"))
		{
			onSceneChanged();
		}
	}

	private void stopLeaving()
	{
		leavingBy = null;
		leavingWay = null;
		leavingFrom = null;
		climbingTo = null;
		climbingFrom = null;
	}

	private void rescan()
	{
		approach = null;
		stopLeaving();
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}

		final Step step = tracker.getStep();
		final Target target = step == null ? null : step.getTarget();
		if (step == null || target != null && target.isScattered() || tracker.getNavigationInstruction() != null
			|| tracker.getActiveTravel() != null)
		{
			return;
		}

		// Already found in the scene means it is on this floor and reachable.
		if (!tracker.getNpcs().isEmpty() || !tracker.getObjects().isEmpty())
		{
			return;
		}

		final WorldPoint here = RealPoint.of(client, client.getLocalPlayer());
		if (here == null)
		{
			return;
		}

		final List<List<Integer>> places = step.getPlaces();
		final List<Integer> first = nearest(places, here);
		if (first == null || levelOf(first) == levelOf(here))
		{
			return;
		}

		// And only when the level is what is actually stopping the player. A
		// staircase is the answer to "the thing is above me", not to "the thing
		// is six hundred tiles west and happens to be upstairs" -- and asked
		// the second way this pointed at whatever ladder was nearest, so a step
		// reading "Head to the Grand Tree" sent players to a staircase in
		// Edgeville. Walking there comes first; the stairs are a problem for
		// when they arrive.
		if (!withinReach(places, here, step.getApproach() != null))
		{
			return;
		}

		final String wanted = levelOf(first) > levelOf(here) ? CLIMB_UP : CLIMB_DOWN;

		// The quest's own answer, when there is one.
		final Approach known = step.getApproach();
		if (known != null)
		{
			approach = fromKnown(known, wanted, here, first);
			if (approach != null)
			{
				if (wanted.equals(CLIMB_DOWN) && climbs(approach, wanted))
				{
					leavingBy = "Climb-down " + SceneObjects.definitionOf(client, approach).getName();
				}
				return;
			}
			// A known staircase outside the scene is not permission to use a
			// different building's ladder. Walk towards the target until it loads.
			// On a floor in between it says nothing, and the next one is looked for.
			if (known.getPoint().size() < 3 || levelOf(known.getPoint()) == levelOf(here))
			{
				return;
			}
		}

		// Leaving the building or the cave altogether: the route knows which
		// ladders lead outside, and which are nearest on foot.
		if (WaysOut.leaving(here, new WorldPoint(first.get(0), first.get(1), first.get(2))))
		{
			return;
		}

		// A step that names somewhere to walk on this level is answered by
		// walking there. "Head to the Grand Tree" points at a spot on the
		// tree's first floor and at its base on the ground; guessing at a
		// staircase sent players round the tree's several staircases instead of
		// to the gate. Forty-six of the 191 steps on another level say this.
		if (walkableGround(step))
		{
			return;
		}

		approach = nearestClimbable(here, first, wanted);
	}

	/**
	 * Whether the step names somewhere on the ground to head for.
	 *
	 * <p>Then that is the instruction, and the stairs are for after. The guess
	 * below is only worth making when there is nothing better, and in a building
	 * with several staircases it is wrong as often as not.
	 */
	private static boolean walkableGround(Step step)
	{
		final Destination place = step.getDestination();
		if (place == null)
		{
			return false;
		}
		for (List<Integer> raw : place.getPoints())
		{
			if (raw != null && raw.size() >= 3
				&& raw.get(2) == 0 && raw.get(1) < UNDERGROUND_Y)
			{
				return true;
			}
		}
		return false;
	}

	/**
	 * Whether the target is close enough that its floor is the obstacle.
	 *
	 * <p>Measured flat, ignoring the level, because that is the question: is
	 * this thing in the building the player is standing in, or is it a journey
	 * away. A little wider than the loaded scene, so a target at the far edge of
	 * it still counts.
	 *
	 * <p>Underground is a band of the map {@link #UNDERGROUND_Y} tiles north of
	 * the ground above it, so both sides are folded onto the surface first.
	 * Without that every basement measured as six thousand tiles away and its
	 * ladder was never pointed out.
	 *
	 * @param known whether the step records the way in, rather than leaving the
	 *     nearest ladder to be guessed
	 */
	public static boolean withinReach(List<List<Integer>> places, WorldPoint here, boolean known)
	{
		for (List<Integer> raw : places)
		{
			if (raw != null && raw.size() >= 3)
			{
				final int away = Math.abs(raw.get(0) - here.getX())
					+ Math.abs(onSurface(raw.get(1)) - onSurface(here.getY()));
				final boolean crosses =
					(raw.get(1) >= UNDERGROUND_Y) != (here.getY() >= UNDERGROUND_Y);
				if (away <= (crosses && !known ? CELLAR_REACH : SAME_PLACE))
				{
					return true;
				}
			}
		}
		return false;
	}

	/** The surface coordinate directly above an underground one. */
	private static int onSurface(int y)
	{
		return y >= UNDERGROUND_Y ? y - UNDERGROUND_Y : y;
	}

	/**
	 * How far up or down a point is, counting the underground as below ground.
	 *
	 * <p>Comparing planes alone is not enough. A basement or dungeon is not a
	 * different plane in this game: it is the same plane in a band of the map
	 * far to the north, so Sedridor's basement reads as plane 0 exactly like
	 * the tower above it. Comparing planes therefore decided the player was
	 * already there and pointed at nothing, on every basement, dungeon and cave
	 * in the guide.
	 *
	 * <p>The band starts well above anywhere on the surface -- the furthest
	 * north surface ground sits under 4000 -- so the test cannot mistake a real
	 * place for a cellar.
	 */
	private static int levelOf(WorldPoint point)
	{
		return point.getY() >= UNDERGROUND_Y ? -1 : point.getPlane();
	}

	private static int levelOf(List<Integer> raw)
	{
		return raw.get(1) >= UNDERGROUND_Y ? -1 : raw.get(2);
	}

	/** The closest of these on the map, one on this level before one above or below it. */
	static List<Integer> nearest(List<List<Integer>> places, WorldPoint here)
	{
		List<Integer> best = null;
		int closest = Integer.MAX_VALUE;
		for (List<Integer> raw : places)
		{
			if (raw == null || raw.size() < 3) { continue; }
			final int away = flat(raw, here) * 2 + (levelOf(raw) == levelOf(here) ? 0 : 1);
			if (away < closest)
			{
				closest = away;
				best = raw;
			}
		}
		return best;
	}

	private static int flat(List<Integer> raw, WorldPoint from)
	{
		return Math.max(Math.abs(raw.get(0) - from.getX()), Math.abs(onSurface(raw.get(1)) - onSurface(from.getY())));
	}

	/**
	 * Resolve the quest's recorded way up against what is actually loaded.
	 *
	 * <p>Tried in order, because the two halves of the record are not equally
	 * reliable. The id can be a sibling of the variant the scene holds -- a
	 * staircase has ten near-identical constants and Quest Helper names
	 * whichever one its quest met -- while the coordinate is where the thing
	 * stands and does not drift. So an exact id wins, and failing that anything
	 * climbable at that spot is taken.
	 *
	 * <p>Nothing here requires the object to look like stairs. Quest Helper
	 * sometimes points at a crate or a hole, because that is genuinely how the
	 * game models a way through; second-guessing it would break those.
	 */
	private TileObject fromKnown(Approach known, String direction, WorldPoint here, List<Integer> goal)
	{
		final List<Integer> point = known.getPoint();
		final WorldPoint at = point.size() < 3
			? null
			: new WorldPoint(point.get(0), point.get(1), floorOf(point, here, goal));

		final Nearest exact = new Nearest();
		final Nearest atThatSpot = new Nearest();
		SceneObjects.forEach(client, object ->
		{
			final int distance = knownPointDistance(at, RealPoint.of(client, object.getWorldLocation()));
			if (distance == Integer.MAX_VALUE)
			{
				return;
			}
			if (known.getIds().contains(object.getId()))
			{
				exact.offer(object, distance);
			}
			if (climbs(object, direction))
			{
				atThatSpot.offer(object, distance);
			}
		});
		return exact.object != null ? exact.object : atThatSpot.object;
	}

	/**
	 * Which floor to look for the recorded stairs on.
	 *
	 * <p>"Go up 2x Stairs" is one staircase over three floors, recorded where it
	 * starts. On the floors between there and the goal it is the same tile.
	 */
	static int floorOf(List<Integer> stairs, WorldPoint here, List<Integer> goal)
	{
		final int start = stairs.get(2);
		final boolean surface = stairs.get(1) < UNDERGROUND_Y && goal.get(1) < UNDERGROUND_Y
			&& here.getY() < UNDERGROUND_Y;
		return surface && here.getPlane() >= Math.min(start, goal.get(2))
			&& here.getPlane() <= Math.max(start, goal.get(2)) ? here.getPlane() : start;
	}

	/** IDs such as LADDER repeat throughout the world; the recorded place must match too. */
	public static int knownPointDistance(WorldPoint expected, WorldPoint candidate)
	{
		if (expected == null || candidate == null)
		{
			return Integer.MAX_VALUE;
		}
		final int distance = candidate.distanceTo(expected);
		return distance <= KNOWN_POINT_SLACK ? distance : Integer.MAX_VALUE;
	}

	/** The closest object offered so far. Mutable so a lambda can fill it in. */
	private static final class Nearest
	{
		private TileObject object;
		private int distance = Integer.MAX_VALUE;

		void offer(TileObject candidate, int candidateDistance)
		{
			if (candidateDistance < distance)
			{
				distance = candidateDistance;
				object = candidate;
			}
		}
	}

	/**
	 * @param direction "up" or "down"; matched inside the action text, which is
	 *     "Climb-up", "Climb up", "Walk-up" and several other spellings
	 */
	/**
	 * The way that is least out of the way: near the player and near what is
	 * above. Nearest to the player alone, coming to the Varrock sword shop from
	 * the north, was the ladder of the house next door.
	 *
	 * <p>Beside the goal is as good as beside the player. Looking around the
	 * player alone marked nothing for Sanfew until his shop was 25 tiles away.
	 *
	 * @param goal what is above or below, or null when only getting out matters
	 */
	private TileObject nearestClimbable(WorldPoint from, List<Integer> goal, String direction)
	{
		final Nearest best = new Nearest();
		SceneObjects.forEach(client, object ->
			best.offer(object, distanceIfClimbable(object, from, goal, direction)));
		return best.object;
	}

	private int distanceIfClimbable(TileObject object, WorldPoint from, List<Integer> goal, String direction)
	{
		if (object == null)
		{
			return Integer.MAX_VALUE;
		}
		final int distance = object.getWorldLocation().distanceTo(from);
		final int off = goal == null ? 0 : flat(goal, RealPoint.of(client, object.getWorldLocation()));
		if (distance == Integer.MAX_VALUE || distance > MAX_TILES && (goal == null || off > MAX_TILES))
		{
			return Integer.MAX_VALUE;
		}
		return climbs(object, direction) ? distance + GOAL_COUNTS * off : Integer.MAX_VALUE;
	}

	/** Whether the game offers a climb in this direction on this object. */
	private boolean climbs(TileObject object, String direction)
	{
		// getObjectDefinition must run on the client thread, which every caller
		// of this method already does.
		final ObjectComposition composition = SceneObjects.definitionOf(client, object);
		if (composition == null)
		{
			return false;
		}
		final String[] actions = composition.getActions();
		return SceneObjects.hasAction(actions, "climb", direction)
			|| SceneObjects.hasAction(actions, "walk", direction);
	}
}
