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

import com.b0atyguide.data.Guide;
import com.b0atyguide.data.Section;
import com.b0atyguide.look.Look;
import com.b0atyguide.progress.Progress;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;

/**
 * Every bank under its episode, in place of the steps while one is being picked.
 *
 * <p>In the sidebar itself and not a popup over it: the click that closes a popup
 * also lands on the button that opened it, which then opens it again.
 */
class BankPicker extends JPanel
{
	/** Bank entries are {@link Section}s, episode headings are strings. */
	private final JList<Object> list = new JList<Object>()
	{
		/** A long name is cut short rather than pushing the counts out of sight. */
		@Override
		public boolean getScrollableTracksViewportWidth() { return true; }
	};

	BankPicker(Guide guide, Progress progress, Section here, int fontSize, Consumer<Section> onPick,
		Runnable onClose)
	{
		super(new BorderLayout());
		setBackground(Look.FLOE);
		final DefaultListModel<Object> model = new DefaultListModel<>();
		Integer episode = null;
		for (Section section : guide.getSections())
		{
			if (section.getEpisodeOrdinal() != null && !section.getEpisodeOrdinal().equals(episode))
			{
				episode = section.getEpisodeOrdinal();
				model.addElement("Episode " + episode);
			}
			model.addElement(section);
		}
		list.setModel(model);
		list.setBackground(Look.FLOE);
		list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		list.setCellRenderer(new Row(progress, here, fontSize));
		list.setSelectedValue(here, false);
		list.addMouseMotionListener(new MouseAdapter()
		{
			@Override
			public void mouseMoved(MouseEvent e) { list.setSelectedIndex(list.locationToIndex(e.getPoint())); }
		});
		list.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mouseReleased(MouseEvent e) { pick(onPick); }
		});
		list.addKeyListener(new KeyAdapter()
		{
			@Override
			public void keyPressed(KeyEvent e)
			{
				if (e.getKeyCode() == KeyEvent.VK_ENTER) { pick(onPick); }
				else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) { onClose.run(); }
			}
		});
		// A click on the game or the search box is done with picking.
		list.addFocusListener(new FocusAdapter()
		{
			@Override
			public void focusLost(FocusEvent e)
			{
				if (!e.isTemporary()) { onClose.run(); }
			}
		});
		final JScrollPane scroll = new JScrollPane(list,
			ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		ScrollableColumn.slim(scroll);
		scroll.setBorder(BorderFactory.createEmptyBorder());
		add(scroll);
	}

	private void pick(Consumer<Section> onPick)
	{
		final Object chosen = list.getSelectedValue();
		if (chosen instanceof Section)
		{
			onPick.accept((Section) chosen);
		}
	}

	/** Once it is on screen. */
	void shown()
	{
		list.requestFocusInWindow();
		final int here = Math.max(0, list.getSelectedIndex());
		// The bank you are in near the top, with the ones after it below.
		list.ensureIndexIsVisible(Math.min(list.getModel().getSize() - 1, here + 8));
		list.ensureIndexIsVisible(Math.max(0, here - 2));
	}

	private static final class Row extends JPanel implements ListCellRenderer<Object>
	{
		private final Progress progress;
		private final Section here;
		private final int fontSize;
		private final JLabel name = new JLabel();
		private final JLabel count = new JLabel();

		Row(Progress progress, Section here, int fontSize)
		{
			super(new BorderLayout(6, 0));
			this.progress = progress;
			this.here = here;
			this.fontSize = fontSize;
			add(name, BorderLayout.CENTER);
			add(count, BorderLayout.EAST);
		}

		@Override
		public Component getListCellRendererComponent(JList<?> list, Object value, int index,
			boolean selected, boolean focused)
		{
			if (!(value instanceof Section))
			{
				setBackground(Look.FLOE);
				setBorder(BorderFactory.createEmptyBorder(index == 0 ? 6 : 12, 10, 3, 10));
				name.setText(String.valueOf(value));
				name.setFont(Look.font(fontSize - 2));
				name.setForeground(Look.MIST);
				count.setText("");
				return this;
			}
			final Section section = (Section) value;
			final int done = progress.completedIn(section);
			final int total = section.getSteps().size();
			final boolean finished = total > 0 && done == total;
			setBackground(selected ? Look.FLOE_HOVER : Look.FLOE);
			setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
			name.setText(section.getDisplayLabel());
			name.setFont(section == here ? Look.bold(fontSize) : Look.font(fontSize));
			name.setForeground(section == here ? Look.ICE : finished ? Look.PAST : Look.SNOW);
			count.setText(finished ? "done" : done + "/" + total);
			count.setFont(Look.font(fontSize - 2));
			count.setForeground(finished ? Look.DONE : Look.MIST);
			return this;
		}
	}
}
