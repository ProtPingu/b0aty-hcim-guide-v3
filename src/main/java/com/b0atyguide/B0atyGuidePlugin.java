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
package com.b0atyguide;

import net.runelite.client.plugins.PluginManager;
import com.b0atyguide.path.RouteWatch;
import com.b0atyguide.path.RouteColour;
import com.b0atyguide.path.QuickRoute;
import com.b0atyguide.path.ShortestPathBridge;
import com.b0atyguide.path.AutomaticShortestPath;

import net.runelite.client.events.PluginMessage;

import net.runelite.client.eventbus.EventBus;

import com.b0atyguide.bank.AmountBox;
import com.b0atyguide.bank.BankButtonOverlay;
import com.b0atyguide.bank.BankHelper;
import com.b0atyguide.bank.GuideBankTags;
import com.b0atyguide.bank.SetupReminder;
import com.b0atyguide.bank.ShiftAmount;
import com.b0atyguide.bank.ShopOverlay;
import com.b0atyguide.bank.WithdrawOverlay;
import com.b0atyguide.bank.WithdrawTracker;
import com.b0atyguide.data.Completion;
import com.b0atyguide.data.Guide;
import com.b0atyguide.data.GuideLoader;
import com.b0atyguide.data.ItemRef;
import com.b0atyguide.data.Section;
import com.b0atyguide.data.QuestHelperSteps;
import com.b0atyguide.progress.HeldItems;
import java.awt.Color;
import java.util.List;
import java.util.HashMap;
import java.util.HashSet;
import java.util.EnumMap;
import java.util.Map;
import net.runelite.api.coords.WorldPoint;
import com.b0atyguide.overlay.HouseRooms;
import com.b0atyguide.overlay.GroundItemTracker;
import net.runelite.api.events.ItemSpawned;
import net.runelite.api.events.ItemDespawned;
import net.runelite.api.Item;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.ItemComposition;
import net.runelite.api.ItemContainer;
import com.b0atyguide.progress.QuestObservations;
import net.runelite.client.util.Text;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarClientID;
import net.runelite.api.events.WidgetClosed;
import net.runelite.api.events.WidgetLoaded;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.ChatMessageType;
import com.b0atyguide.data.SetupPart;
import com.b0atyguide.data.Step;
import com.b0atyguide.data.Tag;
import com.b0atyguide.overlay.ApproachTracker;
import com.b0atyguide.overlay.BankTracker;
import com.b0atyguide.overlay.CurrentStepOverlay;
import com.b0atyguide.overlay.DialogueHighlighter;
import com.b0atyguide.overlay.HighlightOverlay;
import com.b0atyguide.overlay.InterfaceOverlay;
import com.b0atyguide.overlay.MinimapOverlay;
import com.b0atyguide.overlay.PathOverlay;
import com.b0atyguide.overlay.GuideIcon;
import com.b0atyguide.overlay.SceneTracker;
import com.b0atyguide.overlay.SearchedObjects;
import com.b0atyguide.overlay.FairyRingOverlay;
import com.b0atyguide.overlay.MinigameOverlay;
import com.b0atyguide.overlay.SpellOverlay;
import com.b0atyguide.overlay.WorldMapMarker;
import com.b0atyguide.path.PathTracker;
import com.b0atyguide.path.RealPoint;
import com.b0atyguide.plan.FindPlace;
import com.b0atyguide.plan.KeepOverlay;
import com.b0atyguide.plan.Lamps;
import com.b0atyguide.plan.Planner;
import com.b0atyguide.progress.AutoTick;
import com.b0atyguide.progress.BuyProgress;
import com.b0atyguide.progress.CourseProgress;
import com.b0atyguide.progress.DoneProgress;
import com.b0atyguide.quest.QuestGuide;
import com.b0atyguide.data.DoneWhen;
import com.b0atyguide.progress.InventoryActionProgress;
import com.b0atyguide.progress.ItemGoalProgress;
import com.b0atyguide.progress.Progress;
import com.b0atyguide.progress.SetupProgress;
import com.b0atyguide.progress.QuestProgress;
import com.b0atyguide.progress.QuestSideTasks;
import com.b0atyguide.progress.RewardWatch;
import com.b0atyguide.progress.Tips;
import com.b0atyguide.ui.GuidePanel;
import com.b0atyguide.ui.SectionImages;
import com.google.gson.Gson;
import com.google.inject.Provides;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Predicate;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.TileObject;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.GameState;
import net.runelite.api.Quest;
import net.runelite.api.QuestState;
import net.runelite.api.Skill;
import net.runelite.api.WorldView;
import net.runelite.api.events.DecorativeObjectDespawned;
import net.runelite.api.events.DecorativeObjectSpawned;
import net.runelite.api.events.GameObjectDespawned;
import net.runelite.api.events.GameObjectSpawned;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.ActorDeath;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.gameval.ObjectID;
import net.runelite.api.NPC;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.events.PostMenuSort;
import net.runelite.api.events.VarClientIntChanged;
import net.runelite.api.KeyCode;
import net.runelite.api.Menu;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.events.GroundObjectDespawned;
import net.runelite.api.events.GroundObjectSpawned;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.events.StatChanged;
import net.runelite.api.events.WallObjectDespawned;
import net.runelite.api.events.WallObjectSpawned;
import net.runelite.api.widgets.Widget;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.PluginChanged;
import net.runelite.client.events.ProfileChanged;
import javax.swing.SwingUtilities;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDependency;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.banktags.BankTagsPlugin;
import net.runelite.client.plugins.slayer.SlayerPlugin;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ImageUtil;

/**
 * Follows the B0aty HCIM Guide V3 in game.
 *
 * <p>The plugin is a <b>renderer over one data file</b>. Every step, item id,
 * coordinate and quest reference lives in {@code guide.json}, which is built
 * from the OSRS Wiki in a separate repository. Nothing here decides what the
 * guide says.
 *
 * <p>Two rules are worth knowing before changing this class, because both are
 * invisible in the API and each has broken the plugin once:
 *
 * <ul>
 *   <li>{@code Quest.getState} runs a client script, and the client refuses to
 *       run one from inside another. {@code VarbitChanged} is posted from
 *       inside script execution, so the quest pass is deferred to
 *       {@code GameTick}.
 *   <li>{@code Client.getItemContainer} requires the client thread, and
 *       {@code startUp()} runs on the event thread. Reads of it are deferred.
 * </ul>
 *
 * <p>The dependency is what makes Bank Tags and this plugin share one
 * {@code TagManager}. Without it each gets its own, so a tag registered here is
 * unknown to the bank and its view comes up empty. It works with Bank Tags off.
 */
@Slf4j
@PluginDependency(BankTagsPlugin.class)
@PluginDependency(SlayerPlugin.class)
@PluginDescriptor(
	name = "Pingu's B0aty HCIM Guide v3",
	description = "Follow the B0aty HCIM Guide V3 in game, synced from the OSRS Wiki. "
		+ "This version by Dev Pingu, original plugin by Previn",
	tags = {"ironman", "hcim", "guide", "quest", "skilling", "route", "b0aty", "checklist"}
)
public class B0atyGuidePlugin extends Plugin
{
	/** The same as in build.gradle: it is on every bug report. */
	static final String VERSION = "1.1";
	private static final String PROGRESS_KEY = "progress";
	private static final String BUYING_KEY = "bought";
	private static final String MANUAL_KEY = "manualProgress";
	private static final String HIGHLIGHT_MIGRATED_KEY = "highlightColorMigrated";
	/** What Quest Helper would have remembered for this account, as JSON. */
	private static final String QUEST_MEMORY_KEY = "questMemory";
	private static final String SETUP_KEY = "setupDone";

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private ConfigManager configManager;

	@Inject
	private B0atyGuideConfig config;

	@Inject
	private Gson gson;

	@Inject
	private QuestProgress questProgress;

	@Inject
	private SectionImages sectionImages;

	@Inject
	private SceneTracker sceneTracker;

	@Inject
	private SearchedObjects searchedObjects;

	@Inject
	private MinimapOverlay minimapOverlay;

	@Inject
	private PathOverlay pathOverlay;

	@Inject
	private SpellOverlay spellOverlay;

	@Inject
	private MinigameOverlay minigameOverlay;

	@Inject
	private FairyRingOverlay fairyRingOverlay;

	@Inject
	private QuickRoute quickRoute;

	@Inject
	private PathTracker pathTracker;

	@Inject
	private EventBus eventBus;

	@Inject
	private ApproachTracker approachTracker;

	@Inject
	private BankTracker bankTracker;

	@Inject
	private WorldMapMarker worldMapMarker;

	@Inject
	private DialogueHighlighter dialogueHighlighter;

	@Inject
	private GroundItemTracker groundItems;

	@Inject
	private ShopOverlay shopOverlay;

	@Inject
	private InterfaceOverlay interfaceOverlay;



	@Inject
	private SetupReminder setupReminder;

	@Inject
	private Planner planner;

	@Inject
	private Lamps lamps;

	@Inject
	private KeepOverlay keepOverlay;

	private volatile boolean placeAsked;
	/** What finding the place ticked, until it is taken back or another account logs in. */
	private Set<String> placeTicked = Collections.emptySet();
	private String paceShown = "";

	/** The Quest Helper instruction the trackers were last pointed at. */
	private QuestHelperSteps.Instruction lastInstruction;
	private Integer resolvedPanel;
	private final AutomaticShortestPath automaticRoutes = new AutomaticShortestPath();

	/**
	 * Where the player was standing as of the last tick.
	 *
	 * <p>Read rather than {@link Client#getLocalPlayer()} because the step can be
	 * re-chosen from the panel, which runs on Swing's thread, and asking the
	 * client for the local player there is an assertion failure -- the same rule
	 * that already applies to item containers. Written on the client thread and
	 * volatile so the panel's thread sees it; a tick stale, which is far less
	 * than the distance that decides any of the branches it feeds.
	 */
	private volatile WorldPoint playerAt;

	/**
	 * The step the guide is on.
	 *
	 * <p>Held here rather than read back from {@link SceneTracker}, which is
	 * where it used to come from. That tracker is written on the client thread
	 * and the step is chosen on Swing's, so for the tick in between it still
	 * answered with the step before -- and the tick in between is exactly when
	 * the quest refresh runs. The observed result: the step advanced
	 * to "take Jug of Water", and ten milliseconds later the guidance went back
	 * to the shopkeeper from the step before it and stayed there, until the
	 * player un-ticked a step they had already done because the plugin was
	 * insisting on it.
	 */
	private volatile Step currentStep;

	/**
	 * How close counts as arrived.
	 *
	 * <p>Ten tiles: a destination is a building or a bank rather than a square,
	 * and the guide's coordinate is wherever the wiki put its map marker.
	 */
	private static final int ARRIVAL_TILES = 10;

	@Inject
	private GuideBankTags bankTags;

	@Inject
	private WithdrawTracker withdrawTracker;

	@Inject
	private WithdrawOverlay withdrawOverlay;

	@Inject
	private BankHelper bankHelper;

	@Inject
	private BankButtonOverlay bankButtonOverlay;

	@Inject
	private SetupProgress setupProgress;

	@Inject
	private HighlightOverlay highlightOverlay;

