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
package com.b0atyguide.ui;

import com.b0atyguide.data.Episode;
import com.b0atyguide.data.Guide;
import com.b0atyguide.data.Section;
import com.b0atyguide.data.Step;
import com.b0atyguide.look.Look;
import com.b0atyguide.plan.FindPlace;
import com.b0atyguide.plan.ItemPlan;
import com.b0atyguide.plan.Leftovers;
import com.b0atyguide.progress.Progress;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Cursor;
import java.awt.Component;
import java.awt.Point;
import java.awt.Rectangle;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import java.awt.event.ComponentAdapter;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.ComponentEvent;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.util.LinkBrowser;
import net.runelite.client.ui.PluginPanel;

/**
 * The side panel: where you are, a search box, and every bank as a stretch of
 * route that folds open into its steps.
 *
 * <p>All 236 sections are built, because a header is three components and
 * hiding the tail behind "176 more banks" made the guide unusable past bank 54.
 * The expensive part is the ~2,900 step rows, and those are built per section on
 * first expand.
 */
@Slf4j
public class GuidePanel extends PluginPanel
{
	/**
	 * Typing rebuilds the whole list, so filtering waits for a pause rather than
	 * running per keystroke. 250ms is below the threshold where the box feels
	 * unresponsive and well above a fast typist's inter-key gap.
	 */
	private static final int SEARCH_DEBOUNCE_MS = 250;

	private static final int FOOTER_SIZE = 12;
	private static final LineIcon PICK = new LineIcon(LineIcon.Kind.DOWN, 14, Look.ICE);
	private static final LineIcon PICKING = new LineIcon(LineIcon.Kind.UP, 14, Look.ICE);

	/** Below this, a search narrows nothing and only costs a rebuild. */
	private static final int MIN_SEARCH_LENGTH = 2;

	private final JPanel listPanel = new ScrollableColumn();
	private final JTextField searchField = new JTextField();
	/** The bank you are in, which opens the list of all of them. */
	private final Slab where = new Slab(new BorderLayout(8, 0), null);
	private final JLabel bankLabel = new JLabel();
	private final JLabel stepLabel = new JLabel();
	private final JLabel countLabel = new JLabel();
	private final JLabel percentLabel = new JLabel();
	private final SlideBar slideBar = new SlideBar();
	private final JLabel whereIcon = new JLabel(PICK);

	/** The steps, or the list of banks while one is being picked. */
	private final JPanel middle = new JPanel(new BorderLayout());
	private BankPicker picker;

	private final JLabel paceLabel = new JLabel();
	private final JLabel comingLink = GuideLinks.action("Coming up", "What the next banks want that you do not have",
		this::toggleComing);
	private final JLabel placeLink = GuideLinks.action("Find my place",
		"Works out your bank from your quests, diaries and levels", this::askPlace);
	private final JLabel leftLink = GuideLinks.action("Not needed any more", "What is in your bank that the guide and your quests are done with",
		this::toggleLeft);

	/** The pages that open instead of the steps. */
	private enum Page { COMING, LEFT, PLACE }

	private PlanView page;
	private Page shown;
	private List<Leftovers.Left> left = Collections.emptyList();
	private boolean leftKnown;
	private List<ItemPlan.Coming> coming = Collections.emptyList();
	private boolean bankKnown;
	private int banksAhead;
	private Runnable onFindPlace;
	private Consumer<Collection<Step>> onTakePlace;
	private Runnable onUndoPlace;
	private Runnable onReport;

	/**
	 * "Watch episode 4", pointing at the video the current bank appears in.
	 * Hidden until a step is current, since it has nothing to point at.
	 */
	private final JLabel episodeLink = new JLabel();
	private Runnable onShortestPath;

	/**
	 * @param find  work out where the player is, and answer with {@link #showPlace}
	 * @param take  tick these steps, and answer with {@link #showPlaceTaken}
	 * @param undo  take that back
	 * @param report copy what there is to know about this step
	 */
	public void setPlanActions(Runnable find, Consumer<Collection<Step>> take, Runnable undo, Runnable report)
	{
		onFindPlace = find;
		onTakePlace = take;
		onUndoPlace = undo;
		onReport = report;
	}

	/** What the next banks want. From any thread. */
	public void showComing(List<ItemPlan.Coming> now, boolean isBankKnown, int banks)
	{
		SwingUtilities.invokeLater(() ->
		{
			if (now.equals(coming) && isBankKnown == bankKnown && banks == banksAhead) { return; }
			coming = now;
			bankKnown = isBankKnown;
			banksAhead = banks;
			comingLink.setText(now.isEmpty() ? "Coming up" : "Coming up (" + now.size() + ")");
			if (shown == Page.COMING) { openComing(); }
		});
	}

