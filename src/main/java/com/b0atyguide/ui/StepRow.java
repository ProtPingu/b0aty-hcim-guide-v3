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

import com.b0atyguide.data.Step;
import com.b0atyguide.data.Tag;
import com.b0atyguide.data.Target;
import com.b0atyguide.look.Look;
import com.b0atyguide.look.Penguin;
import com.b0atyguide.progress.Progress;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * One step: a checkbox, the guide's text verbatim, and whatever the pipeline
 * could attach to it.
 *
 * <p>The text is never rewritten. What the wiki says is what the player reads.
 */
class StepRow extends JPanel
{
	private static final Icon CHECKED_ICON = new StopIcon(Stop.DONE);
	private static final Icon UNCHECKED_ICON = new StopIcon(Stop.AHEAD);
	private static final Icon BULK_ICON = new StopIcon(Stop.BULK);
	private static final Icon HERE_ICON = new StopIcon(Stop.HERE);

	/** Puts the first stop under the ring of the bank's header. */
	private static final int LEFT_PAD = 8;
	private static final int RIGHT_PAD = 8;
	private static final int DEPTH_INDENT = 12;
	private static final int ROUTE_X = LEFT_PAD + StopIcon.SIZE / 2;
	private static final int ARC = 12;
	/** Larger, and the two buttons no longer fit next to each other. */
	private static final int MOST_BUTTON_FONT = 12;

	private final Step step;
	private final Progress progress;

	private final JCheckBox checkBox = new JCheckBox();
	private final WrappedText textArea;
	private WrappedText detailArea;
	private boolean hovered;
	private boolean current;
	private boolean first;
	private boolean last;
	/** Off in a search, where the rows are not one after another. */
	private final boolean onRoute;
	/** The middle of this row's stop. */
	private final int stopY;
	private final int fontSize;
	private final Runnable onDone;
	private Runnable onRouteAsked;
	private Runnable onReport;
	/** The buttons, and what came of the last one. */
	private JPanel foot;
	private WrappedText status;