	@Inject
	private CurrentStepOverlay currentStepOverlay;

	private GuidePanel panel;
	private NavigationButton navButton;
	private Guide guide;
	@Inject
	private InventoryActionProgress actionProgress;

	@Inject
	private ItemGoalProgress itemGoalProgress;

	@Inject
	private BuyProgress buyProgress;

	@Inject
	private AmountBox amountBox;

	@Inject
	private HubOffer hubOffer;

	@Inject
	private RewardWatch rewardWatch;

	@Inject
	private DoneProgress doneProgress;

	@Inject
	private HouseRooms houseRooms;

	@Inject
	private QuestGuide questGuide;

	@Inject
	private RouteWatch routeWatch;

	@Inject
	private RouteColour routeColour;

	@Inject
	private CourseProgress courseProgress;

	@Inject
	private PluginManager pluginManager;

	/** Npcs the player has hit, by index, so only their own kills count. */
	private final Set<Integer> hit = new HashSet<>();
	private boolean inHouse;

	private volatile Progress progress = new Progress();
	private volatile String progressProfile;
	/** Something besides the bag that decides what is coming up: a level, or a setting. */
	private volatile boolean levelsChanged = true;

	/**
	 * Quest Helper conditions that are remembered rather than read: a fact
	 * stored for the account once it was seen, a line of dialogue the player
	 * has been shown, a set of conditions that passed once. Murder Mystery's
	 * whole investigation turns on these -- which thread was found, which
	 * suspect was spoken to -- and without them every one of its nine branches
	 * was dropped and the guide stayed on "search the window".
	 */
	private final QuestObservations observations = new QuestObservations();
	private volatile boolean progressReady;

	/**
	 * A varbit changed, so a quest may have completed -- but the check has to
	 * wait for a tick, because Quest.getState cannot run inside the script that
	 * posted the event.
	 */
	private String questStatusFor;
	private boolean questCheckPending;

