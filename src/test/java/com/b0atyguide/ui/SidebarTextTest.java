package com.b0atyguide.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.b0atyguide.data.Guide;
import com.b0atyguide.data.GuideLoader;
import com.b0atyguide.data.Section;
import com.b0atyguide.data.Step;
import com.b0atyguide.progress.Progress;
import com.google.gson.Gson;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.BoxLayout;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import org.junit.Test;

/** Every line in the sidebar has room for itself, laid out once, however the bank came to be open. */
public class SidebarTextTest
{
	private static final int WIDTH = 225;

	private final Guide guide = load();
	private final Progress progress = new Progress(Collections.emptySet(), Collections.emptySet());
	private final JPanel window = new JPanel(new BorderLayout());
	private final List<SectionPanel> banks = new ArrayList<>();

	private static Guide load()
	{
		try { return new GuideLoader(new Gson()).loadBundled(); }
		catch (Exception e) { throw new AssertionError(e); }
	}

	private void build(int fontSize)
	{
		final ScrollableColumn column = new ScrollableColumn();
		column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
		for (Section section : guide.getSections().subList(0, 8))
		{
			final SectionPanel bank = new SectionPanel(section, progress, (a, b) -> { }, a -> { }, a -> { },
				(a, b) -> { }, () -> fontSize, () -> true, null, null);
			banks.add(bank);
			column.add(bank);
		}
		final JScrollPane scroll = new JScrollPane(column,
			ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		window.add(scroll);
	}

	private void layOut(int width)
	{
		window.setSize(width, 600);
		deep(window);
	}

	/** One pass from the top, as validate does it where there is a window to ask. */
	private static void deep(Container at)
	{
		at.doLayout();
		for (Component child : at.getComponents())
		{
			if (child instanceof Container) { deep((Container) child); }
		}
	}

	/** Without a window nothing counts as laid out, so news of a change stops at the first parent. */
	private static void forget(Container at)
	{
		at.invalidate();
		for (Component child : at.getComponents())
		{
			if (child instanceof Container) { forget((Container) child); }
		}
	}

	private void assertRoom(String when)
	{
		int rows = 0;
		for (SectionPanel bank : banks)
		{
			final List<StepRow> found = new ArrayList<>();
			collect(bank, StepRow.class, found);
			for (StepRow row : found)
			{
				if (row.getParent().isVisible())
				{
					rows++;
					int from = 0;
					final List<WrappedText> texts = new ArrayList<>();
					collect(row, WrappedText.class, texts);
					for (WrappedText text : texts)
					{
						final Point top = SwingUtilities.convertPoint(text, 0, 0, row);
						final String what = when + ": \"" + text.getText() + "\" at " + top.y + "+" + text.getHeight();
						assertTrue(what + " starts over the line above, which ends at " + from, top.y >= from);
						assertTrue(what + " needs " + text.getPreferredSize().height,
							text.getHeight() >= text.getPreferredSize().height);
						from = top.y + text.getHeight();
					}
					assertTrue(when + ": the row is cut off", row.getHeight() >= from);
				}
			}
		}
		assertTrue(when + ": nothing was open", rows > 10);
	}

	private static <T> void collect(Container in, Class<T> kind, List<T> into)
	{
		for (Component child : in.getComponents())
		{
			if (kind.isInstance(child)) { into.add(kind.cast(child)); }
			else if (child instanceof Container) { collect((Container) child, kind, into); }
		}
	}

	private Step first(int bank)
	{
		return guide.getSections().get(bank).getSteps().get(0);
	}

	@Test
	public void aBankOpenedAsYouReachItHasRoom() throws Exception
	{
		SwingUtilities.invokeAndWait(() ->
		{
			for (int size : new int[]{12, 14, 18})
			{
				window.removeAll();
				banks.clear();
				build(size);
				layOut(WIDTH);
				for (int bank = 0; bank < banks.size(); bank++)
				{
					final Step current = first(bank);
					banks.forEach(panel -> panel.onProgressChanged(current));
					layOut(WIDTH);
					assertRoom("size " + size + ", bank " + bank);
				}
			}
		});
	}

	@Test
	public void aBankOpenBeforeTheSidebarWasShownHasRoom() throws Exception
	{
		SwingUtilities.invokeAndWait(() ->
		{
			build(14);
			banks.get(2).setExpanded(true);
			layOut(WIDTH);
			assertRoom("first shown");
			layOut(WIDTH + 60);
			assertRoom("made wider");
			layOut(WIDTH - 20);
			assertRoom("made narrower");
		});
	}

	@Test
	public void theStepYouAreOnHasTheButtonsAndNoOther() throws Exception
	{
		SwingUtilities.invokeAndWait(() ->
		{
			build(18);
			final List<Step> steps = guide.getSections().get(3).getSteps();
			for (Step current : steps.subList(0, 3))
			{
				banks.forEach(bank -> bank.onProgressChanged(current));
				forget(window);
				layOut(WIDTH);
				final List<PillButton> buttons = new ArrayList<>();
				collect(window, PillButton.class, buttons);
				assertEquals(1, buttons.size());
				assertTrue(SwingUtilities.isDescendingFrom(buttons.get(0), banks.get(3).rowOf(current)));
				assertRoom("with buttons");
			}
		});
	}

	private static void press(Component on)
	{
		on.dispatchEvent(new MouseEvent(on, MouseEvent.MOUSE_PRESSED, 0, 0, 5, 5, 1, false, MouseEvent.BUTTON1));
	}

	private static <T> int shown(Container in, Class<T> kind)
	{
		final List<T> found = new ArrayList<>();
		collect(in, kind, found);
		return found.size();
	}

	@Test
	public void theBanksNameOpensTheListAndClosesItAgain() throws Exception
	{
		SwingUtilities.invokeAndWait(() ->
		{
			final GuidePanel panel = new GuidePanel();
			panel.init(guide, progress, (a, b) -> { }, a -> { }, (a, b) -> { }, () -> 14, () -> true,
				null, () -> false, () -> false, a -> { });
			final Component name = panel.whereForTest();
			for (int i = 0; i < 3; i++)
			{
				press(name);
				assertEquals(1, shown(panel, BankPicker.class));
				assertEquals(0, shown(panel, SectionPanel.class));
				press(name);
				assertEquals(0, shown(panel, BankPicker.class));
				assertTrue(shown(panel, SectionPanel.class) > 200);
			}

			// Escape in the list closes it too.
			press(name);
			final List<JList> lists = new ArrayList<>();
			collect(panel, JList.class, lists);
			for (KeyListener listener : lists.get(0).getKeyListeners())
			{
				listener.keyPressed(new KeyEvent(lists.get(0), KeyEvent.KEY_PRESSED, 0, 0, KeyEvent.VK_ESCAPE, '\u001b'));
			}
			assertEquals(0, shown(panel, BankPicker.class));
		});
	}
}