	/** What can be cleared out of the bank, or null while that is switched off. From any thread. */
	public void showLeftovers(List<Leftovers.Left> now, boolean isBankKnown)
	{
		SwingUtilities.invokeLater(() ->
		{
			leftLink.setVisible(now != null);
			if (now == null)
			{
				if (shown == Page.LEFT) { closePage(); }
				return;
			}
			if (now.equals(left) && isBankKnown == leftKnown) { return; }
			left = now;
			leftKnown = isBankKnown;
			leftLink.setText(now.isEmpty() ? "Not needed any more" : "Not needed any more (" + now.size() + ")");
			if (shown == Page.LEFT) { openLeft(); }
		});
	}

	private void toggleLeft()
	{
		if (shown == Page.LEFT) { closePage(); }
		else { openLeft(); }
	}

	private void openLeft()
	{
		if (guide == null) { return; }
		final PlanView view = new PlanView("Not needed any more", fontSize.getAsInt(), this::closePage);
		if (!leftKnown) { view.line("Open your bank once, so the plugin knows what is in it.", true); }
		else if (left.isEmpty()) { view.line("Nothing in your bank that I can be sure of.", false); }
		else
		{
			view.line("No later step uses these, and the quests they were for are done. In the bank they say \"Done\", and a search for"
				+ " \"not needed\" shows only them.", true);
		}
		for (boolean quest : new boolean[]{true, false})
		{
			// Three parts of a map are three items with one name.
			final Set<String> lines = new LinkedHashSet<>();
			for (Leftovers.Left one : left)
			{
				if (one.isQuest() == quest) { lines.add(one.getName() + ": " + one.getWhy() + "."); }
			}
			if (!lines.isEmpty()) { view.heading(quest ? "Quest items" : "Other leftovers"); }
			lines.forEach(line -> view.line(line, false));
		}
		open(view, Page.LEFT);
	}

	/** How long this bank has taken; empty to say nothing. From any thread. */
	public void showPace(String text, String more)
	{
		SwingUtilities.invokeLater(() ->
		{
			paceLabel.setText(text);
			paceLabel.setToolTipText(more.isEmpty() ? null : more);
			paceLabel.setVisible(!text.isEmpty());
		});
	}

	private void toggleComing()
	{
		if (shown == Page.COMING) { closePage(); }
		else { openComing(); }
	}

	private void openComing()
	{
		if (guide == null) { return; }
		final PlanView view = new PlanView("Coming up", fontSize.getAsInt(), this::closePage);
		if (!bankKnown) { view.line("Open your bank once, so the items in it can be counted. Until then this is only levels.", true); }
		if (coming.isEmpty())
		{
			view.line("Nothing missing that I can see for the next " + (banksAhead == 1 ? "bank." : banksAhead + " banks."), false);
		}
		String place = null;
		for (ItemPlan.Coming one : coming)
		{
			if (!one.getPlace().equals(place)) { view.heading(one.getPlace()); }
			place = one.getPlace();
			view.line(one.getText(), false);
		}
		open(view, Page.COMING);
	}

	private void askPlace()
	{
		if (shown == Page.PLACE) { closePage(); return; }
		if (guide == null) { return; }
		final PlanView view = placePage();
		view.line("Looking at your quests, diaries and levels.", true);
		open(view, Page.PLACE);
		if (onFindPlace != null) { onFindPlace.run(); }
	}

	private PlanView placePage() { return new PlanView("Find my place", fontSize.getAsInt(), this::closePage); }

	/** A sentence instead of a place, as when nobody is logged in. */
	public void showPlaceProblem(String message)
	{
		SwingUtilities.invokeLater(() ->
		{
			if (guide == null || shown != Page.PLACE) { return; }
			final PlanView view = placePage();
			view.line(message, false);
			open(view, Page.PLACE);
		});
	}

	/** Nothing is ticked before the player says so. */
	public void showPlace(FindPlace.Place place)
	{
		SwingUtilities.invokeLater(() ->
		{
			if (guide == null || shown != Page.PLACE) { return; }
			final String label = place.getSection().getDisplayLabel();
			final PlanView view = placePage();
			view.line("You look to be around " + label + ".", false);
			view.line(place.getDone() + " quests, diary tasks and levels up to there are done.", true);
			// What the player ticked themselves is not asked about again.
			final List<Step> skipped = new ArrayList<>(place.getSkipped());
			skipped.removeIf(step -> progress.isComplete(step.getId()));
			view.button("Start at " + label, true, "Ticks every step before it", () -> take(place.getBefore()));
			if (!skipped.isEmpty())
			{
				final List<Step> rest = new ArrayList<>(place.getBefore());
				rest.removeAll(skipped);
				view.button("Do the missed ones first", false, "Ticks every step before it but the ones below", () -> take(rest));
				view.heading("Not done yet from before it");
				for (Step step : skipped) { view.line(step.getText(), true); }
			}
			open(view, Page.PLACE);
		});
	}