	@Provides
	B0atyGuideConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(B0atyGuideConfig.class);
	}

	/**
	 * Move a saved old default to the new one, once.
	 *
	 * <p>RuneLite writes defaults into the profile, so changing the default alone
	 * would leave everyone who has run the plugin on the old green. Only that
	 * exact value is replaced, and only the first time, so a chosen colour stays.
	 */
	private void replaceOldHighlightColour()
	{
		if (configManager.getConfiguration(B0atyGuideConfig.GROUP, HIGHLIGHT_MIGRATED_KEY) != null)
		{
			return;
		}
		if (B0atyGuideConfig.OLD_HIGHLIGHT_COLOR.equals(config.highlightColor()))
		{
			configManager.setConfiguration(B0atyGuideConfig.GROUP, "highlightColor", Color.CYAN);
		}
		configManager.setConfiguration(B0atyGuideConfig.GROUP, HIGHLIGHT_MIGRATED_KEY, true);
	}

	@Override
	protected void startUp() throws Exception
	{
		guide = new GuideLoader(gson).loadBundled();
		// INFO, not DEBUG: this plugin's entire job is loading a data file, so
		// "which revision, how many steps" is the first thing anyone diagnosing
		// it needs, and it is one line per session.
		log.info("loaded guide revid {} ({} sections, {} steps, hash {})",
			guide.getSourceRevid(), guide.getSections().size(),
			guide.getStepCount(), guide.getContentHash());

		sectionImages.setExpectedHashes(guide::imageHashFor);
		planner.setGuide(guide);
		lamps.setGuide(guide);
		replaceOldHighlightColour();
		loadProgress();

		panel = injector.getInstance(GuidePanel.class);
		panel.setShortestPathAction(this::routeWithShortestPath);
		panel.setPlanActions(this::askPlace, this::takePlace, this::undoPlace, this::copyReport);
		panel.init(guide, progress, this::onStepToggled, this::onStepSelected,
			this::onSectionToggled, config::fontSize, config::collapseCompleted,
			sectionImages, config::showSectionImages,
			config::showFeatures, this::onFeaturesDismissed);

		// One 56x56 asset, resized per use: the sidebar wants a small square,
		// the world map wants something larger.
		final BufferedImage icon = ImageUtil.resizeImage(
			ImageUtil.loadImageResource(B0atyGuidePlugin.class, GuideIcon.RESOURCE),
			GuideIcon.SIDEBAR, GuideIcon.SIDEBAR);
		navButton = NavigationButton.builder()
			.tooltip("Pingu's B0aty HCIM Guide v3")
			.icon(icon)
			.priority(6)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navButton);
		overlayManager.add(highlightOverlay);
		currentStepOverlay.setGuide(guide);
		dialogueHighlighter.setGuide(guide);
		overlayManager.add(currentStepOverlay);
		overlayManager.add(minimapOverlay);
		overlayManager.add(pathOverlay);
		overlayManager.add(withdrawOverlay);
		overlayManager.add(bankButtonOverlay);
		overlayManager.add(spellOverlay);
		overlayManager.add(minigameOverlay);
		overlayManager.add(fairyRingOverlay);
		overlayManager.add(shopOverlay);
		overlayManager.add(interfaceOverlay);
		overlayManager.add(keepOverlay);
		if (config.registerBankTags())
		{
			bankTags.register(guide);
		}

		selectCurrentStep();
	}

	@Override
	protected void shutDown()
	{
		progressReady = false;
		currentStep = null;
		lastInstruction = null;
		playerAt = null;
		questCheckPending = false;
		// startUp() can fail part way -- a bad guide.json throws before the nav
		// button exists -- and RuneLite calls shutDown() regardless. Removing a
		// null navigation throws inside ClientUI on the EDT, which surfaces as
		// an uncaught exception with none of our frames in the trace.
		overlayManager.remove(highlightOverlay);
		overlayManager.remove(currentStepOverlay);
		currentStepOverlay.setGuide(null);
		dialogueHighlighter.setGuide(null);
		overlayManager.remove(minimapOverlay);
		overlayManager.remove(pathOverlay);
		overlayManager.remove(withdrawOverlay);
		overlayManager.remove(bankButtonOverlay);
		overlayManager.remove(spellOverlay);
		overlayManager.remove(minigameOverlay);
		overlayManager.remove(fairyRingOverlay);
		overlayManager.remove(shopOverlay);
		overlayManager.remove(interfaceOverlay);
		overlayManager.remove(keepOverlay);
		if (navButton != null)
		{
			clientToolbar.removeNavigation(navButton);
			navButton = null;
		}
		placeAsked = false;
		placeTicked = Collections.emptySet();
		paceShown = "";
		clientThread.invokeLater(() ->
		{
			// Unless it has been started again since.
			if (guide != null) { return; }
			planner.load(null);
			planner.setGuide(null);
			lamps.setGuide(null);
		});
		releaseTrackers();
		if (panel != null)
		{
			panel.deinit();
		}
		panel = null;
		guide = null;
	}

	// --- progress ----------------------------------------------------------

	/**
	 * Progress belongs to RuneLite's RuneScape-account key, not its UI profile.
	 * Before login no account is selected and progress edits are disabled.
	 */
	private synchronized void loadProgress()
	{
		final String account = client.getGameState() == GameState.LOGGED_IN ? configManager.getRSProfileKey() : null;
		// A hop/reconnect or UI-profile change is not an account change. Keep
		// the same progress object so the sidebar need not rebuild or lose its
		// scroll position. A genuinely different account still loads its save.
		if (account != null && account.equals(progressProfile))
		{
			progressReady = true;
			return;
		}
		automaticRoutes.reset();
		progressProfile = account;
		progressReady = progressProfile != null;
		final Map<String, String> memory = readQuestMemory(progressProfile);
		clientThread.invokeLater(() -> observations.load(memory));
		final Set<String> setUp = progressProfile == null ? Collections.emptySet()
			: parseIds(configManager.getConfiguration(B0atyGuideConfig.GROUP, progressProfile, SETUP_KEY));
		clientThread.invokeLater(() -> setupProgress.load(setUp));
		final String bought = progressProfile == null ? null
			: configManager.getConfiguration(B0atyGuideConfig.GROUP, progressProfile, BUYING_KEY);
		clientThread.invokeLater(() -> buyProgress.load(bought));
		clientThread.invokeLater(() -> planner.load(account));
		placeTicked = Collections.emptySet();
		if (!progressReady)
		{
			progress = new Progress(Collections.emptySet(), Collections.emptySet());
			return;
		}
		String stored = configManager.getConfiguration(B0atyGuideConfig.GROUP, progressProfile, PROGRESS_KEY);
		String manual = configManager.getConfiguration(B0atyGuideConfig.GROUP, progressProfile, MANUAL_KEY);
		// A legacy save has no account identity. The author's migration policy is
		// first logged-in account only; never seed every alt from the same save.
		String claimed = configManager.getConfiguration(B0atyGuideConfig.GROUP, "legacyProgressAccount");
		if (shouldImportLegacy(stored, manual, claimed))
		{
			stored = config.progress();
			manual = config.manualProgress();
			configManager.setConfiguration(B0atyGuideConfig.GROUP, progressProfile, PROGRESS_KEY,
				stored == null ? "" : stored);
			configManager.setConfiguration(B0atyGuideConfig.GROUP, progressProfile, MANUAL_KEY,
				manual == null ? "" : manual);
		}
		if (claimed == null)
		{
			configManager.setConfiguration(B0atyGuideConfig.GROUP, "legacyProgressAccount", progressProfile);
		}
		progress = new Progress(parseIds(stored), parseIds(manual));

		final int migrated = progress.applyMigrations(guide.getMigrations());
		final int pruned = progress.prune(guide);
		if (migrated > 0 || pruned > 0)
		{
			log.debug("progress: {} step(s) migrated, {} dropped", migrated, pruned);
			saveProgress();
		}
	}

	static boolean shouldImportLegacy(String stored, String manual, String claimed)
	{
		// Empty strings are intentional saved progress, not a missing save.
		return stored == null && manual == null && claimed == null;
	}

	private static Set<String> parseIds(String stored)
	{
		final Set<String> ids = new LinkedHashSet<>();
		if (stored != null && !stored.isEmpty())
		{
			ids.addAll(Arrays.asList(stored.split(",")));
			ids.remove("");
		}
		return ids;
	}

	/** This account's remembered Quest Helper facts, or none. */
	private Map<String, String> readQuestMemory(String account)
	{
		if (account == null)
		{
			return Collections.emptyMap();
		}
		final String stored = configManager.getConfiguration(B0atyGuideConfig.GROUP, account, QUEST_MEMORY_KEY);
		if (stored == null || stored.isEmpty())
		{
			return Collections.emptyMap();
		}
		try
		{
			final Map<String, String> parsed = gson.fromJson(stored,
				new com.google.gson.reflect.TypeToken<Map<String, String>>() { }.getType());
			return parsed == null ? Collections.emptyMap() : parsed;
		}
		catch (com.google.gson.JsonParseException e)
		{
			log.warn("discarding unreadable quest memory for this account", e);
			return Collections.emptyMap();
		}
	}

	/**
	 * Written only when something new was remembered, and only to the account
	 * it was remembered for -- the same rule progress follows.
	 */
	private void saveQuestMemory()
	{
		final String account = progressProfile;
		if (!observations.isDirty() || !progressReady || account == null
			|| !account.equals(configManager.getRSProfileKey()))
		{
			return;
		}
		configManager.setConfiguration(B0atyGuideConfig.GROUP, account, QUEST_MEMORY_KEY,
			gson.toJson(observations.snapshot()));
	}

	private synchronized void saveProgress()
	{
		// Account key is stable across routine config saves. Explicitly address
		// the captured account in both writes; never use a changing ambient key.
		if (!progressReady || progressProfile == null
			|| !progressProfile.equals(configManager.getRSProfileKey()))
		{
			return;
		}
		configManager.setConfiguration(
			B0atyGuideConfig.GROUP, progressProfile, PROGRESS_KEY, String.join(",", progress.completedIds()));
		configManager.setConfiguration(
			B0atyGuideConfig.GROUP, progressProfile, MANUAL_KEY, String.join(",", progress.manualIds()));
	}

	/**
	 * Tick or untick a whole bank.
	 *
	 * <p>Un-ticking keeps the steps the player ticked individually, so pressing
	 * this by accident never loses work.
	 */
	private void askPlace()
	{
		if (progressReady) { placeAsked = true; }
		else if (panel != null) { panel.showPlaceProblem("Log in first, so your quests and levels can be read."); }
	}

	private synchronized void takePlace(Collection<Step> steps)
	{
		if (!progressReady) { return; }
		final List<String> ids = new ArrayList<>();
		for (Step step : steps) { ids.add(step.getId()); }
		placeTicked = progress.completeAll(ids);
		saveProgress();
		selectCurrentStep();
		if (panel != null) { panel.showPlaceTaken(placeTicked.size()); }
	}

	private synchronized void undoPlace()
	{
		if (!progressReady) { return; }
		progress.takeBack(placeTicked);
		placeTicked = Collections.emptySet();
		saveProgress();
		selectCurrentStep();
	}

	/** From the game tick only: asking for a quest's state runs a client script. */
	private void findPlace()
	{
		if (!placeAsked) { return; }
		placeAsked = false;
		if (panel == null) { return; }
		final Map<Quest, Boolean> finished = new EnumMap<>(Quest.class);
		final FindPlace.Place place = FindPlace.of(guide, step -> step.getQuestFinish().isEmpty()
			? step.getCompletion().isSatisfiedBy(client::getVarpValue, client::getVarbitValue, this::realLevel)
			: step.getQuestFinish().stream().map(this::questFor).allMatch(quest -> quest != null
				&& finished.computeIfAbsent(quest, one -> one.getState(client) == QuestState.FINISHED)));
		if (place == null)
		{
			panel.showPlaceProblem("Too little is done on this account to tell, so the start of the guide is your place.");
		}
		else if (place.getBefore().stream().allMatch(step -> progress.isComplete(step.getId())))
		{
			panel.showPlaceProblem("You are up to date: everything before " + place.getSection().getDisplayLabel() + " is ticked.");
		}
		else { panel.showPlace(place); }
	}

	/** What the panel says besides the steps: what is coming up, and the time. */
	private void refreshPlan()
	{
		final Section section = progress.sectionOf(guide, currentStep);
		final boolean different = planner.tick(currentStep, section, atBank());
		if (panel == null) { return; }
		if (different || levelsChanged)
		{
			levelsChanged = false;
			panel.showComing(planner.coming(this::realLevel), planner.isBankKnown(), config.lookAheadBanks());
			panel.showLeftovers(config.showLeftovers() ? planner.leftovers() : null, planner.isBankKnown());
			bankTags.setLeftovers(planner.leftoverIds());
		}
		final String[] pace = config.showPace() ? planner.pace(progress, section) : new String[]{"", ""};
		if (pace[0].equals(paceShown)) { return; }
		paceShown = pace[0];
		panel.showPace(pace[0], pace[1]);
	}

	/** All there is to know about a step that goes wrong, without who is playing. */
	private void copyReport()
	{
		clientThread.invokeLater(() ->
		{
			final Step step = currentStep;
			final GuidePanel shown = panel;
			if (guide == null || step == null || shown == null) { return; }
			final Section section = progress.sectionOf(guide, step);
			final QuestHelperSteps.Instruction instruction = lastInstruction;
			final List<String> lines = new ArrayList<>();
			lines.add("Pingu's B0aty HCIM Guide v3 " + VERSION + ", guide " + guide.getSourceRevid() + " " + guide.getContentHash());
			lines.add((section == null ? "" : section.getDisplayLabel() + ", ") + "step " + step.getId() + ": " + step.getText());
			lines.add("Standing at " + places(playerAt == null ? Collections.emptyList() : Collections.singletonList(playerAt)));
			lines.add("Looking for " + (sceneTracker.getWantedNames().isEmpty() ? "nothing" : String.join(", ", sceneTracker.getWantedNames()))
				+ " " + sceneTracker.getWantedIds() + " at " + places(sceneTracker.getWantedAt()));
			lines.add("Marked: " + sceneTracker.getNpcs().size() + " people or monsters, " + sceneTracker.getObjects().size() + " objects");
			if (instruction != null) { lines.add("Quest step: " + instruction.getText()); }
			final QuestHelperSteps helper = guide.questHelperFor(step);
			final QuestHelperSteps.Var var = helper == null ? null : helper.getVar();
			if (var != null)
			{
				lines.add("Quest stage: " + (var.isVarbit() ? "varbit " + var.getId() + " = " + client.getVarbitValue(var.getId())
					: "varp " + var.getId() + " = " + client.getVarpValue(var.getId())));
			}
			final List<String> missing = new ArrayList<>();
			for (ItemRef item : withdrawTracker.getMissing()) { missing.add(item.getName()); }
			if (!missing.isEmpty()) { lines.add("Missing: " + String.join(", ", missing)); }
			lines.add("What went wrong: ");
			Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(String.join("\n", lines)), null);
			shown.showRouteStatus("Copied. Paste it where you report the bug, and say what went wrong.");
		});
	}

	private static String places(List<WorldPoint> places)
	{
		final List<String> said = new ArrayList<>();
		for (WorldPoint at : places) { said.add(at.getX() + ", " + at.getY() + ", " + at.getPlane()); }
		return said.isEmpty() ? "no known place" : String.join(" or ", said);
	}

	private synchronized void onSectionToggled(Section section, boolean complete)
	{
		if (!progressReady) { return; }
		if (progress.setSectionComplete(section, complete))
		{
			saveProgress();
		}
		selectCurrentStep();
	}

	private synchronized void onStepToggled(Step step, boolean complete)
	{
		if (!progressReady) { return; }
		progress.setComplete(step.getId(), complete);
		saveProgress();
		selectCurrentStep();
	}

	/**
	 * The player closed the feature list. Written to config so it stays closed,
	 * and findable again under Panel in the settings.
	 */
	private void onFeaturesDismissed(boolean show)
	{
		configManager.setConfiguration(
			B0atyGuideConfig.GROUP, "showFeatures", Boolean.toString(show));
	}

	/** Explicit button request; remains available with automatic routing turned off. */
	private void routeWithShortestPath()
	{
		final Step requested = currentStep;
		clientThread.invokeLater(() ->
		{
			if (!progressReady || requested == null || currentStep != requested
				|| client.getGameState() != GameState.LOGGED_IN || panel == null)
			{
				return;
			}
			final QuestHelperSteps.Instruction instruction = instructionFor(requested);
			final PluginMessage message = ShortestPathBridge.messageFor(requested, instruction);
			if (message != null)
			{
				automaticRoutes.remember(requested, instruction, message);
				eventBus.post(message);
				panel.showRouteStatus("Destination sent. Enable the Shortest Path plugin to display its route.");
			}
			else
			{
				panel.showRouteStatus("This step has no single resolved destination.");
			}
		});
	}

	/** Have Quest Helper open for the quest the guide is on, and for nothing else. */
	private void followQuest()
	{
		final Step step = currentStep;
		questGuide.follow(config.runQuestHelper() ? questToRun(step) : null);
		if (questGuide.takeClosed()) { routeWatch.questClosed(); }
		// The guide's own errand inside a quest keeps its marks: Quest Helper
		// may be waiting on somebody else entirely.
		final boolean quiet = questGuide.isGuiding() && step != null && (step.isQuestStep()
			? step.isQuestFollow() || step.getTarget() == null || step.getTarget().getIds().isEmpty()
			: step.getQuestLead() != null && !questWaits(step));
		if (quiet == sceneTracker.isQuiet()) { return; }
		sceneTracker.setQuiet(quiet);
		if (quiet)
		{
			worldMapMarker.clear();
		}
		else if (step != null)
		{
			worldMapMarker.setStep(step, lastInstruction);
		}
	}

	/** Null where the step is not the quest, or its part of the quest is over. */
	private String questToRun(Step step)
	{
		if (step == null || guide == null || QuestProgress.explicitGoalSatisfied(guide, step,
			client::getVarbitValue, client::getVarpValue, withdrawTracker.carried()))
		{
			return null;
		}
		if (step.getQuestOpen() != null) { return step.getQuestOpen(); }
		if (step.isQuestStep()) { return step.getQuestRun(); }
		return questWaits(step) ? null : step.getQuestContext();
	}

	/** Whether the step's own thing is what to do now, and not the quest it is inside. */
	private boolean questWaits(Step step)
	{
		return !QuestProgress.questLeads(guide, step, client::getVarbitValue,
			client::getVarpValue, withdrawTracker.carried());
	}

	/** Cheap per-tick change check; only resolved selection changes send external requests. */
	private void updateAutomaticRoute()
	{
		// Auto-completion can queue a new selection during this tick. Never pair
		// that step with the previous step's instruction while the callback waits.
		if (sceneTracker.getStep() != currentStep) { return; }
		final PluginMessage message = automaticRoutes.next(config.alwaysUseShortestPath() && !sceneTracker.isQuiet(),
			currentStep, sceneTracker.getInstruction());
		if (message != null) { eventBus.post(message); }
	}

	@Subscribe
	public void onPluginMessage(PluginMessage message)
	{
		routeWatch.onMessage(message);
		routeColour.onMessage(message);
		quickRoute.onMessage(message);
	}

	/** Shortest Path's line in the guide's colour, for as long as this plugin runs. */
	private void colourRoutes()
	{
		final boolean wanted = config.colourShortestPath() && shortestPathOn();
		final PluginMessage message = routeColour.tick(wanted ? config.highlightColor() : null, ownRouteColours());
		if (message != null) { eventBus.post(message); }
	}

	private Map<String, Color> ownRouteColours()
	{
		final Map<String, Color> own = new HashMap<>();
		for (String key : new String[]{"colourPath", "colourPathCalculating", "colourBankPickupHighlight"})
		{
			final Color colour = configManager.getConfiguration("shortestpath", key, Color.class);
			if (colour != null) { own.put(key, colour); }
		}
		return own;
	}

	/** One route at a time: see {@link RouteWatch}. */
	private void watchRoutes()
	{
		final Step step = currentStep;
		if (step == null || sceneTracker.getStep() != step) { return; }
		final Set<WorldPoint> places = new HashSet<>(WorldMapMarker.locate(step, sceneTracker.getInstruction()));
		if (step.getArrivesAt() != null) { places.add(step.getArrivesAt()); }
		final Integer finish = configManager.getConfiguration("shortestpath", "finishDistance", Integer.class);
		final PluginMessage message = routeWatch.tick(shortestPathOn(), questGuide.isGuiding(),
			!sceneTracker.isQuiet() && config.showPath(), places, playerAt, finish == null ? 5 : finish,
			approachTracker.getApproach() != null && pathTracker.getPath().size() >= 2 && !quickRoute.isLeading());
		if (message != null) { eventBus.post(message); }
	}

	/** Teleports, fairy rings and the like, where they beat walking there: see {@link QuickRoute}. */
	private void askQuickestRoute()
	{
		final Step step = currentStep;
		if (step == null || sceneTracker.getStep() != step) { return; }
		// While a quest runs, Quest Helper says where to go and draws the way itself.
		final boolean quest = sceneTracker.isQuiet();
		final Set<WorldPoint> places = new HashSet<>();
		if (quest)
		{
			if (routeWatch.getTarget() != null) { places.add(routeWatch.getTarget()); }
		}
		else if (QuickRoute.mayChoose(step))
		{
			places.addAll(WorldMapMarker.locate(step, sceneTracker.getInstruction()));
			if (step.getArrivesAt() != null) { places.add(step.getArrivesAt()); }
			if (places.isEmpty()) { places.addAll(step.getDoneWhenPlaces()); }
		}
		final PluginMessage message = quickRoute.tick(config.quickestRoute() && config.showPath() && shortestPathOn(),
			places, routeWatch.getTarget(), !quest, playerAt, withdrawTracker.carried().keySet().hashCode() + "");
		if (message != null) { eventBus.post(message); }
	}

	private boolean shortestPathOn()
	{
		for (Plugin plugin : pluginManager.getPlugins())
		{
			if ("shortestpath.ShortestPathPlugin".equals(plugin.getClass().getName()))
			{
				return pluginManager.isPluginActive(plugin);
			}
		}
		return false;
	}

	/** Also works when Shortest Path is installed/enabled after this plugin. */
	@Subscribe
	public void onPluginChanged(PluginChanged event)
	{
		if (event.isLoaded() && "shortestpath.ShortestPathPlugin".equals(event.getPlugin().getClass().getName()))
		{
			clientThread.invokeLater(automaticRoutes::reset);
		}
	}

	private void onStepSelected(Step step)
	{
		if (!progressReady) { return; }
		currentStep = step;
		withdrawTracker.update(guide, step);
		final Guide selectedGuide = guide;
		clientThread.invokeLater(() ->
		{
			if (!progressReady || guide == null || guide != selectedGuide || currentStep != step
				|| client.getGameState() != GameState.LOGGED_IN)
			{
				return;
			}
			lastInstruction = instructionFor(step);
			sceneTracker.setStep(step, labelFor(step), lastInstruction);
			groundItems.setStep(step, lastInstruction);
			worldMapMarker.setStep(step, lastInstruction);
			pathTracker.clear();
		});
	}

	/**
	 * Whether any static child of a widget shows the wanted words.
	 *
	 * <p>Quest Helper's checkChildren: some interfaces put their text on the
	 * rows rather than on the box around them, and reading only the parent
	 * answers no to a menu that plainly says yes.
	 */
	private static boolean childShows(Widget parent, String wanted)
	{
		final Widget[] children = parent.getStaticChildren();
		if (children == null)
		{
			return false;
		}
		for (Widget child : children)
		{
			if (child == null || child.isHidden())
			{
				continue;
			}
			final String showing = child.getText();
			if (showing != null && showing.contains(wanted))
			{
				return true;
			}
		}
		return false;
	}

	/**
	 * What Quest Helper says to do on this step right now, or null.
	 *
	 * <p>Called on the client thread: branch conditions also inspect widgets and
	 * the live scene, not only quest vars. Re-read as the quest advances rather
	 * than resolved only once when a step is selected.
	 */
	private QuestHelperSteps.Instruction instructionFor(Step step)
	{
		if (step != null && step.getJourney() != null)
		{
			resolvedPanel = null;
			return step.getJourney().now(playerAt, withdrawTracker.carried(), progressVars);
		}
		final QuestHelperSteps.Instruction obstacle = config.highlightCourses()
			? courseProgress.next(guide, step, playerAt) : null;
		if (obstacle != null)
		{
			resolvedPanel = null;
			return obstacle;
		}
		return config.showQuestSteps() && !questGuide.isGuiding() ? resolveInstruction(step) : null;
	}

	/** The game's own progress values and nothing else, which is all a journey asks about. */
	private final QuestHelperSteps.Vars progressVars = new QuestHelperSteps.Vars()
	{
		@Override
		public int varbit(int id) { return client.getVarbitValue(id); }

		@Override
		public int varplayer(int id) { return client.getVarpValue(id); }
	};

	/** Client-thread evaluation, independent of whether guidance is displayed. */
	private QuestHelperSteps.Instruction resolveInstruction(Step step)
	{
		resolvedPanel = null;
		if (step == null || guide == null
			|| QuestProgress.explicitGoalSatisfied(guide, step, client::getVarbitValue,
				client::getVarpValue, withdrawTracker.carried())
			|| (!step.isQuestStep() && questWaits(step)))
		{
			return null;
		}
		// Only where the step is the quest, or is nested inside one. The build
		// attaches a quest helper wherever the guide names a quest, and it names
		// them in passing all the time -- "Head to the Grand Tree" is a walk,
		// and answering it with "talk to King Narnode Shareen" sent players off
		// after an npc the guide was not asking for yet.
		//
		// A sub-step is the other way round: "Take 1 extra Rotten Apple" under
		// "Start Biohazard until you get the samples" is done while running
		// Biohazard, so that is the quest to show, not the one its own bracket
		// names.
		final String key = step.isQuestStep()
			? step.getQuestHelper() : step.getQuestContext();
		final QuestHelperSteps helper = key == null ? null : guide.getQuestHelpers().get(key);
		final QuestHelperSteps.Var var = helper == null ? null : helper.getVar();

		// "Catch Orange Salamander while passing" on the way through Spirits of the Elid is the diary's.
		QuestHelperSteps.Instruction instruction = step.isDiaryErrand() ? guide.diaryTaskFor(step) : null;
		if (instruction == null && var != null)
		{
			instruction = helper.at(var.isVarbit()
				? client.getVarbitValue(var.getId())
				: client.getVarpValue(var.getId()));
		}
		if (instruction == null)
		{
			// A diary task has no progress value -- it is done or it is not --
			// so Quest Helper's step for it stands until the bit is set, and
			// setting that bit is already what ticks the guide's step off.
			instruction = guide.diaryTaskFor(step);
		}
		if (instruction == null)
		{
			return null;
		}

		// Where the player is standing and what they are carrying decide between
		// a conditional's branches, wherever Quest Helper's own condition was a
		// zone, an item, or both. Downstairs it is "climb the ladder"; upstairs
		// it is the cat the milk is for; and with the kitten in hand it is
		// "return the kitten to Gertrude's cat".
		// This now also reads live scene objects and widgets. Even though a var
		// lookup is cheap, the complete evaluation belongs on the client thread.
		// Several branches can ask about scenery. Share one lazy index during
		// this evaluation only; the next call must see despawns and impostors.
		final SceneTracker.PresenceCheck presence = sceneTracker.conditionCheck();
		final QuestHelperSteps.Vars vars = new QuestHelperSteps.Vars()
			{
				@Override
				public int varbit(int id)
				{
					return client.getVarbitValue(id);
				}

				@Override
				public int varplayer(int id)
				{
					return client.getVarpValue(id);
				}

				@Override
				public String strongest()
				{
					return QuestHelperSteps.strongest(client.getRealSkillLevel(Skill.ATTACK),
						client.getRealSkillLevel(Skill.STRENGTH), client.getRealSkillLevel(Skill.RANGED),
						client.getRealSkillLevel(Skill.MAGIC));
				}

				@Override
				public boolean here(String kind, List<Integer> ids,
					List<List<Integer>> zone)
				{
					return presence.isPresent(kind, ids, zone);
				}

				@Override
				public boolean interfaceOpen(int id)
				{
					final Widget widget = client.getWidget(id);
					return widget != null && !widget.isHidden();
				}

				/**
				 * Quest Helper's WidgetTextRequirement.checkWidget, followed
				 * exactly: the named widget, then the named child of it if one
				 * was given, and a "contains" test against each wanted string.
				 * Hidden never counts -- the interface has to be on screen, not
				 * merely loaded.
				 */
				@Override
				public boolean widgetShows(QuestHelperSteps.Shown shown)
				{
					Widget widget = client.getWidget(shown.getGroup(), shown.getChild());
					if (widget == null)
					{
						return false;
					}
					if (shown.getIndex() != null)
					{
						widget = widget.getChild(shown.getIndex());
					}
					if (widget == null || widget.isHidden())
					{
						return false;
					}
					if (shown.getModel() != null) { return widget.getModelId() == shown.getModel(); }
					if (shown.getSprite() != null) { return widget.getSpriteId() == shown.getSprite(); }
					for (String wanted : shown.getText())
					{
						if (wanted == null)
						{
							continue;
						}
						final String showing = widget.getText();
						if (showing != null && showing.contains(wanted))
						{
							return true;
						}
						if (shown.isChildren() && childShows(widget, wanted))
						{
							return true;
						}
					}
					return false;
				}

				@Override
				public boolean remembered(String memoryKey, String value, boolean persistent)
				{
					return observations.remembered(memoryKey, value, persistent);
				}

				@Override
				public boolean npc(String how, List<Integer> ids, List<List<Integer>> zone)
				{
					return presence.isNpc(how, ids, zone);
				}

				@Override
				public boolean inInstance() { return client.getTopLevelWorldView().isInstance(); }

				@Override
				public int level(String skill, String by)
				{
					final int real = client.getRealSkillLevel(Skill.valueOf(skill));
					final int now = client.getBoostedSkillLevel(Skill.valueOf(skill));
					return "now".equals(by) ? now : "best".equals(by) ? Math.max(now, real) : real;
				}

				@Override
				public int weight() { return client.getWeight(); }

				@Override
				public int worn(int itemId)
				{
					final ItemContainer worn = client.getItemContainer(InventoryID.WORN);
					return worn == null ? 0 : worn.count(itemId);
				}

				@Override
				public boolean dialogSeen(QuestHelperSteps.Dialog dialog)
				{
					return observations.dialogSeen(dialog);
				}

				/** ItemRequirement.alsoCheckBank: the bank as last seen, which the game forgets once it is shut. */
				@Override
				public int banked(int itemId)
				{
					final ItemContainer bank = client.getItemContainer(InventoryID.BANK);
					return bank == null ? planner.banked(itemId) : bank.count(itemId);
				}
			};
		final Map<Integer, Integer> held = QuestProgress.guidanceInventory(step, withdrawTracker.carried());
		// Quest Helper re-checks its remembered conditions every tick, whether
		// or not their branch is the one in force, so the fact is on record by
		// the time a later branch asks for it. Then the same evaluation as ever.
		observations.bind(key, helper);
		observations.observe(playerAt, held, vars);
		saveQuestMemory();
		resolvedPanel = instruction.confirmedPanel(playerAt, held, vars);
		if (resolvedPanel == null && var != null && step.getQuestDoneAt() != null
			&& (var.isVarbit() ? client.getVarbitValue(var.getId()) : client.getVarpValue(var.getId())) > step.getQuestDoneAt())
		{
			resolvedPanel = instruction.plainPanel(playerAt, held, vars);
		}
		return instruction.now(playerAt, held, vars);
	}

	/**
	 * Re-point the trackers when the quest moves under the current step.
	 *
	 * <p>Without this the highlight stays on the NPC that started the quest
	 * while the game is waiting on the next one, which is most of a quest.
	 */
	private void refreshQuestInstruction()
	{
		final Step current = currentStep;
		if (current == null)
		{
			return;
		}
		final QuestHelperSteps.Instruction now = instructionFor(current);
		if (now == lastInstruction)
		{
			return;
		}
		lastInstruction = now;
		if (current.getJourney() != null && now != null) { log.info("step {}: {}", current.getId(), now.getText()); }
		// The instruction moving can change what is on the floor to look for,
		// and where the map should be pointing.
		groundItems.setStep(current, now);
		if (!sceneTracker.isQuiet()) { worldMapMarker.setStep(current, now); }
		sceneTracker.setStep(current, labelFor(current), now);
		pathTracker.clear();
		// A root is only worth remembering while the guide is still asking
		// about roots.
		searchedObjects.clear();
	}

	/** "Bank 12" for the overlay heading, or null when the step is not in a section. */
	private String labelFor(Step step)
	{
		final Section section = progress.sectionOf(guide, step);
		return section == null ? null : section.getDisplayLabel();
	}

	private void selectCurrentStep()
	{
		if (guide == null || !progressReady)
		{
			return;
		}
		final Step current = progress.firstIncompleteStep(guide);
		currentStep = current;
		final Guide selectedGuide = guide;
		clientThread.invokeLater(() ->
		{
			// A later click or shutdown invalidates this queued selection. Keep
			// the step and its instruction together, never capture a mutable
			// lastInstruction field for a different step's deferred floor scan.
			if (!progressReady || guide != selectedGuide || currentStep != current
				|| client.getGameState() != GameState.LOGGED_IN)
			{
				return;
			}
			lastInstruction = instructionFor(current);
			sceneTracker.setStep(current, labelFor(current), lastInstruction);
			groundItems.setStep(current, lastInstruction);
			worldMapMarker.setStep(current, lastInstruction);
			pathTracker.clear();
			searchedObjects.clear();
		});
		withdrawTracker.update(guide, current);
		setupReminder.onBankChanged(progress.sectionOf(guide, current));
		if (panel != null)
		{
			panel.refresh(current);
		}
	}

	// --- auto-ticking ------------------------------------------------------

	/**
	 * Tick steps whose quest the client reports finished.
	 *
	 * <p><b>Never call this from inside a client script.</b> {@link
	 * Quest#getState} runs one, and the client refuses to run a script from
	 * within another -- it throws "scripts are not reentrant" and takes the
	 * client thread with it, which the player sees as the game hanging on
	 * "Please wait" at login. {@code VarbitChanged} in particular is posted
	 * from inside script execution; {@code GameTick} is not.
	 */
	private void syncQuestCompletion()
	{
		if (!progressReady || !config.autoTickQuests() || guide == null
			|| client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}

		boolean changed = false;
		// A quest can occur in many guide steps. getState runs a client script,
		// so ask once per quest in this pass, not once per occurrence in the
		// guide. The map is deliberately not retained across varbit changes.
		final Map<Quest, QuestState> states = new EnumMap<>(Quest.class);
		final Predicate<String> finished = constant ->
		{
			final Quest quest = questFor(constant);
			return quest != null
				&& states.computeIfAbsent(quest, q -> q.getState(client)) == QuestState.FINISHED;
		};
		for (Section section : guide.getSections())
		{
			for (Step step : section.getSteps())
			{
				if (progress.isComplete(step.getId()))
				{
					continue;
				}
				if (QuestProgress.finishedByQuests(step, finished))
				{
					if (rewardUnused(step)) { continue; }
					progress.setComplete(step.getId(), true);
					changed = true;
					continue;
				}
				// The step has to BE the quest. The guide names quests as the
				// reason for a step constantly -- "Buy 2x Bronze Med Helm
				// [Black Knights Fortress, Mournings End Pt II, Kings Ransom]"
				// -- and finishing any one of those would otherwise tick a step
				// whose helmets were never bought.
				final Tag tag = QuestProgress.canCompleteFromQuestState(step) ? step.getVerifiableQuest() : null;
				if (tag == null)
				{
					continue;
				}
				if (finished.test(tag.getConstant()))
				{
					progress.setComplete(step.getId(), true);
					changed = true;
				}
			}
		}

		if (changed)
		{
			saveProgress();
			selectCurrentStep();
		}
	}

	/**
	 * Tick the current step when the quest it names moves forward.
	 *
	 * <p>Reads varbits and varplayers only, so it is safe from inside a client
	 * script -- unlike the quest-state check, which runs one.
	 */
	private void syncQuestProgress()
	{
		if (!progressReady || !config.autoTickQuestProgress() || guide == null
			|| client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}

		final Step current = progress.firstIncompleteStep(guide);
		// Which of Quest Helper's own steps is being shown right now, branches
		// and all. Re-read rather than taken from lastInstruction: a branch can
		// turn over between ticks without the step changing, and that turning
		// over is precisely the event this is watching for.
		// Hiding the overlay must not discard a fine-grained stopping boundary
		// and fall back to a coarser quest value that can tick too early.
		resolveInstruction(current);
		if (current != null && current.getDoneWhen() != null)
		{
			// Checked by hand, because "the quest moved" is wrong for this one.
			questProgress.clear();
			return;
		}
		final Integer panelNow = resolvedPanel;
		if (questProgress.hasAdvanced(guide, current, client::getVarbitValue,
			client::getVarpValue, panelNow, withdrawTracker.carried()))
		{
			progress.setComplete(current.getId(), true);
			questProgress.clear();
			actionProgress.clear();
			itemGoalProgress.clear();
			saveProgress();
			selectCurrentStep();
			return;
		}
		questProgress.watch(guide, current, client::getVarbitValue, client::getVarpValue,
			panelNow);
	}

	/**
	 * Tick steps whose skill target has been reached.
	 *
	 * <p>Reads a level, which is a plain lookup -- safe from inside a client
	 * script, like the diary bits and unlike the quest state.
	 */
	private void syncSkillCompletion()
	{
		if (!progressReady || !config.autoTickSkills() || guide == null
			|| client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}

		if (AutoTick.completions(guide, progress, client::getVarpValue, client::getVarbitValue, this::realLevel,
			Completion.KIND_SKILL, this::rewardUnused) > 0)
		{
			saveProgress();
			selectCurrentStep();
		}
	}

	/**
	 * A real skill level by name, or 0 when the guide names one this client
	 * does not have -- which only happens if the data was built against a
	 * newer RuneLite.
	 */
	private int realLevel(String skillName)
	{
		try
		{
			return client.getRealSkillLevel(Skill.valueOf(skillName));
		}
		catch (IllegalArgumentException e)
		{
			log.debug("unknown skill {}", skillName);
			return 0;
		}
	}

	/**
	 * Tick diary steps whose bit the game has set.
	 *
	 * <p>Safe from anywhere, including inside a running script: reading a
	 * VarPlayer is an array lookup.
	 */
	private void syncDiaryCompletion()
	{
		if (!progressReady || !config.autoTickDiaries() || guide == null
			|| client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}

		if (AutoTick.completions(guide, progress, client::getVarpValue, client::getVarbitValue, this::realLevel,
			Completion.KIND_DIARY, this::rewardUnused) > 0)
		{
			saveProgress();
			selectCurrentStep();
		}
	}

	private Quest questFor(String constant)
	{
		try
		{
			return Quest.valueOf(constant);
		}
		catch (IllegalArgumentException e)
		{
			// The data was generated against a newer RuneLite than this build.
			// Not an error worth bothering the player about.
			log.debug("unknown quest constant {}", constant);
			return null;
		}
	}

	// --- events ------------------------------------------------------------

	@Subscribe
	public void onProfileChanged(ProfileChanged event)
	{
		progressReady = false;
		clientThread.invokeLater(() ->
		{
			if (guide == null) { return; }
			loadProgress();
			questProgress.clear();
			actionProgress.clear();
			itemGoalProgress.clear();
			withdrawTracker.clear();
			lastInstruction = null;
			final Progress loaded = progress;
			final GuidePanel shown = panel;
			SwingUtilities.invokeLater(() ->
			{
				if (shown != null && shown == panel && progress == loaded)
				{
					shown.setProgress(loaded);
				}
			});
			selectCurrentStep();
			questCheckPending = true;
		});
	}

	@Subscribe
	public void onRuneScapeProfileChanged(net.runelite.client.events.RuneScapeProfileChanged event)
	{
		onProfileChanged(null);
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		sceneTracker.onGameStateChanged(event);
		if (event.getGameState() == GameState.LOGIN_SCREEN
			|| event.getGameState() == GameState.HOPPING)
		{
			automaticRoutes.reset();
			questGuide.forget();
			routeWatch.reset();
			quickRoute.reset();
			sceneTracker.setQuiet(false);
			buyProgress.pause();
			planner.save();
			if (event.getGameState() == GameState.HOPPING) { doneProgress.hopped(); }
			else { doneProgress.clear(); }
			rewardWatch.clear();
			lamps.clear();
			progressReady = false;
			currentStep = null;
			sceneTracker.clear();
			questProgress.clear();
			actionProgress.clear();
			itemGoalProgress.clear();
			questStatusFor = null;
			playerAt = null;
			lastInstruction = null;
			worldMapMarker.clear();
			groundItems.clear();
			withdrawTracker.clear();
			bankHelper.clear();
			withdrawOverlay.clear();
			searchedObjects.clear();
			pathTracker.clear();
			bankTracker.clear();
			approachTracker.clear();
		}
		if (event.getGameState() == GameState.LOADING
			|| event.getGameState() == GameState.HOPPING)
		{
			// The scene is rebuilt, so every cached scan is stale.
			inHouse = false;
			hit.clear();
			approachTracker.onSceneChanged();
			groundItems.onSceneChanged();
			bankTracker.onSceneChanged();
			pathTracker.onSceneChanged();
			pathTracker.clear();
		}
		if (event.getGameState() == GameState.LOGGED_IN)
		{
			onProfileChanged(null);
			clientThread.invokeLater(() ->
			{
				syncQuestCompletion();
				syncDiaryCompletion();
				syncSkillCompletion();
				syncQuestProgress();
			});
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		if (!progressReady || guide == null || client.getGameState() != GameState.LOGGED_IN) { return; }
		// First of all: everything below decides using where the player is, and
		// the panel's thread reads this same snapshot rather than the client.
		playerAt = RealPoint.of(client, client.getLocalPlayer());
		if (config.autoTickTips() && Tips.tick(progress, guide))
		{
			saveProgress();
			selectCurrentStep();
		}

		// Order matters. Before the trackers, because a quest that moved
		// changes what they are looking for and doing it after would leave them
		// a tick behind; and the path and the arrows both ask the approach
		// tracker where they are really heading.
		dialogueHighlighter.onTick(questGuide.isGuiding() ? resolveInstruction(currentStep) : null);
		followQuest();
		refreshQuestInstruction();
		sceneTracker.update();
		sceneTracker.updateTravel(playerAt);
		refreshQuestSideTasks();
		// What the quest needs is worth taking out whoever is showing its steps.
		bankHelper.update(currentStep, currentStep != null && currentStep.isQuestStep()
			? resolveInstruction(currentStep) : null);
		syncSetup();
		syncArrived();
		syncBuying();
		syncAcquired();
		syncItemGoal();
		syncDone();
		syncBankTrip();
		syncInventoryAction();
		findPlace();
		refreshPlan();
		hubOffer.onTick(currentStep, dialogueHighlighter.talking() || atBank() || shopOverlay.isOpen());
		// Acquiring an explicit quest item need not move a varbit (Waterfall's
		// book is received before it is read). Check the fresh carried snapshot
		// each game tick as well as responding to quest progress events.
		syncQuestProgress();
		groundItems.onTick(withdrawTracker.carried());
		approachTracker.update();
		bankTracker.update(sceneTracker.getStep());
		countStops(sceneTracker.getStep());
		if (!sceneTracker.isQuiet())
		{
			pathTracker.update();
			if (pathTracker.takeRouteTurned()) { worldMapMarker.setStep(currentStep, lastInstruction); }
		}
		// Deferred out of onVarbitChanged, which runs inside a client script
		// where Quest.getState is not allowed. A tick's delay is invisible.
		if (rewardWatch.isWaiting() && rewardWatch.isOver(carriedNow(), client.getTickCount())) { questCheckPending = true; }
		if (questCheckPending)
		{
			questCheckPending = false;
			syncDiaryCompletion();
			syncSkillCompletion();
			syncQuestCompletion();
			questStatusFor = null;
		}
		refreshQuestStatus();
		updateAutomaticRoute();
		watchRoutes();
		askQuickestRoute();
		colourRoutes();
	}

	/**
	 * Tell the step box which quests the step still needs finished.
	 *
	 * <p>From the game tick only: asking for a quest's state runs a client script.
	 * Asked again when the step changes or a quest moves, not every tick.
	 */
	private void refreshQuestStatus()
	{
		final Step current = currentStep;
		if (current == null || current.getId().equals(questStatusFor))
		{
			return;
		}
		questStatusFor = current.getId();
		current.followQuest(constant ->
		{
			final Quest quest = questFor(constant);
			return quest != null && quest.getState(client) == QuestState.FINISHED;
		});
		final List<String> unfinished = new ArrayList<>();
		for (String constant : current.getQuestFinish())
		{
			final Quest quest = questFor(constant);
			if (quest != null && quest.getState(client) != QuestState.FINISHED)
			{
				unfinished.add(quest.getName());
			}
		}
		final Quest part = current.getQuestPart() == null ? null : questFor(current.getQuestPart());
		currentStepOverlay.setQuestStatus(current, unfinished, part == null ? null : part.getName());
	}

	/** Whether this finished step's lamp is still in the bag. */
	private boolean rewardUnused(Step step)
	{
		return rewardWatch.holdsBack(step, progress.firstIncompleteStep(guide), carriedNow(), client.getTickCount());
	}

	private Map<Integer, Integer> carriedNow()
	{
		final Map<Integer, Integer> carried = new HashMap<>();
		tally(carried, client.getItemContainer(InventoryID.INV));
		return carried;
	}

	/** Whether every quest the step finishes is finished. From the game tick only. */
	private boolean questsFinished(Step step)
	{
		for (String constant : step.getQuestFinish())
		{
			final Quest quest = questFor(constant);
			if (quest == null || quest.getState(client) != QuestState.FINISHED) { return false; }
		}
		return true;
	}

	/** Once per game tick, never per frame. */
	private void refreshQuestSideTasks()
	{
		Step current = currentStep;
		QuestHelperSteps helper = current == null || guide == null ? null
			: guide.getQuestHelpers().get(current.getQuestHelper());
		QuestHelperSteps.Var var = helper == null ? null : helper.getVar();
		if (!progressReady || var == null)
		{
			currentStepOverlay.setSideTasks(current, Collections.emptyList());
			groundItems.setAlongside(Collections.emptySet());
			return;
		}
		int value = var.isVarbit() ? client.getVarbitValue(var.getId()) : client.getVarpValue(var.getId());
		final List<Step> tasks = QuestSideTasks.visible(current, guide.errandsDuring(current), value, progress::isComplete);
		currentStepOverlay.setSideTasks(current, tasks);
		followSideTasks(current, tasks, value);
	}

	/** Mark what errands beside the quest still want, and tick those that have it. */
	private void followSideTasks(Step current, List<Step> tasks, int questValue)
	{
		final Set<Integer> wanted = new HashSet<>();
		boolean ticked = false;
		final ItemContainer inventory = client.getItemContainer(InventoryID.INV);
		if (inventory != null && tasks.stream().anyMatch(QuestSideTasks::isWatched))
		{
			final Map<Integer, Integer> held = new HashMap<>();
			tally(held, inventory);
			final Map<Integer, Integer> carried = unnoted(held);
			for (Step task : tasks)
			{
				if (!QuestSideTasks.isWatched(task)) { continue; }
				if (!QuestSideTasks.isDone(task, questValue, carried))
				{
					for (ItemRef item : task.getPickUps()) { wanted.addAll(item.getIds()); }
				}
				else if (config.autoTickAcquired() && current == progress.firstIncompleteStep(guide))
				{
					progress.setComplete(task.getId(), true);
					ticked = true;
				}
			}
		}
		groundItems.setAlongside(wanted);
		if (ticked)
		{
			saveProgress();
			selectCurrentStep();
		}
	}

	/** A wanted item hit the floor -- the chicken's bones and feather. */
	@Subscribe
	public void onItemSpawned(ItemSpawned event)
	{
		groundItems.onItemSpawned(event);
	}

	/** Someone picked it up, which may or may not have been this player. */
	@Subscribe
	public void onItemDespawned(ItemDespawned event)
	{
		groundItems.onItemDespawned(event);
	}

	/** What the player is carrying changed, so the missing list has too. */
	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		if (event.getContainerId() == InventoryID.BANK) { planner.bankChanged(event.getItemContainer()); }
		if (progressReady && guide != null
			&& (event.getContainerId() == InventoryID.INV || event.getContainerId() == InventoryID.WORN))
		{
			withdrawTracker.update(guide, currentStep);
		}
	}

	/**
	 * Tick the current step once the player is standing where it sent them.
	 *
	 * <p>Only steps the build marked as pure travel, and only the current one.
	 * The radius is generous because a destination is a building or a bank, not
	 * a tile, and stopping a few squares short still means you got there.
	 */
	private void syncArrived()
	{
		if (!progressReady || !config.autoTickArrival() || guide == null
			|| client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}

		final Step current = progress.firstIncompleteStep(guide);
		final WorldPoint where = current == null ? null : current.getArrivesAt();
		final WorldPoint at = playerAt;
		if (where == null || at == null)
		{
			return;
		}

		if (AutoTick.arrived(current, at, ARRIVAL_TILES))
		{
			progress.setComplete(current.getId(), true);
			saveProgress();
			selectCurrentStep();
		}
	}

	/**
	 * Tick the current step once the player is holding what it told them to get.
	 *
	 * <p>Only the current step, deliberately. Sweeping the guide would tick any
	 * future step whose items you happen to be carrying -- a later "Withdraw:
	 * Coins" would complete itself the moment you picked up a coin, hundreds of
	 * banks early.
	 *
	 * <p>Reads the item containers, so it needs the client thread.
	 */
	private void syncAcquired()
	{
		if (!progressReady || !config.autoTickAcquired() || guide == null
			|| client.getGameState() != GameState.LOGGED_IN) { return; }
		final Step current = progress.firstIncompleteStep(guide);
		// With a rule of its own, that decides: 190 items never are in one bag.
		if (current == null || !current.isAcquires() || current.getDoneWhen() != null) { return; }
		final Completion extra = current.getCompletion();
		if (extra != null && (!extra.isSatisfiedBy(client::getVarpValue, this::realLevel)
			|| (extra.hasDiaryCondition() && !config.autoTickDiaries())
			|| (extra.hasSkillCondition() && !config.autoTickSkills()))) { return; }
		final Map<Integer, Integer> held = new HashMap<>();
		tally(held, client.getItemContainer(InventoryID.INV));
		tally(held, client.getItemContainer(InventoryID.WORN));
		if (HeldItems.satisfied(current, current.isBuying() ? buyProgress.counted(current, unnoted(held), false) : held))
		{
			progress.setComplete(current.getId(), true);
			saveProgress();
			selectCurrentStep();
		}
	}

	/** Only words are added: no option is moved, taken away or stopped. */
	@Subscribe
	public void onMenuEntryAdded(MenuEntryAdded event)
	{
		if (progressReady) { planner.markMenu(event.getMenuEntry()); }
	}

	@Subscribe
	public void onVarClientIntChanged(VarClientIntChanged event)
	{
		// Later, as the box writes its question only after saying it is open.
		if (event.getIndex() == VarClientID.MESLAYERMODE) { clientThread.invokeLater(amountBox::changed); }
	}

	/** Keep count of what is bought, which is not the same as what is carried. */
	private void syncBuying()
	{
		final ItemContainer inventory = client.getItemContainer(InventoryID.INV);
		if (inventory == null)
		{
			buyProgress.pause();
			return;
		}
		final Step current = progress.firstIncompleteStep(guide);
		final Map<Integer, Integer> held = new HashMap<>();
		tally(held, inventory);
		tally(held, client.getItemContainer(InventoryID.WORN));
		buyProgress.observe(current == null ? null : progress.sectionOf(guide, current), current, unnoted(held),
			shopOverlay.isOpen(), atBank());
		if (buyProgress.isDirty() && progressProfile != null && progressProfile.equals(configManager.getRSProfileKey()))
		{
			configManager.setConfiguration(B0atyGuideConfig.GROUP, progressProfile, BUYING_KEY, buyProgress.save());
		}
	}

	/**
	 * With shift held, a click on something this step needs takes the right amount.
	 *
	 * <p>Only brings one of the game's own options to the top: one click is
	 * still one action, and the player's.
	 */
	@Subscribe(priority = -1)
	public void onPostMenuSort(PostMenuSort event)
	{
		// The menu on screen is not to change under the pointer.
		if (!progressReady || !config.shiftClickAmount() || client.isMenuOpen()
			|| !client.isKeyPressed(KeyCode.KC_SHIFT)) { return; }
		final Menu menu = client.getMenu();
		final MenuEntry[] entries = menu.getMenuEntries();
		final Widget slot = entries.length == 0 ? null : entries[entries.length - 1].getWidget();
		if (slot == null) { return; }
		final List<String> options = new ArrayList<>();
		for (MenuEntry entry : entries) { options.add(Text.removeTags(entry.getOption())); }
		final int best;
		if (slot.getId() == InterfaceID.Bankmain.ITEMS)
		{
			best = bankHelper.bestOption(options, slot.getItemId(), slot.getItemQuantity());
		}
		else if (slot.getId() == InterfaceID.Shopmain.ITEMS)
		{
			best = ShiftAmount.pick(options, shopOverlay.left(slot.getItemId()), ShiftAmount::bought);
		}
		else { return; }
		if (best < 0) { return; }
		final MenuEntry chosen = entries[best];
		// The later options are marked as ones a left click skips.
		if (chosen.getType() == MenuAction.CC_OP_LOW_PRIORITY) { chosen.setType(MenuAction.CC_OP); }
		System.arraycopy(entries, best + 1, entries, best, entries.length - best - 1);
		entries[entries.length - 1] = chosen;
		menu.setMenuEntries(entries);
	}

	/** Which of a step's places is next: one is done once the game keeps it, or it has been used. */
	private void countStops(Step step)
	{
		if (step == null || step.getStops().size() < 2 || step.getDoneWhen() == null) { return; }
		final List<DoneWhen.Var> kept = step.getDoneWhen().getVars();
		int done = 0;
		while (done < kept.size() && reached(kept.get(done))) { done++; }
		step.setStopsDone(kept.isEmpty() ? doneProgress.getDone() : done);
	}

	/** Tick the current step once it has been seen to happen: arrived, talked, killed, made. */
	private void syncDone()
	{
		if (!progressReady || guide == null || client.getGameState() != GameState.LOGGED_IN) { return; }
		final Step current = progress.firstIncompleteStep(guide);
		// Watched without the ticking as well: it knows which of a step's places have been used.
		doneProgress.watch(current);
		final ItemContainer inventory = client.getItemContainer(InventoryID.INV);
		if (current == null || current.getDoneWhen() == null || inventory == null) { return; }
		final Map<Integer, Integer> worn = new HashMap<>();
		tally(worn, client.getItemContainer(InventoryID.WORN));
		final Map<Integer, Integer> held = new HashMap<>(worn);
		tally(held, inventory);
		if (doneProgress.observe(playerAt, dialogueHighlighter.talking(), inHouse, unnoted(held), worn,
			this::experience, this::reached, around)
			&& config.autoTickDone() && questsFinished(current))
		{
			progress.setComplete(current.getId(), true);
			saveProgress();
			selectCurrentStep();
		}
	}

	private final DoneProgress.Around around = new DoneProgress.Around()
	{
		@Override
		public Map<Integer, Integer> banked()
		{
			final ItemContainer bank = client.getItemContainer(InventoryID.BANK);
			if (bank == null) { return null; }
			final Map<Integer, Integer> held = new HashMap<>();
			tally(held, bank);
			return held;
		}

		@Override
		public Map<Integer, Integer> bag()
		{
			final Map<Integer, Integer> held = new HashMap<>();
			tally(held, client.getItemContainer(InventoryID.INV));
			return unnoted(held);
		}

		@Override
		public int freeSlots()
		{
			final ItemContainer inventory = client.getItemContainer(InventoryID.INV);
			return inventory == null ? 28 : 28 - inventory.count();
		}

		@Override
		public Map<Integer, Integer> bought(Step step, Map<Integer, Integer> held, boolean inBank)
		{
			return buyProgress.counted(step, held, inBank);
		}

		@Override
		public boolean shopping()
		{
			final Widget shop = client.getWidget(InterfaceID.Shopmain.ITEMS);
			return shop != null && !shop.isHidden();
		}

		@Override
		public boolean banking() { return isOpen(net.runelite.api.gameval.InterfaceID.Bankmain.ITEMS); }

		@Override
		public boolean sees(DoneWhen.Room room)
		{
			// Walks the whole scene, so not every tick.
			return inHouse && client.getTickCount() % 3 == 0 && houseRooms.has(room);
		}

		@Override
		public int boosted(String skill)
		{
			final Skill which = Skill.valueOf(skill);
			return client.getBoostedSkillLevel(which) - client.getRealSkillLevel(which);
		}
	};

	/** Where in the world a menu choice points, or null for an item or a button. */
	private WorldPoint clickedWhere(MenuOptionClicked event)
	{
		final NPC npc = event.getMenuEntry().getNpc();
		if (npc != null) { return RealPoint.of(client, npc); }
		final String action = event.getMenuAction().name();
		if (!action.startsWith("GAME_OBJECT_") && !action.equals("WIDGET_TARGET_ON_GAME_OBJECT")
			&& !action.startsWith("GROUND_ITEM_")) { return null; }
		final WorldView view = client.getTopLevelWorldView();
		return view == null ? null : RealPoint.of(client,
			WorldPoint.fromScene(view, event.getParam0(), event.getParam1(), view.getPlane()));
	}

	private int experience(String skill)
	{
		return client.getSkillExperience(Skill.valueOf(skill.toUpperCase(java.util.Locale.ROOT)));
	}

	private boolean reached(DoneWhen.Var var)
	{
		return var.reached(var.isVarbit() ? client.getVarbitValue(var.getId()) : client.getVarpValue(var.getId()));
	}

	@Subscribe
	public void onHitsplatApplied(HitsplatApplied event)
	{
		if (event.getHitsplat().isMine() && event.getActor() instanceof NPC)
		{
			hit.add(((NPC) event.getActor()).getIndex());
		}
	}

	@Subscribe
	public void onActorDeath(ActorDeath event)
	{
		if (event.getActor() instanceof NPC && hit.remove(((NPC) event.getActor()).getIndex()))
		{
			doneProgress.killed(event.getActor().getName());
		}
	}

	/** Tick the current step once what is carried, and what no longer is, proves it done. */
	private void syncItemGoal()
	{
		if (!progressReady || guide == null || client.getGameState() != GameState.LOGGED_IN) { return; }
		final Step current = progress.firstIncompleteStep(guide);
		final ItemContainer inventory = client.getItemContainer(InventoryID.INV);
		if (current == null || current.getItemGoal() == null || inventory == null)
		{
			itemGoalProgress.clear();
			return;
		}
		final Map<Integer, Integer> held = new HashMap<>();
		tally(held, inventory);
		final boolean nothingCarried = held.isEmpty();
		tally(held, client.getItemContainer(InventoryID.WORN));
		if (itemGoalProgress.observe(current, unnoted(held),
			buyProgress.counted(current, unnoted(held), false), nothingCarried, atBank())
			&& config.autoTickAcquired() && questsFinished(current) && isDressed(current))
		{
			progress.setComplete(current.getId(), true);
			saveProgress();
			selectCurrentStep();
		}
	}

	/** Whether nothing the list has for wearing is still in the bag. Something left in the bank holds nobody up. */
	private boolean isDressed(Step step)
	{
		return step.getPutOn().isEmpty() || bankHelper.getStep() == step && bankHelper.getPutOn() == null;
	}

	/** Tick a trip to the bank whose whole list was taken out, once the bank is shut. */
	private void syncBankTrip()
	{
		final Step step = bankHelper.getStep();
		if (step == null || !config.autoTickAcquired() || !bankHelper.isTripDone() || !isDressed(step)
			|| !(step.isWithdraw() || step.isBanking())
			|| step.getItemGoal() != null || step.getCompletion() != null || step.isQuestStep()
			|| step != progress.firstIncompleteStep(guide))
		{
			return;
		}
		progress.setComplete(step.getId(), true);
		saveProgress();
		selectCurrentStep();
	}

	/** Point at the setup part to do now, and tick the step when none is left. */
	private void syncSetup()
	{
		// The step the helper read, not the current one: the panel can select
		// another between the two, and it would be ticked on the wrong answer.
		final Step step = bankHelper.getStep();
		if (step == null || step != currentStep || step.getSetup().isEmpty())
		{
			return;
		}
		final SetupPart part = bankHelper.getPart();
		if (part != step.getSetupNow())
		{
			step.setSetupNow(part);
			// The next part can be about somebody else, somewhere else.
			groundItems.setStep(step, lastInstruction);
			worldMapMarker.setStep(step, lastInstruction);
			sceneTracker.setStep(step, labelFor(step), lastInstruction);
			pathTracker.clear();
			approachTracker.clear();
			bankTracker.clear();
		}
		final List<String> remembered = setupProgress.takeChanges();
		final String account = progressProfile;
		if (remembered != null && account != null && account.equals(configManager.getRSProfileKey()))
		{
			configManager.setConfiguration(B0atyGuideConfig.GROUP, account, SETUP_KEY,
				String.join(",", remembered));
		}
		if (part == null && config.autoTickSetup() && step == progress.firstIncompleteStep(guide))
		{
			progress.setComplete(step.getId(), true);
			saveProgress();
			selectCurrentStep();
		}
	}

	private Map<Integer, Integer> unnoted(Map<Integer, Integer> held)
	{
		final Map<Integer, Integer> items = new HashMap<>();
		for (Map.Entry<Integer, Integer> entry : held.entrySet())
		{
			final ItemComposition item = client.getItemDefinition(entry.getKey());
			final int id = item.getNote() == -1 ? entry.getKey() : item.getLinkedNoteId();
			items.merge(id, entry.getValue(), (a, b) -> (int) Math.min(Integer.MAX_VALUE, (long) a + b));
		}
		return items;
	}

	private boolean atBank()
	{
		return isOpen(net.runelite.api.gameval.InterfaceID.Bankmain.ITEMS)
			|| isOpen(net.runelite.api.gameval.InterfaceID.BankDepositbox.INVENTORY);
	}

	private boolean isOpen(int component)
	{
		final Widget widget = client.getWidget(component);
		return widget != null && !widget.isHidden();
	}

	/** Recipe completion watches changes, never products already owned on selection. */
	private void syncInventoryAction()
	{
		if (!progressReady || guide == null || client.getGameState() != GameState.LOGGED_IN) { return; }
		final Step current = currentStep;
		if (current == null || current.getInventoryAction() == null
			|| !current.getInventoryAction().isRecipe()) { actionProgress.clear(); return; }
		final ItemContainer inventory = client.getItemContainer(InventoryID.INV);
		if (inventory == null) { actionProgress.clear(); return; }
		final Map<Integer, Integer> held = new HashMap<>();
		tally(held, inventory);
		final Widget bank = client.getWidget(net.runelite.api.gameval.InterfaceID.Bankmain.ITEMS);
		final boolean completed = actionProgress.observe(current, held, bank != null && !bank.isHidden());
		if (completed && config.autoTickInventoryActions()
			&& current == progress.firstIncompleteStep(guide))
		{
			progress.setComplete(current.getId(), true);
			saveProgress();
			selectCurrentStep();
		}
	}

	/** Add a container's contents to the running count, worn equipment included. */
	private static void tally(Map<Integer, Integer> into, ItemContainer container)
	{
		if (container == null)
		{
			return;
		}
		for (Item item : container.getItems())
		{
			if (item != null && item.getId() >= 0)
			{
				// Not "> 0". An empty slot is -1; zero is Dwarf remains, the
				// first item in the game, and excluding it meant nobody could
				// ever be holding one. Quest Helper's Dwarf Cannon branches on
				// exactly that item, so the guide kept saying "get the dwarf
				// remains at the top of the tower" to a player carrying them.
				into.merge(item.getId(), Math.max(1, item.getQuantity()),
					(a, b) -> (int) Math.min(Integer.MAX_VALUE, (long) a + b));
			}
		}
	}

	/**
	 * A line of NPC dialogue, for Quest Helper's DialogRequirement. Matched the
	 * way it matches: DIALOG messages only, on sanitised text, "Speaker|words".
	 */
	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (event.getType() == ChatMessageType.GAMEMESSAGE || event.getType() == ChatMessageType.SPAM
			|| event.getType() == ChatMessageType.ENGINE || event.getType() == ChatMessageType.MESBOX)
		{
			observations.message(Text.sanitize(event.getMessage()), playerAt);
		}
		if (event.getType() != ChatMessageType.DIALOG)
		{
			return;
		}
		final String name = client.getLocalPlayer() == null ? null : client.getLocalPlayer().getName();
		observations.dialog(Text.sanitize(event.getMessage()), name);
		doneProgress.heard(Text.sanitize(event.getMessage()));
		if (currentStep != null)
		{
			setupProgress.heard(currentStep, Text.sanitize(event.getMessage()));
		}
	}

	/**
	 * A dialogue that must still be on screen stops counting once it is not.
	 * Checked at the end of the tick, as Quest Helper does, so a box replaced by
	 * the next line of the same conversation is not mistaken for it closing.
	 */
	@Subscribe
	public void onWidgetLoaded(WidgetLoaded event)
	{
		if (event.getGroupId() == InterfaceID.XPREWARD)
		{
			lamps.opened(currentStep, client.getTickCount(), id -> client.getItemDefinition(id).getName());
		}
	}

	@Subscribe
	public void onWidgetClosed(WidgetClosed event)
	{
		final int group = event.getGroupId();
		// Without an unload it only moves to another screen layout.
		if (group == InterfaceID.XPREWARD && event.isUnload()) { lamps.clear(); }
		if (group != InterfaceID.CHAT_LEFT && group != InterfaceID.CHAT_RIGHT
			&& group != InterfaceID.OBJECTBOX)
		{
			return;
		}
		clientThread.invokeAtTickEnd(() ->
		{
			final Widget modal = client.getWidget(InterfaceID.Chatbox.CHATMODAL);
			if (modal == null || modal.isHidden())
			{
				observations.dialogueClosed();
			}
		});
	}

	/** A level went up, which is the only thing that can finish a skill step. */
	@Subscribe
	public void onStatChanged(StatChanged event)
	{
		levelsChanged = true;
		questCheckPending = true;
	}

	/**
	 * Diary bits, skill targets and quest vars all flip the moment the work is
	 * done, so waiting for the next login would leave a finished step un-ticked.
	 *
	 * <p>Quest completion is the exception: it is deferred to the next game tick
	 * because this runs inside a client script, where Quest.getState is not
	 * allowed.
	 */
	@Subscribe
	public void onVarbitChanged(VarbitChanged event)
	{
		// Batch the guide-wide completion sweeps on GameTick. A burst of
		// var updates otherwise scans every step repeatedly on the client thread.
		// Most doors replace their scene object when opened, but an impostor can
		// also change its actions in place when a varbit flips. The route's cached
		// Open/Slash scan is rebuilt only if a tracked definition actually changes.
		pathTracker.onVariablesChanged();
		sceneTracker.onVariablesChanged();
		questCheckPending = true;
	}

	/** Resolve explicit guide-bank searches after Bank Tags' default-priority filter. */
	@Subscribe(priority = -1)
	public void onScriptCallbackEvent(net.runelite.api.events.ScriptCallbackEvent event)
	{
		if (!"bankSearchFilter".equals(event.getEventName()) || !config.registerBankTags())
		{
			return;
		}
		bankTags.filterSearch(client.getIntStack(), client.getIntStackSize(),
			client.getObjectStack(), client.getObjectStackSize());
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		sceneTracker.onNpcSpawned(event);
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		sceneTracker.onNpcDespawned(event);
		hit.remove(event.getNpc().getIndex());
	}

	/**
	 * One object appeared or went away somewhere in the loaded scene.
	 *
	 * <p>Each tracker is shown the object and decides for itself whether it
	 * matters. This used to throw away every tracker's answer for any object at
	 * all, so the next tick rebuilt the door masks from every tile and walked the
	 * whole scene three more times, on the game thread. Where something is lit,
	 * chopped or mined every tick -- the Grand Exchange, Edgeville, the north of
	 * Varrock -- that was every tick, and it showed as the camera stuttering.
	 *
	 * <p>A loading screen still discards everything, in onGameStateChanged.
	 */
	private void onSceneObject(TileObject object, boolean spawned)
	{
		pathTracker.onSceneObjectChanged(object);
		sceneTracker.onSceneObjectChanged(object, spawned);
		approachTracker.onSceneObjectChanged(object);
		bankTracker.onSceneObjectChanged(object);
	}

	@Subscribe
	public void onGameObjectSpawned(GameObjectSpawned event)
	{
		inHouse |= event.getGameObject().getId() == ObjectID.POH_EXIT_PORTAL;
		onSceneObject(event.getGameObject(), true);
	}

	/**
	 * Remember which of several identical objects the player has already tried.
	 *
	 * <p>So "search the roots until you find the Daconia stone" stops outlining
	 * a root once it has been searched, and what stays lit is what is left.
	 *
	 * <p>Matched by position among the objects already being outlined, rather
	 * than by object id: the id is the same for every root, and the tile is what
	 * tells them apart. Only object menu actions count -- walking onto the tile
	 * is not searching it -- and only while several are outlined, which is what
	 * keeps a lone dig spot or a lone gate out of this entirely.
	 */
	@Subscribe
	public void onMenuOptionClicked(MenuOptionClicked event)
	{
		final Widget clicked = event.getWidget();
		if (clicked != null && clicked.getId() == InterfaceID.Bankmain.ITEMS
			&& bankHelper.isTooMany(event.getMenuOption(), clicked.getItemId(), clicked.getItemQuantity()))
		{
			event.consume();
			return;
		}
		if (clicked != null && clicked.getId() == InterfaceID.Bankmain.ITEMS)
		{
			amountBox.clicked(event.getMenuOption(), clicked.getItemId(), clicked.getItemQuantity());
		}
		else if (clicked != null && clicked.getId() == InterfaceID.Shopmain.ITEMS)
		{
			shopOverlay.buying(Text.removeTags(event.getMenuOption()), clicked.getItemId());
		}
		if (event.isItemOp()) { lamps.clicked(event.getItemId(), client.getTickCount()); }
		if (event.getMenuAction() != null)
		{
			doneProgress.clicked(event.getMenuOption(), Planner.withoutNote(Text.removeTags(event.getMenuTarget())), clickedWhere(event));
		}
		if (event.getMenuAction() == null
			|| !event.getMenuAction().name().startsWith("GAME_OBJECT_"))
		{
			return;
		}

		final List<TileObject> outlined = sceneTracker.getObjects();
		if (outlined.size() < 2)
		{
			return;
		}

		for (TileObject object : outlined)
		{
			final LocalPoint at = object.getLocalLocation();
			if (at != null && at.getSceneX() == event.getParam0()
				&& at.getSceneY() == event.getParam1())
			{
				searchedObjects.searched(object.getWorldLocation());
				return;
			}
		}
	}

	@Subscribe
	public void onGameObjectDespawned(GameObjectDespawned event)
	{
		onSceneObject(event.getGameObject(), false);
	}

	@Subscribe
	public void onWallObjectSpawned(WallObjectSpawned event)
	{
		onSceneObject(event.getWallObject(), true);
	}

	@Subscribe
	public void onWallObjectDespawned(WallObjectDespawned event)
	{
		onSceneObject(event.getWallObject(), false);
	}

	@Subscribe
	public void onGroundObjectSpawned(GroundObjectSpawned event)
	{
		onSceneObject(event.getGroundObject(), true);
	}

	@Subscribe
	public void onGroundObjectDespawned(GroundObjectDespawned event)
	{
		onSceneObject(event.getGroundObject(), false);
	}

	@Subscribe
	public void onDecorativeObjectSpawned(DecorativeObjectSpawned event)
	{
		onSceneObject(event.getDecorativeObject(), true);
	}

	@Subscribe
	public void onDecorativeObjectDespawned(DecorativeObjectDespawned event)
	{
		onSceneObject(event.getDecorativeObject(), false);
	}

	/**
	 * Drops everything the trackers hold between sessions.
	 *
	 * <p>Each one caches references into the loaded scene -- NPCs, TileObjects,
	 * decoded images, quest baselines -- and a player can toggle the plugin off
	 * and on without the client restarting. Anything not released here is held
	 * for the rest of the session.
	 */
	private void releaseTrackers()
	{
		automaticRoutes.reset();
		final PluginMessage ownColours = routeColour.restore(ownRouteColours());
		if (ownColours != null) { eventBus.post(ownColours); }
		clientThread.invokeLater(questGuide::close);
		sceneTracker.setQuiet(false);
		doneProgress.clear();
		rewardWatch.clear();
		bankTags.clear();
		// It may have to give the open bank its own view back.
		clientThread.invokeLater(bankHelper::shutDown);
		clientThread.invokeLater(amountBox::clear);
		withdrawTracker.clear();
		withdrawOverlay.clear();
		pathTracker.clear();
		approachTracker.clear();
		bankTracker.clear();
		questProgress.clear();
		actionProgress.clear();
		itemGoalProgress.clear();
		sectionImages.clear();
		worldMapMarker.clear();
		sceneTracker.clear();
		groundItems.clear();
		setupReminder.clear();
		dialogueHighlighter.clear();
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!B0atyGuideConfig.GROUP.equals(event.getGroup()))
		{
			return;
		}
		// Saving ticks emits ConfigChanged twice. They are persistence events,
		// not navigation: selecting the earliest unchecked step here pulled a
		// player browsing later banks back up the sidebar on every save.
		if (PROGRESS_KEY.equals(event.getKey()) || MANUAL_KEY.equals(event.getKey())
			|| "legacyProgressAccount".equals(event.getKey())
			|| CurrentStepOverlay.PUT_KEY.equals(event.getKey())
			|| Planner.BANK_KEY.equals(event.getKey()) || Planner.TIME_KEY.equals(event.getKey()))
		{
			return;
		}
		if ("highlightColor".equals(event.getKey()))
		{
			clientThread.invokeLater(routeColour::changed);
		}
		if ("alwaysUseShortestPath".equals(event.getKey()))
		{
			clientThread.invokeLater(automaticRoutes::reset);
		}
		if ("registerBankTags".equals(event.getKey()))
		{
			if (config.registerBankTags())
			{
				bankTags.register(guide);
			}
			else
			{
				bankTags.clear();
			}
		}
		questCheckPending = true;
		levelsChanged = true;
		if ("showWorldMapPoint".equals(event.getKey()) || "highlightColor".equals(event.getKey()))
		{
			final Guide selectedGuide = guide;
			clientThread.invokeLater(() ->
			{
				if (guide != null && guide == selectedGuide && progressReady)
				{
					worldMapMarker.setStep(currentStep, lastInstruction);
				}
			});
		}
		if (panel != null)
		{
			panel.refresh(currentStep);
		}
	}
}