	StepRow(
		Step step,
		Progress progress,
		BiConsumer<Step, Boolean> onToggle,
		Consumer<Step> onSelect,
		String filter,
		int fontSize)
	{
		this.step = step;
		this.progress = progress;

		this.fontSize = fontSize;
		this.onRoute = filter.isEmpty();
		this.onDone = () -> onToggle.accept(step, true);
		final Font font = Look.font(fontSize);
		stopY = 6 + firstLineOffset(font) + StopIcon.SIZE / 2;

		setLayout(new BorderLayout(6, 0));
		setOpaque(false);
		setBorder(BorderFactory.createEmptyBorder(6, indentFor(step), 6, RIGHT_PAD));

		checkBox.setOpaque(false);
		checkBox.setBorderPainted(false);
		checkBox.setFocusPainted(false);
		// A JCheckBox has its own margin around the icon; without clearing it the
		// box drifts right as the font grows.
		checkBox.setMargin(new Insets(0, 0, 0, 0));
		checkBox.setIcon(UNCHECKED_ICON);
		checkBox.setSelectedIcon(CHECKED_ICON);
		checkBox.setRolloverIcon(UNCHECKED_ICON);
		checkBox.setRolloverSelectedIcon(CHECKED_ICON);
		checkBox.setSelected(progress.isComplete(step.getId()));
		checkBox.addActionListener(e -> onToggle.accept(step, checkBox.isSelected()));

		textArea = new WrappedText(step.getText(), Look.SNOW);
		textArea.setFont(font);
		textArea.highlightMatches(filter);

		// The checkbox must sit on the first line of the text, not float in the
		// middle of a row whose height depends on how many lines that step wraps
		// to. NORTH pins it to the top; the inset centres it on the first line
		// and is derived from the font, so it stays put at any size.
		final JPanel checkHolder = new JPanel(new BorderLayout());
		checkHolder.setOpaque(false);
		checkHolder.setBorder(
			BorderFactory.createEmptyBorder(firstLineOffset(font), 0, 0, 0));
		checkHolder.add(checkBox, BorderLayout.NORTH);

		final JPanel body = new JPanel();
		body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
		body.setOpaque(false);
		textArea.setAlignmentX(Component.LEFT_ALIGNMENT);
		body.add(textArea);

		final String detail = buildDetail();
		if (!detail.isEmpty())
		{
			detailArea = new WrappedText(detail, Look.MIST);
			detailArea.setFont(Look.font(fontSize - 2));
			detailArea.setAlignmentX(Component.LEFT_ALIGNMENT);
			body.add(detailArea);
		}

		// A handful of steps link to a timestamped video or an image of what the
		// step means. The wiki renders them as links, so the panel should too
		// rather than dropping them.
		for (JLabel link : buildLinks(fontSize))
		{
			link.setAlignmentX(Component.LEFT_ALIGNMENT);
			body.add(link);
		}

		add(checkHolder, BorderLayout.WEST);
		add(body, BorderLayout.CENTER);

		// The whole row is the click target. A 13px box is a fiddly thing to hit
		// two thousand times, and there is nothing else a click on a step could
		// reasonably mean.
		//
		// Swing delivers a click to the deepest component that has listeners, and
		// it does not bubble, so the handler goes on every child that could be
		// under the cursor -- but never on the checkbox, which has its own and
		// would otherwise toggle twice.
		final MouseAdapter rowMouse = new MouseAdapter()
		{
			@Override
			public void mousePressed(MouseEvent e)
			{
				if (SwingUtilities.isRightMouseButton(e))
				{
					// Targeting a step you have not reached yet is still useful,
					// so it keeps a home rather than disappearing.
					onSelect.accept(step);
					return;
				}
				onToggle.accept(step, !progress.isComplete(step.getId()));
			}

			@Override
			public void mouseEntered(MouseEvent e)
			{
				setHovered(true);
			}

			@Override
			public void mouseExited(MouseEvent e)
			{
				// Moving between the row's own children fires an exit; the
				// pointer has only really left when it is over none of them.
				setHovered(getMousePosition(true) != null);
			}
		};

		for (Component target : new Component[]{this, body, textArea, detailArea})
		{
			if (target != null)
			{
				target.addMouseListener(rowMouse);
				target.setCursor(new Cursor(Cursor.HAND_CURSOR));
			}
		}
		setToolTipText("Click to mark complete. Right-click to highlight it in game.");

		applyCompletionStyle();
	}

	/**
	 * Links the step carries: an explicit URL, or a bare YouTube id.
	 *
	 * <p>Only hosts the panel is willing to open produce a label. These come
	 * from a wiki page anyone can edit, and a link opens the player's browser
	 * wherever it points -- a stricter problem than an image, which is only
	 * shown.
	 */
	private List<JLabel> buildLinks(int fontSize)
	{
		final List<JLabel> links = new ArrayList<>();
		for (String url : step.getUrls())
		{
			final JLabel link = GuideLinks.link("Open link", url, url);
			if (link != null)
			{
				link.setFont(Look.font(fontSize - 2));
				links.add(link);
			}
		}
		for (String videoId : step.getVideoIds())
		{
			final String url = GuideLinks.youTubeUrl(videoId);
			final JLabel link = GuideLinks.link("Watch this step", url, url);
			if (link != null)
			{
				link.setFont(Look.font(fontSize - 2));
				links.add(link);
			}
		}
		return links;
	}

	private void setHovered(boolean hovered)
	{
		if (this.hovered == hovered)
		{
			return;
		}
		this.hovered = hovered;
		repaint();
	}

	/** Vertical offset that centres the check icon on the first line of text. */
	private int firstLineOffset(Font font)
	{
		final int lineHeight = getFontMetrics(font).getHeight();
		return Math.max(0, (lineHeight - StopIcon.SIZE) / 2);
	}

	private static int indentFor(Step step)
	{
		return LEFT_PAD + (step.getDepth() - 1) * DEPTH_INDENT;
	}

