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

import com.b0atyguide.data.ItemRef;
import com.b0atyguide.data.QuestHelperSteps;
import com.b0atyguide.data.Step;
import com.b0atyguide.path.RealPoint;
import com.b0atyguide.data.Target;
import com.b0atyguide.progress.HeldItems;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.Tile;
import net.runelite.api.TileItem;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.ItemDespawned;
import net.runelite.api.events.ItemSpawned;

/**
 * Tiles holding an item the current step tells you to pick up.
 *
 * <p>Looks over the loaded scene when a matching item spawns or despawns and
 * once a game tick. Never per frame: that would walk 104x104 tiles sixty times a
 * second for something that changes rarely.
 *
 * <p>Matching is by id, never by name: the step's items come from the pipeline
 * already resolved, so "take the tinderbox" knows which tinderbox. A step whose
 * items did not resolve highlights nothing rather than guessing.
 */
@Singleton
public class GroundItemTracker
{
	/** One tile holding something wanted, and what on it is wanted. */
	public static final class Pile
	{
		private final Tile tile;
		private final Map<Integer, Integer> items = new LinkedHashMap<>();
		private final List<TileItem> stacks = new ArrayList<>();

		private Pile(Tile tile)
		{
			this.tile = tile;
		}

		public Tile getTile()
		{
			return tile;
		}

		/** Item id to how many lie there, only the wanted ones. */
		public Map<Integer, Integer> getItems()
		{
			return Collections.unmodifiableMap(items);
		}

		/** The same items as the things lying there, for outlining each one. */
		public List<TileItem> getStacks()
		{
			return Collections.unmodifiableList(stacks);
		}
	}

	/** Every loaded tile currently holding something wanted. */
	private List<Pile> piles = Collections.emptyList();

	private final Client client;

	/** Ids the current step asks for; empty when it asks for nothing. */
	private Set<Integer> wanted = new HashSet<>();

	/** The same without what is wanted alongside. */
	private Set<Integer> stepWanted = new HashSet<>();

	/** What the quest wants off the floor, however many are already carried. */
	private Set<Integer> questWanted = new HashSet<>();

	/** What errands beside the quest still want, whatever the step itself has enough of. */
	private Set<Integer> alongside = Collections.emptySet();

	/** The step being gathered for, or null. */
	private Step gathering;

	/** What is carried, so an item already in hand stops being pointed at. */
	private Map<Integer, Integer> held = Collections.emptyMap();

	@Inject
	GroundItemTracker(Client client)
	{
		this.client = client;
	}

	/**
	 * Point the tracker at a step.
	 *
	 * <p>Only steps the build marked as acquiring something: "Kill a Chicken.
	 * Take Everything" wants its drops highlighted, while a step that merely
	 * mentions an item does not.
	 */
	public void setStep(Step step)
	{
		setStep(step, null);
	}

	/**
	 * The step, and what Quest Helper is asking for right now.
	 *
	 * <p>Its items belong here as much as the guide's own: "Pick up the Child's
	 * blanket in the room to the south" is a Quest Helper step whose whole
	 * subject is an item on the floor, and reading only the guide's list left
	 * the blanket unmarked in a room the player was standing in.
	 */
	public void setStep(Step step, QuestHelperSteps.Instruction instruction)
	{
		final Set<Integer> ids = new HashSet<>();
		questWanted = new HashSet<>();
		if (instruction != null)
		{
			for (QuestHelperSteps.Need need : instruction.getItems())
			{
				questWanted.addAll(need.getIds());
			}
		}
		// "Collect 11 logs & make planks", told part by part: only the part that collects wants them.
		final boolean byPart = step != null && step.getJourney() != null
			&& step.getJourney().getWhenIn().stream().anyMatch(part -> !part.getItems().isEmpty());
		if (step != null && !byPart)
		{
			// A step told to acquire things wants its whole list watched --
			// "Kill a Chicken. Take Everything" covers the bones and feather.
			if (step.isCollects() || (step.isAcquires() && !step.isWithdraw()))
			{
				for (ItemRef item : step.getItems())
				{
					ids.addAll(item.getIds());
				}
			}

			// The build knows where these lie, so they are what the step wants
			// even when its wording is not a plain "collect": "Light both logs
			// in the house".
			for (Step.Spawn spawn : step.getSpawns())
			{
				ids.addAll(spawn.getIds());
			}

			// And a step whose target is itself an item: "Loot the lit candle",
			// "Collect Cheese". Those name one thing rather than a list, and
			// without this they highlighted nothing at all -- the renderer only
			// ever outlined NPCs and scenery.
			final Target target = step.getTarget();
			if (target != null && Target.KIND_ITEM.equals(target.getKind()))
			{
				ids.addAll(target.getIds());
			}
		}
		if (step != null)
		{
			for (ItemRef item : step.getPickUps()) { ids.addAll(item.getIds()); }
		}
		ids.addAll(questWanted);
		stepWanted = ids;
		wanted = new HashSet<>(ids);
		wanted.addAll(alongside);
		gathering = step;
		rescan();
	}

	/** Items for an errand to do while the quest runs, until it is done. */
	public void setAlongside(Set<Integer> ids)
	{
		if (alongside.equals(ids)) { return; }
		alongside = new HashSet<>(ids);
		wanted = new HashSet<>(stepWanted);
		wanted.addAll(alongside);
		rescan();
	}