	private void take(Collection<Step> steps)
	{
		if (onTakePlace != null) { onTakePlace.accept(steps); }
	}

	public void showPlaceTaken(int ticked)
	{
		SwingUtilities.invokeLater(() ->
		{
			if (guide == null) { return; }
			final PlanView view = placePage();
			view.line("Ticked " + ticked + (ticked == 1 ? " step." : " steps."), false);
			view.button("Undo", false, "Unticks them again", () ->
			{
				closePage();
				if (onUndoPlace != null) { onUndoPlace.run(); }
			});
			open(view, Page.PLACE);
		});
	}

	private void open(PlanView view, Page kind)
	{
		closePicker();
		// The list renews itself while it is being read.
		final int place = shown == kind ? page.getPlace() : 0;
		page = view;
		shown = kind;
		showInMiddle(view);
		view.setPlace(place);
	}

	private void closePage()
	{
		if (page == null) { return; }
		page = null;
		shown = null;
		showInMiddle(scrollPane);
	}

	public void setShortestPathAction(Runnable action)
	{
		onShortestPath = action;
	}

	/** Said under the step's own buttons, where the player just pressed. */
	public void showRouteStatus(String message)
	{
		SwingUtilities.invokeLater(() ->
		{
			final StepRow row = rowOf(currentStep);
			if (row != null) { row.setStatus(message); }
		});
	}

	/**
	 * "Guide updated 31 Aug 2026". The guide ships with the plugin, so this is
	 * the one honest signal of how current the content is.
	 */
	private final JLabel updatedLabel = new JLabel();