	/**
	 * The dimmed second line of a step: what it points at, how to answer the
	 * dialogue, and what it asks you to carry. Only the parts that apply.
	 */
	private String buildDetail()
	{
		final List<String> parts = new ArrayList<>();

		final Target target = step.getTarget();
		if (target != null && target.isHighlightable())
		{
			// A leading tilde marks a name the guide's wording implied but the
			// wiki never confirmed, so the reader knows not to trust it blindly.
			parts.add((target.isWikiBacked() ? "" : "~") + target.getName());
		}

		if (!step.getDialogue().isEmpty())
		{
			parts.add(describeDialogue());
		}

		if (step.getInventorySlots() != null)
		{
			parts.add(step.getInventorySlots() + " slots");
		}

		if (!step.getItems().isEmpty())
		{
			final int items = step.getItems().size();
			parts.add(items + (items == 1 ? " item" : " items"));
		}

		for (Tag tag : step.getTags())
		{
			if (tag.getQuest() != null)
			{
				parts.add(tag.getQuest());
			}
			else if (tag.isDiary())
			{
				parts.add(tag.getTag());
			}
		}

		if (!step.getVideoIds().isEmpty())
		{
			parts.add("video");
		}

		return String.join(" · ", parts);
	}

	/** The guide's {@code (3,1)} chat options, as {@code chat 3-1}. */
	private String describeDialogue()
	{
		final StringBuilder chat = new StringBuilder("chat ");
		for (List<Integer> sequence : step.getDialogue())
		{
			for (int i = 0; i < sequence.size(); i++)
			{
				chat.append(sequence.get(i));
				if (i < sequence.size() - 1)
				{
					chat.append("-");
				}
			}
		}
		return chat.toString();
	}

	private void applyCompletionStyle()
	{
		final boolean complete = progress.isComplete(step.getId());
		final boolean manual = progress.isManual(step.getId());

		textArea.setForeground(complete ? Look.PAST : Look.SNOW);
		if (detailArea != null) { detailArea.setForeground(complete ? Look.PAST : Look.MIST); }

		// A step ticked by "complete bank" is drawn hollow, so an accidental
		// bulk tick stays visibly different from work the player ticked off
		// themselves -- which is the whole point of remembering the difference.
		checkBox.setSelectedIcon(manual ? CHECKED_ICON : BULK_ICON);
		checkBox.setRolloverSelectedIcon(manual ? CHECKED_ICON : BULK_ICON);
		checkBox.setToolTipText(complete && !manual
			? "Completed with the whole bank"
			: "Mark this step complete");
	}

	/** Where this row is on the bank's stretch of the route. */
	void setEnds(boolean first, boolean last)
	{
		this.first = first;
		this.last = last;
	}

	void setReportAction(Runnable action)
	{
		onReport = action;
	}

	void setRouteAction(Runnable action)
	{
		onRouteAsked = action;
	}

	boolean isFor(Step other)
	{
		return other != null && other.getId().equals(step.getId());
	}

	void onProgressChanged(Step now)
	{
		final boolean complete = progress.isComplete(step.getId());
		if (checkBox.isSelected() != complete)
		{
			checkBox.setSelected(complete);
		}
		applyCompletionStyle();

		current = isFor(now);
		checkBox.setIcon(current ? HERE_ICON : UNCHECKED_ICON);
		checkBox.setRolloverIcon(current ? HERE_ICON : UNCHECKED_ICON);
		if (current && !complete)
		{
			showActions();
		}
		else if (foot != null)
		{
			remove(foot);
			foot = null;
			status = null;
			revalidate();
		}
		repaint();
	}

	/** The step you are on opens up, so its buttons are where you are reading. */
	private void showActions()
	{
		if (foot != null) { return; }
		final JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
		actions.setOpaque(false);
		actions.setAlignmentX(Component.LEFT_ALIGNMENT);
		actions.setBorder(BorderFactory.createEmptyBorder(6, -5, 2, 0));
		foot = new JPanel();
		foot.setLayout(new BoxLayout(foot, BoxLayout.Y_AXIS));
		foot.setOpaque(false);
		// Under the text, except on an indented step, which has no width to spare.
		foot.setBorder(BorderFactory.createEmptyBorder(0,
			step.getDepth() > 1 ? 0 : StopIcon.SIZE + ((BorderLayout) getLayout()).getHgap(), 0, 0));
		final int size = Math.min(fontSize - 2, MOST_BUTTON_FONT);
		final PillButton done = new PillButton("Done", true, Look.bold(size));
		done.setToolTipText("Tick this step and go on to the next");
		done.addActionListener(event -> onDone.run());
		actions.add(done);
		if (onRouteAsked != null)
		{
			final PillButton route = new PillButton("Show the way", false, Look.font(size));
			route.setToolTipText("Draw the path to this step with the Shortest Path plugin");
			route.addActionListener(event -> onRouteAsked.run());
			actions.add(route);
		}
		foot.add(actions);
		if (onReport != null)
		{
			final JLabel report = GuideLinks.action("Something wrong? Copy a report",
				"Copies this step, where you are and what is marked, to paste into a bug report", onReport);
			report.setFont(Look.font(size));
			report.setBorder(BorderFactory.createEmptyBorder(4, 0, 2, 0));
			report.setAlignmentX(Component.LEFT_ALIGNMENT);
			foot.add(report);
		}
		add(foot, BorderLayout.SOUTH);
		revalidate();
	}