	/**
	 * Look again, once a game tick.
	 *
	 * <p>The spawn events alone left the picture only as good as the last one
	 * heard. Looking is cheap, and it also lets go of an item the moment enough
	 * of it is in the inventory: with the bones picked up, only the meat is
	 * still marked.
	 */
	public void onTick(Map<Integer, Integer> carried)
	{
		held = carried == null ? Collections.emptyMap() : carried;
		if (!wanted.isEmpty() || !piles.isEmpty())
		{
			rescan();
		}
	}

	/** Whether this item still has to be picked up. */
	private boolean stillWanted(int id)
	{
		if (!wanted.contains(id))
		{
			return false;
		}
		if (gathering == null || questWanted.contains(id) || alongside.contains(id))
		{
			return true;
		}
		for (ItemRef item : gathering.getWears())
		{
			// "Take the gloves & wield": one pair in the bag is enough.
			if (item.getIds().contains(id) && HeldItems.heldCount(item, held) > 0)
			{
				return false;
			}
		}
		if (!gathering.isAcquires())
		{
			return true;
		}
		boolean listed = false;
		for (ItemRef item : gathering.getItems())
		{
			if (item.getIds().contains(id))
			{
				listed = true;
				if (HeldItems.heldCount(item, held) < item.getCount())
				{
					return true;
				}
			}
		}
		return !listed;
	}

	/** Another player's drop cannot be taken on an ironman account. */
	private boolean markable(TileItem item)
	{
		return item != null && item.getOwnership() != TileItem.OWNERSHIP_OTHER && stillWanted(item.getId());
	}

	/**
	 * Whether any of these items is on the floor, inside the box if given.
	 *
	 * <p>For a quest's branch conditions, which ask it to notice that something
	 * has been dropped or has not been picked up yet. Its own scan rather than
	 * the tracked set: the tracked set is what the current step wants, and a
	 * condition asks about something else entirely.
	 */
	public boolean anyOf(java.util.List<Integer> ids, java.util.List<java.util.List<Integer>> zone)
	{
		return ids != null && !ids.isEmpty() && conditionIndex().anyOf(ids, zone);
	}

	/** One lazy index per instruction evaluation, including the requested zone. */
	SceneObjects.PresenceIndex conditionIndex()
	{
		final SceneObjects.PresenceIndex index = new SceneObjects.PresenceIndex();
		if (client.getTopLevelWorldView() == null || client.getTopLevelWorldView().getScene() == null) { return index; }
		final Tile[][][] scene = client.getTopLevelWorldView().getScene().getTiles();
		final int plane = client.getTopLevelWorldView().getPlane();
		if (scene == null || plane < 0 || plane >= scene.length || scene[plane] == null) { return index; }
		for (Tile[] column : scene[plane])
		{
			if (column == null) { continue; }
			for (Tile tile : column)
			{
				if (tile == null || tile.getGroundItems() == null) { continue; }
				final WorldPoint at = RealPoint.of(client, tile.getWorldLocation());
				for (TileItem item : tile.getGroundItems())
				{
					if (item != null) { index.add(item.getId(), at); }
				}
			}
		}
		return index;
	}

	/** What is worth drawing right now. */
	public List<Pile> getPiles()
	{
		return piles;
	}

	public void onItemSpawned(ItemSpawned event)
	{
		if (event.getItem() != null && wanted.contains(event.getItem().getId()))
		{
			rescan();
		}
	}

	public void onItemDespawned(ItemDespawned event)
	{
		// The event can arrive before the client takes the item off the tile,
		// so drop it here instead of finding it there again. The next tick looks
		// afresh either way.
		final TileItem item = event.getItem();
		if (item == null || !wanted.contains(item.getId()))
		{
			return;
		}
		rescan(item);
	}

	/** Called when the scene is rebuilt, so every cached tile is stale. */
	public void onSceneChanged()
	{
		rescan();
	}

	public void clear()
	{
		wanted = new HashSet<>();
		stepWanted = new HashSet<>();
		alongside = Collections.emptySet();
		questWanted = new HashSet<>();
		gathering = null;
		held = Collections.emptyMap();
		piles = Collections.emptyList();
	}

	private void rescan()
	{
		rescan(null);
	}

	/**
	 * Walk the loaded scene for wanted items.
	 *
	 * <p>Needs the client thread. Most tiles hold nothing at all, so this is a
	 * null check for each of them.
	 */
	private void rescan(TileItem gone)
	{
		piles = Collections.emptyList();
		if (wanted.isEmpty() || client.getTopLevelWorldView() == null
			|| client.getTopLevelWorldView().getScene() == null)
		{
			return;
		}

		final Tile[][][] scene = client.getTopLevelWorldView().getScene().getTiles();
		final int plane = client.getTopLevelWorldView().getPlane();
		if (scene == null || plane < 0 || plane >= scene.length || scene[plane] == null)
		{
			return;
		}

		final List<Pile> found = new ArrayList<>();
		for (Tile[] column : scene[plane])
		{
			if (column == null)
			{
				continue;
			}
			for (Tile tile : column)
			{
				final List<TileItem> items = tile == null ? null : tile.getGroundItems();
				if (items == null)
				{
					continue;
				}
				Pile pile = null;
				for (TileItem item : items)
				{
					if (item == gone || !markable(item))
					{
						continue;
					}
					if (pile == null)
					{
						pile = new Pile(tile);
						found.add(pile);
					}
					pile.stacks.add(item);
					pile.items.merge(item.getId(), Math.max(1, item.getQuantity()), Integer::sum);
				}
			}
		}
		piles = Collections.unmodifiableList(found);
	}
}