	private static final DateTimeFormatter REVISION_FORMAT =
		DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);

	private static final String WIKI_URL =
		"https://oldschool.runescape.wiki/w/Guide:B0aty_HCIM_Guide_V3";

	private final JScrollPane scrollPane;
	private final JLabel emptyLabel = new JLabel("Nothing matches that search");

	private Guide guide;
	private Progress progress;
	private BiConsumer<Step, Boolean> onToggle;
	private Consumer<Step> onSelect;
	private BiConsumer<Section, Boolean> onSectionToggle;
	private IntSupplier fontSize;
	private BooleanSupplier collapseCompleted;
	private Step currentStep;

	/** The video behind {@link #episodeLink}; null when there is none. */
	private String episodeUrl;
	private String currentSectionId;
	private String filter = "";

	private final List<SectionPanel> sectionPanels = new ArrayList<>();

	/** Null in the layout tests, which have no injector. */
	private SectionImages images;
	private BooleanSupplier showImages;
	private BooleanSupplier showFeatures;
	private Consumer<Boolean> onFeaturesDismissed;
	private final Timer searchTimer;

	public GuidePanel()
	{
		super(false);
		setLayout(new BorderLayout());
		setBorder(BorderFactory.createEmptyBorder(8, 8, 6, 4));
		setBackground(Look.NIGHT);

		searchTimer = new Timer(SEARCH_DEBOUNCE_MS, e -> applyFilter());
		searchTimer.setRepeats(false);

		add(buildHeader(), BorderLayout.NORTH);
		add(buildFooter(), BorderLayout.SOUTH);

		listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
		listPanel.setBackground(Look.NIGHT);

		// The scroll pane's view has to be the Scrollable one, or
		// getScrollableTracksViewportWidth() is never consulted and the viewport
		// sizes the content to its preferred width instead -- which is exactly
		// what pushed rows past the sidebar and clipped them.
		final ScrollableColumn wrapper = new ScrollableColumn();
		wrapper.setLayout(new BorderLayout());
		wrapper.setBackground(Look.NIGHT);
		wrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
		wrapper.add(listPanel, BorderLayout.NORTH);

		scrollPane = new JScrollPane(
			wrapper,
			ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS,
			ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scrollPane.setBorder(BorderFactory.createEmptyBorder());
		scrollPane.getViewport().setBackground(Look.NIGHT);
		scrollPane.getVerticalScrollBar().setUnitIncrement(16);
		ScrollableColumn.slim(scrollPane);

		// Step text wraps, so every row's height is derived from the width it
		// is given. Rows are built the first time a bank is expanded, and on a
		// fresh client that happens before the sidebar has been laid out --
		// they size themselves against a width of zero and come out jumbled
		// until something forces a second pass, which is why collapsing and
		// re-expanding "fixed" it.
		//
		// Re-laying out the built rows whenever the viewport width changes
		// catches that first real width, and the drag-to-resize case with it.
		scrollPane.getViewport().addComponentListener(new ComponentAdapter()
		{
			private int lastWidth = -1;

			@Override
			public void componentResized(ComponentEvent event)
			{
				final int width = scrollPane.getViewport().getWidth();
				if (width == lastWidth || width <= 0)
				{
					return;
				}
				lastWidth = width;
				for (SectionPanel panel : sectionPanels)
				{
					panel.onWidthChanged();
				}
			}
		});

		emptyLabel.setForeground(Look.MIST);
		emptyLabel.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 4));
		middle.setOpaque(false);
		middle.add(scrollPane, BorderLayout.CENTER);
		add(middle, BorderLayout.CENTER);
	}

	/**
	 * A link out to the guide this plugin renders.
	 *
	 * <p>The panel shows step text and screenshots, not the wiki's own tables,
	 * notes and talk page -- and the guide is edited constantly, so the source
	 * is worth one obvious click rather than a search.
	 */
	private JLabel buildWikiLink()
	{
		return GuideLinks.link("Wiki guide", WIKI_URL, WIKI_URL);
	}

	/**
	 * Point the episode link at the video covering the current bank.
	 *
	 * <p>The guide is a series of videos as much as a list of steps, and a
	 * player stuck on a bank often wants to watch that part rather than read it
	 * again -- which is why the episodes are worth keeping rather than being
	 * dropdown decoration.
	 */
	private void updateEpisodeLink(Step current)
	{
		final Section section = progress == null ? null : progress.sectionOf(guide, current);
		final Episode episode = guide == null ? null : guide.episodeFor(section);
		final String videoId = episode == null || episode.getVideoIds().isEmpty()
			? null
			: episode.getVideoIds().get(0);

		if (videoId == null)
		{
			episodeUrl = null;
			episodeLink.setVisible(false);
			return;
		}

		final String url = GuideLinks.youTubeUrl(videoId);
		if (!GuideLinks.isAllowed(url))
		{
			episodeUrl = null;
			episodeLink.setVisible(false);
			return;
		}

		episodeUrl = url;
		episodeLink.setText("Watch episode " + episode.getOrdinal());
		episodeLink.setToolTipText(episode.getTitle());
		episodeLink.setVisible(true);
	}

	/**
	 * Say when the wiki page this was built from was last edited.
	 *
	 * <p>The date of the revision, not of the build. Updates are manual, so a
	 * player deserves to know whether they are reading last week's guide or
	 * last quarter's, and the build date would claim freshness the content
	 * does not have.
	 */
	private void updateRevisionLabel()
	{
		final String iso = guide == null ? null : guide.getSourceRevisionAt();
		if (iso == null || iso.isEmpty())
		{
			updatedLabel.setVisible(false);
			return;
		}
		try
		{
			final LocalDate date = Instant.parse(iso).atZone(ZoneId.systemDefault())
				.toLocalDate();
			updatedLabel.setText("Guide updated " + REVISION_FORMAT.format(date));
			updatedLabel.setToolTipText("Revision " + guide.getSourceRevid()
				+ ", built into this version of the plugin");
			updatedLabel.setVisible(true);
		}
		catch (DateTimeParseException e)
		{
			// A date we cannot read is worse than none: it would be a wrong
			// claim about how current the guide is.
			log.debug("unreadable revision date {}", iso, e);
			updatedLabel.setVisible(false);
		}
	}

	private JPanel buildHeader()
	{
		final JPanel header = new JPanel();
		header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
		header.setOpaque(false);
		header.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 4));

		configureSearchField();
		configureLabels();

		final JPanel counts = new JPanel(new BorderLayout());
		counts.setOpaque(false);
		counts.setAlignmentX(LEFT_ALIGNMENT);
		counts.add(countLabel, BorderLayout.WEST);
		counts.add(percentLabel, BorderLayout.EAST);

		header.add(buildWhere());
		header.add(Box.createVerticalStrut(4));
		header.add(slideBar);
		header.add(Box.createVerticalStrut(4));
		header.add(counts);
		header.add(paceLabel);
		header.add(Box.createVerticalStrut(10));
		header.add(searchField);
		final JPanel links = new JPanel(new BorderLayout());
		links.setOpaque(false);
		links.setAlignmentX(LEFT_ALIGNMENT);
		links.setBorder(BorderFactory.createEmptyBorder(6, 2, 0, 0));
		links.add(comingLink, BorderLayout.WEST);
		links.add(placeLink, BorderLayout.EAST);
		header.add(links);
		leftLink.setAlignmentX(LEFT_ALIGNMENT);
		leftLink.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 0));
		header.add(leftLink);
		return header;
	}

	/** The bank and the step in it, which is also the button for going somewhere else. */
	private JPanel buildWhere()
	{
		where.setAlignmentX(LEFT_ALIGNMENT);
		where.setBorder(BorderFactory.createEmptyBorder(2, 6, 4, 6));
		where.setCursor(new Cursor(Cursor.HAND_CURSOR));
		where.setToolTipText("Pick a bank to look at");
		final JPanel words = new JPanel();
		words.setLayout(new BoxLayout(words, BoxLayout.Y_AXIS));
		words.setOpaque(false);
		words.add(bankLabel);
		words.add(stepLabel);
		where.add(words, BorderLayout.CENTER);
		where.add(whereIcon, BorderLayout.EAST);
		where.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mousePressed(MouseEvent e)
			{
				if (picker != null) { closePicker(); }
				else { openPicker(); }
			}

			@Override
			public void mouseEntered(MouseEvent e) { where.setFill(Look.FLOE); }

			@Override
			public void mouseExited(MouseEvent e) { where.setFill(null); }
		});
		return where;
	}

	/** Links and credits: wanted now and then, so out of the way of the route. */
	private JPanel buildFooter()
	{
		final JPanel footer = new JPanel();
		footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
		footer.setOpaque(false);
		footer.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createMatteBorder(1, 0, 0, 0, Look.LINE),
			BorderFactory.createEmptyBorder(6, 2, 0, 4)));
		final JPanel links = new JPanel(new BorderLayout());
		links.setOpaque(false);
		links.setAlignmentX(LEFT_ALIGNMENT);
		final JLabel wiki = buildWikiLink();
		wiki.setFont(Look.font(FOOTER_SIZE));
		episodeLink.setFont(Look.font(FOOTER_SIZE));
		links.add(wiki, BorderLayout.WEST);
		links.add(episodeLink, BorderLayout.EAST);
		footer.add(links);
		footer.add(updatedLabel);
		footer.add(creditLabel("This version by Dev Pingu"));
		footer.add(creditLabel("Original plugin by Previn"));
		return footer;
	}

	private static JLabel creditLabel(String text)
	{
		final JLabel label = new JLabel(text);
		label.setForeground(Look.MIST);
		label.setFont(Look.font(FOOTER_SIZE));
		label.setAlignmentX(LEFT_ALIGNMENT);
		return label;
	}

	private void configureSearchField()
	{
		searchField.setToolTipText("Filter banks and steps");
		searchField.putClientProperty("JTextField.placeholderText", "Search banks and steps");
		searchField.putClientProperty("JTextField.leadingIcon", new LineIcon(LineIcon.Kind.SEARCH, 12, Look.MIST));
		searchField.putClientProperty("JTextField.showClearButton", true);
		searchField.putClientProperty("FlatLaf.style", "arc: 12; background: #17222D; foreground: #EAF2F7; "
			+ "borderColor: #34495A; focusedBorderColor: #5CE1F0; "
			+ "placeholderForeground: #93A7B6; margin: 4,6,4,6");
		searchField.setAlignmentX(LEFT_ALIGNMENT);
		searchField.setMaximumSize(
			new Dimension(Integer.MAX_VALUE, searchField.getPreferredSize().height));

		// Debounced: filtering 2,900 steps on every keystroke is what made the
		// search feel like it was hanging.
		searchField.getDocument().addDocumentListener(new DocumentListener()
		{
			@Override
			public void insertUpdate(DocumentEvent e)
			{
				searchTimer.restart();
			}

			@Override
			public void removeUpdate(DocumentEvent e)
			{
				searchTimer.restart();
			}

			@Override
			public void changedUpdate(DocumentEvent e)
			{
				searchTimer.restart();
			}
		});
	}

	private void configureLabels()
	{
		bankLabel.setForeground(Look.SNOW);
		stepLabel.setForeground(Look.MIST);
		countLabel.setForeground(Look.MIST);
		percentLabel.setForeground(Look.ICE);
		paceLabel.setForeground(Look.MIST);
		paceLabel.setAlignmentX(LEFT_ALIGNMENT);
		paceLabel.setVisible(false);

		updatedLabel.setForeground(Look.MIST);
		updatedLabel.setFont(Look.font(FOOTER_SIZE));
		updatedLabel.setAlignmentX(LEFT_ALIGNMENT);

		episodeLink.setForeground(Look.ICE);
		episodeLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
		episodeLink.setVisible(false);
		episodeLink.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mousePressed(MouseEvent e)
			{
				if (episodeUrl != null)
				{
					LinkBrowser.browse(episodeUrl);
				}
			}

			@Override
			public void mouseEntered(MouseEvent e)
			{
				episodeLink.setForeground(Look.SNOW);
			}

			@Override
			public void mouseExited(MouseEvent e)
			{
				episodeLink.setForeground(Look.ICE);
			}
		});
	}

	public void init(
		Guide guide,
		Progress progress,
		BiConsumer<Step, Boolean> onToggle,
		Consumer<Step> onSelect,
		BiConsumer<Section, Boolean> onSectionToggle,
		IntSupplier fontSize,
		BooleanSupplier collapseCompleted,
		SectionImages images,
		BooleanSupplier showImages,
		BooleanSupplier showFeatures,
		Consumer<Boolean> onFeaturesDismissed)
	{
		this.guide = guide;
		this.progress = progress;
		this.images = images;
		this.showImages = showImages;
		this.showFeatures = showFeatures;
		this.onFeaturesDismissed = onFeaturesDismissed;
		updateRevisionLabel();
		this.onToggle = onToggle;
		this.onSelect = onSelect;
		this.onSectionToggle = onSectionToggle;
		this.fontSize = fontSize;
		this.collapseCompleted = collapseCompleted;

		applyHeaderFonts();
		buildSections();
	}

	/** Keep the controls at the top in step with the configured body size. */
	private void applyHeaderFonts()
	{
		final int size = fontSize.getAsInt();
		bankLabel.setFont(Look.bold(size + 6));
		stepLabel.setFont(Look.font(size - 1));
		countLabel.setFont(Look.font(size - 2));
		percentLabel.setFont(Look.bold(size - 2));
		paceLabel.setFont(Look.font(size - 2));
		comingLink.setFont(Look.font(size - 1));
		placeLink.setFont(Look.font(size - 1));
		leftLink.setFont(Look.font(size - 1));
		searchField.setFont(Look.font(size - 1));

		// Fixed height, so its maximum has to be recomputed whenever the font
		// changes or BoxLayout stretches it.
		searchField.setMaximumSize(
			new Dimension(Integer.MAX_VALUE, searchField.getPreferredSize().height));
	}

	/**
	 * Build all 236 sections once and add them all. Filtering then only toggles
	 * visibility, so typing never allocates a Swing component.
	 */
	private void buildSections()
	{
		listPanel.removeAll();
		sectionPanels.clear();

		// Above the banks so it scrolls away, rather than in the header where
		// it would cost height for the rest of the run.
		if (showFeatures != null && showFeatures.getAsBoolean())
		{
			listPanel.add(new FeaturesPanel(fontSize, onFeaturesDismissed, true));
		}

		for (Section section : guide.getSections())
		{
			final SectionPanel panel = new SectionPanel(
				section, progress, onToggle, onSelect, this::onHeaderClicked,
				onSectionToggle, fontSize, collapseCompleted, images, showImages);
			panel.setRouteAction(() -> { if (onShortestPath != null) { onShortestPath.run(); } });
			panel.setReportAction(() -> { if (onReport != null) { onReport.run(); } });
			sectionPanels.add(panel);
			listPanel.add(panel);
		}

		emptyLabel.setVisible(false);
		listPanel.add(emptyLabel);
		updateStatus();
	}

	/**
	 * Expand the first {@code count} banks. Exists so the layout tests can get
	 * real step rows in front of a layout pass; nothing expands on its own.
	 */
	public void expandForTest(int count)
	{
		for (int i = 0; i < Math.min(count, sectionPanels.size()); i++)
		{
			sectionPanels.get(i).setExpanded(true);
		}
	}

	/** Exposed for the layout tests; nothing else should need it. */
	public SectionPanel sectionPanelForTest(String sectionId)
	{
		for (SectionPanel panel : sectionPanels)
		{
			if (panel.getSection().getId().equals(sectionId))
			{
				return panel;
			}
		}
		return null;
	}

	/**
	 * A header click means "open this bank" normally, but during a search it
	 * means "take me there": the search is cleared so the bank appears in its
	 * real context, which a filtered list cannot show.
	 */
	private void onHeaderClicked(SectionPanel panel)
	{
		if (filter.isEmpty())
		{
			panel.toggle();
			return;
		}
		clearSearch();
		panel.setExpanded(true);
		scrollTo(panel);
	}

	/**
	 * Releases what the panel holds when the plugin is turned off.
	 *
	 * <p>The panel outlives {@code shutDown()} until Swing drops it, and a
	 * pending search would otherwise fire its debounce against a sidebar the
	 * player can no longer see. The guide and the callbacks go with it: they
	 * reach back into the plugin, and the plugin can be re-enabled without the
	 * client restarting.
	 */
	public void deinit()
	{
		searchTimer.stop();
		closePicker();
		closePage();
		setPlanActions(null, null, null, null);
		sectionPanels.clear();
		listPanel.removeAll();
		guide = null;
		progress = null;
		currentStep = null;
		setShortestPathAction(null);
		images = null;
		onToggle = null;
		onSelect = null;
		onSectionToggle = null;
		onFeaturesDismissed = null;
	}

	private void clearSearch()
	{
		searchTimer.stop();
		searchField.setText("");
		filter = "";
		refilter();
	}

	/** Exposed for the layout tests; nothing else should need it. */
	Component whereForTest() { return where; }

	private void openPicker()
	{
		if (guide == null || progress == null) { return; }
		closePage();
		picker = new BankPicker(guide, progress, progress.sectionOf(guide, currentStep),
			fontSize.getAsInt(), this::jumpTo, this::closePicker);
		whereIcon.setIcon(PICKING);
		showInMiddle(picker);
		picker.shown();
	}

	private void closePicker()
	{
		if (picker == null) { return; }
		// Before the list goes: going makes it lose the focus, which asks for this again.
		picker = null;
		whereIcon.setIcon(PICK);
		showInMiddle(scrollPane);
	}

	private void showInMiddle(Component shown)
	{
		middle.removeAll();
		middle.add(shown, BorderLayout.CENTER);
		middle.validate();
		middle.repaint();
	}

	private void jumpTo(Section section)
	{
		closePicker();
		for (SectionPanel panel : sectionPanels)
		{
			if (panel.getSection() == section)
			{
				if (!filter.isEmpty()) { clearSearch(); }
				panel.setExpanded(true);
				scrollTo(panel);
				return;
			}
		}
	}

	private StepRow rowOf(Step step)
	{
		if (step == null) { return null; }
		for (SectionPanel panel : sectionPanels)
		{
			final StepRow row = panel.rowOf(step);
			if (row != null) { return row; }
		}
		return null;
	}

	/** Where a row is in the list, or null when it is folded away or filtered out. */
	private Rectangle placeOf(StepRow row)
	{
		final Component view = scrollPane.getViewport().getView();
		if (row == null || !SwingUtilities.isDescendingFrom(row, view)) { return null; }
		return SwingUtilities.convertRectangle(row.getParent(), row.getBounds(), view);
	}

	private boolean inView(StepRow row)
	{
		final Rectangle place = placeOf(row);
		return place != null && scrollPane.getViewport().getViewRect().intersects(place);
	}

	/** Bring the step you are on into view, with what comes after it, if it is not all there. */
	private void showRow(Step step)
	{
		SwingUtilities.invokeLater(() ->
		{
			scrollPane.validate();
			final Rectangle place = placeOf(rowOf(step));
			final JViewport viewport = scrollPane.getViewport();
			if (place == null || viewport.getViewRect().contains(place)) { return; }
			final int furthest = Math.max(0, viewport.getView().getHeight() - viewport.getHeight());
			final int tall = viewport.getHeight();
			// A little of what came before above it, unless its own end needs the room.
			final int y = Math.min(place.y, Math.max(place.y - tall / 4, place.y + place.height - tall));
			viewport.setViewPosition(new Point(0, Math.max(0, Math.min(y, furthest))));
		});
	}

	/**
	 * Put a bank's header at the very top of the viewport.
	 *
	 * <p>Not scrollRectToVisible: that only guarantees the rectangle is *on
	 * screen*, so a section already partly visible does not move, and one near
	 * the end of the list stops wherever the content runs out. Setting the view
	 * position says exactly where to land.
	 */
	private void scrollTo(SectionPanel panel)
	{
		SwingUtilities.invokeLater(() ->
		{
			// Expanding a section changes the geometry this depends on, and
			// revalidate() only schedules that work. Force it first, or the
			// offset is computed against the previous layout.
			scrollPane.validate();

			final JViewport viewport = scrollPane.getViewport();
			final Component view = viewport.getView();
			if (view == null || !panel.isShowing() && panel.getParent() == null)
			{
				return;
			}

			final Point top = SwingUtilities.convertPoint(panel, 0, 0, view);
			final int furthest = Math.max(0, view.getHeight() - viewport.getHeight());
			viewport.setViewPosition(
				new Point(0, Math.max(0, Math.min(top.y, furthest))));
		});
	}

	public void refresh(Step current)
	{
		SwingUtilities.invokeLater(() ->
		{
			if (guide == null || progress == null) { return; }
			final boolean moved = current != null
				&& (currentStep == null || !current.getId().equals(currentStep.getId()));
			// Someone reading further down the guide is left where they are.
			final boolean following = moved && filter.isEmpty() && inView(rowOf(currentStep));
			this.currentStep = current;
			updateEpisodeLink(current);
			updateStatus();
			for (SectionPanel section : sectionPanels)
			{
				section.onProgressChanged(current);
			}

			if (followCurrentSection(current) || following) { showRow(current); }
		});
	}

	/** Rebind rows to the new profile rather than refreshing the old tick set. */
	public void setProgress(Progress loaded)
	{
		if (guide == null || progress == loaded) { return; }
		progress = loaded;
		// What is open was about somebody else.
		closePage();
		currentSectionId = null;
		buildSections();
		applyFilter();
	}

	/**
	 * When finishing a bank moves the current step into the next one, bring that
	 * bank to the top.
	 *
	 * <p>Only on a change of bank. Doing it on every tick would drag the list out
	 * from under someone working through a bank by hand, and the completed bank
	 * collapsing shifts everything below it anyway -- which is what made the
	 * scroll position look random.
	 *
	 * @return whether it did
	 */
	private boolean followCurrentSection(Step current)
	{
		if (!filter.isEmpty())
		{
			// During a search the list is a result set, not the route.
			return false;
		}

		final Section section = progress.sectionOf(guide, current);
		final String sectionId = section == null ? null : section.getId();
		if (sectionId == null || sectionId.equals(currentSectionId))
		{
			return false;
		}
		currentSectionId = sectionId;

		for (SectionPanel panel : sectionPanels)
		{
			if (panel.getSection().getId().equals(sectionId))
			{
				scrollTo(panel);
				return true;
			}
		}
		return false;
	}

	private void applyFilter()
	{
		String next = searchField.getText().trim().toLowerCase(Locale.ROOT);
		// A single character matches almost every bank, so filtering on it costs
		// a full rebuild to show you the whole guide again. Treat it as no
		// filter until there is enough to narrow anything.
		if (next.length() < MIN_SEARCH_LENGTH)
		{
			next = "";
		}
		if (next.equals(filter))
		{
			return;
		}
		filter = next;
		refilter();
	}

	private void updateStatus()
	{
		if (guide == null)
		{
			return;
		}
		final int done = progress.count();
		final int total = guide.getStepCount();
		final int percent = total == 0 ? 0 : (int) Math.round(100.0 * done / total);

		countLabel.setText(String.format(Locale.ENGLISH, "%,d of %,d steps", done, total));
		percentLabel.setText(percent + "%");
		slideBar.setPart(total == 0 ? 0 : (double) done / total);

		final Section section = progress.sectionOf(guide, currentStep);
		if (section == null)
		{
			bankLabel.setText(currentStep == null && done == total ? "Guide finished" : "Pick a bank");
			stepLabel.setText(" ");
			return;
		}
		int at = 0;
		for (Step step : section.getSteps())
		{
			at++;
			if (step.getId().equals(currentStep.getId())) { break; }
		}
		bankLabel.setText(section.getDisplayLabel());
		stepLabel.setText("Step " + at + " of " + section.getSteps().size());
	}

	/**
	 * Show the sections that match and hide the rest.
	 *
	 * <p>No components are created or destroyed here -- that is the difference
	 * between this and the previous version, which rebuilt the whole list on
	 * every keystroke.
	 */
	private void refilter()
	{
		if (guide == null)
		{
			return;
		}

		int shown = 0;
		for (SectionPanel panel : sectionPanels)
		{
			final boolean matched = panel.matches(filter);
			if (matched)
			{
				panel.applyFilter(filter);
				shown++;
			}
			panel.setVisible(matched);
		}

		emptyLabel.setVisible(shown == 0);
		updateStatus();
		listPanel.revalidate();
		listPanel.repaint();
		scrollPane.getVerticalScrollBar().setValue(0);
	}
}