	/** What came of the last button pressed, or nothing. */
	void setStatus(String message)
	{
		if (foot == null) { return; }
		if (status != null)
		{
			foot.remove(status);
			status = null;
		}
		if (!message.isEmpty())
		{
			status = new WrappedText(message, Look.MIST);
			status.setFont(Look.font(fontSize - 2));
			status.setAlignmentX(Component.LEFT_ALIGNMENT);
			foot.add(status);
		}
		revalidate();
	}

	@Override
	protected void paintComponent(Graphics graphics)
	{
		final Graphics2D g = Look.smooth(graphics);
		if (current || hovered)
		{
			g.setColor(current ? Look.FLOE_HOVER : Look.FLOE);
			g.fillRoundRect(0, 1, getWidth(), getHeight() - 2, ARC, ARC);
		}
		if (onRoute)
		{
			g.setStroke(new BasicStroke(2f));
			final boolean behind = progress.isComplete(step.getId());
			// Behind you the line is walked, ahead of you it is not.
			g.setColor(behind || current ? Look.DONE : Look.LINE);
			if (!first) { g.drawLine(ROUTE_X, 0, ROUTE_X, stopY); }
			g.setColor(behind ? Look.DONE : Look.LINE);
			if (!last) { g.drawLine(ROUTE_X, stopY, ROUTE_X, getHeight()); }
			if (step.getDepth() > 1) { g.drawLine(ROUTE_X, stopY, indentFor(step) + 2, stopY); }
		}
		if (current)
		{
			g.setStroke(new BasicStroke(1.4f));
			g.setColor(Look.ICE);
			g.drawRoundRect(0, 1, getWidth() - 1, getHeight() - 3, ARC, ARC);
		}
		g.dispose();
	}

	private enum Stop { AHEAD, HERE, DONE, BULK }

	/**
	 * A stop on the route: open ahead of you, the penguin where you are, and
	 * filled behind you. One ticked with its whole bank is only outlined.
	 */
	private static final class StopIcon implements Icon
	{
		private static final int SIZE = 18;
		private static final int INSET = 3;
		private static final int ROUND = SIZE - 2 * INSET;

		private final Stop stop;

		StopIcon(Stop stop)
		{
			this.stop = stop;
		}

		@Override
		public void paintIcon(Component c, Graphics graphics, int x, int y)
		{
			final Graphics2D g = Look.smooth(graphics);
			g.translate(x, y);
			if (stop == Stop.HERE)
			{
				Penguin.face(g, 0, 0, SIZE);
			}
			else
			{
				// The route runs behind the stop, not through it.
				g.setColor(stop == Stop.DONE ? Look.DONE : Look.NIGHT);
				g.fillOval(INSET, INSET, ROUND, ROUND);
				g.setStroke(new BasicStroke(1.6f));
				g.setColor(stop == Stop.AHEAD ? Look.MIST : Look.DONE);
				g.drawOval(INSET, INSET, ROUND, ROUND);
				if (stop != Stop.AHEAD)
				{
					BankRing.tick(g, SIZE / 2.0, SIZE / 2.0, stop == Stop.DONE ? Look.NIGHT : Look.DONE);
				}
			}
			g.dispose();
		}

		@Override
		public int getIconWidth() { return SIZE; }

		@Override
		public int getIconHeight() { return SIZE; }
	}
}
