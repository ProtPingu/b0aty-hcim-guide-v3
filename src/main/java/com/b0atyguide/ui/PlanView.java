package com.b0atyguide.ui;

import com.b0atyguide.look.Look;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import javax.swing.text.DefaultCaret;

/** A page in place of the steps: what is coming up, or where the player is in the guide. */
class PlanView extends JPanel
{
	private final ScrollableColumn column = new ScrollableColumn();
	private final int fontSize;
	private final JScrollPane scroll;

	PlanView(String title, int fontSize, Runnable onClose)
	{
		super(new BorderLayout());
		this.fontSize = fontSize;
		setBackground(Look.FLOE);
		column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
		column.setBackground(Look.FLOE);
		column.setBorder(BorderFactory.createEmptyBorder(8, 10, 10, 10));
		final JPanel top = new JPanel(new BorderLayout());
		top.setOpaque(false);
		top.setBorder(BorderFactory.createEmptyBorder(8, 10, 4, 10));
		final JLabel name = new JLabel(title);
		name.setForeground(Look.SNOW);
		name.setFont(Look.bold(fontSize + 1));
		top.add(name, BorderLayout.CENTER);
		final PillButton close = new PillButton("Close", false, Look.font(fontSize - 2));
		close.addActionListener(event -> onClose.run());
		top.add(close, BorderLayout.EAST);
		add(top, BorderLayout.NORTH);
		scroll = new JScrollPane(column,
			ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		ScrollableColumn.slim(scroll);
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		scroll.setBorder(BorderFactory.createEmptyBorder());
		scroll.getViewport().setBackground(Look.FLOE);
		add(scroll, BorderLayout.CENTER);
	}

	int getPlace() { return scroll.getVerticalScrollBar().getValue(); }

	void setPlace(int place)
	{
		SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(place));
	}

	void heading(String text)
	{
		final JLabel label = new JLabel(text);
		label.setForeground(Look.ICE);
		label.setFont(Look.bold(fontSize));
		label.setBorder(BorderFactory.createEmptyBorder(8, 0, 2, 0));
		put(label);
	}

	void line(String text, boolean quiet)
	{
		final WrappedText area = new WrappedText(text, quiet ? Look.MIST : Look.SNOW);
		area.setFont(Look.font(fontSize - 1));
		// Or each line put in scrolls the page down to itself.
		((DefaultCaret) area.getCaret()).setUpdatePolicy(DefaultCaret.NEVER_UPDATE);
		area.setBorder(BorderFactory.createEmptyBorder(1, 0, 3, 0));
		put(area);
	}

	void button(String text, boolean filled, String tooltip, Runnable action)
	{
		final JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		row.setOpaque(false);
		row.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
		final PillButton button = new PillButton(text, filled, filled ? Look.bold(fontSize - 1) : Look.font(fontSize - 1));
		button.setToolTipText(tooltip);
		button.addActionListener(event -> action.run());
		row.add(button);
		put(row);
	}

	private void put(JComponent component)
	{
		component.setAlignmentX(Component.LEFT_ALIGNMENT);
		column.add(component);
	}
}
