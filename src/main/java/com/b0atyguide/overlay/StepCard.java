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

import com.b0atyguide.look.Look;
import com.b0atyguide.look.Penguin;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.font.FontRenderContext;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * The step box over the game: the bank and how far through it you are, the
 * step, and one short paragraph for each thing about it.
 *
 * <p>Made to take little room: no gaps that say nothing, and every answer on
 * the line of its question.
 *
 * <p>Filled anew every frame, but laid out and its shapes drawn only when what it
 * says has changed: smooth shapes cost far more than putting up a picture.
 */
final class StepCard
{
	private static final int PAD = 6;
	private static final int GAP = 3;
	private static final int BAR = 2;
	private static final int ARC = 8;
	private static final int BACK_ALPHA = 190;

	/** Some words in one colour. Equal to the same words said again. */
	private static final class Run
	{
		private final String text;
		private final Color colour;

		private Run(String text, Color colour)
		{
			this.text = text;
			this.colour = colour;
		}

		@Override
		public boolean equals(Object other)
		{
			return other instanceof Run && text.equals(((Run) other).text) && colour.equals(((Run) other).colour);
		}

		@Override
		public int hashCode() { return Objects.hash(text, colour); }
	}

	/** Words where they go. */
	private static final class Spot
	{
		private final Run run;
		private final int x;
		private final int baseline;

		private Spot(Run run, int x, int baseline)
		{
			this.run = run;
			this.x = x;
			this.baseline = baseline;
		}
	}

	/** One list of runs for each paragraph. */
	private List<List<Run>> said = new ArrayList<>();
	private String title = "";
	private String count = "";
	private double done;

	private List<List<Run>> laidOut = Collections.emptyList();
	private final List<Spot> spots = new ArrayList<>();
	private Font font;
	private FontRenderContext context;
	private int least;
	private int most;
	private int width;
	private int height;
	private BufferedImage shapes;
	private Color shapesAccent;
	private double shapesDone;

	/** @param at which step of the bank this is, from 1, or 0 when that is not known */
	void start(String title, int at, int of)
	{
		said = new ArrayList<>();
		this.title = title;
		count = at > 0 ? at + "/" + of : "";
		done = at > 0 ? (at - 1.0) / of : 0;
	}

	/** A paragraph for every line of the text. */
	void text(String text, Color colour)
	{
		say("", text, colour);
	}

	/** What it is about, and the answer on the same line. */
	void say(String label, String text, Color colour)
	{
		List<Run> runs = new ArrayList<>();
		if (!label.isEmpty()) { runs.add(new Run(label + " ", Look.MIST)); }
		for (String line : text.split("\n"))
		{
			if (!line.isEmpty()) { runs.add(new Run(line, colour)); }
			if (!runs.isEmpty()) { said.add(runs); }
			runs = new ArrayList<>();
		}
	}

	/** One paragraph with some stretches of it in another colour. */
	void marked(String text, Color colour, Collection<int[]> spans, Color mark)
	{
		final List<int[]> inOrder = new ArrayList<>(spans);
		inOrder.sort((a, b) -> a[0] - b[0]);
		final List<Run> runs = new ArrayList<>();
		int from = 0;
		for (int[] span : inOrder)
		{
			if (span[0] > from) { runs.add(new Run(text.substring(from, span[0]), colour)); }
			runs.add(new Run(text.substring(span[0], span[1]), mark));
			from = span[1];
		}
		if (from < text.length()) { runs.add(new Run(text.substring(from), colour)); }
		if (!runs.isEmpty()) { said.add(runs); }
	}

	/**
	 * How big it will be drawn, which has to be known to choose where.
	 *
	 * @param least and most how wide it may be; the same twice for exactly that
	 */
	Dimension measure(Graphics2D graphics, int least, int most)
	{
		final FontMetrics metrics = graphics.getFontMetrics();
		if (least != this.least || most != this.most || !metrics.getFont().equals(font)
			|| !metrics.getFontRenderContext().equals(context) || !said.equals(laidOut))
		{
			this.least = least;
			this.most = most;
			font = metrics.getFont();
			context = metrics.getFontRenderContext();
			laidOut = said;
			layOut(metrics);
			shapes = null;
		}
		return new Dimension(width, height);
	}

	/** @param least and most as for {@link #measure} */
	Dimension draw(Graphics2D graphics, int least, int most, Color accent)
	{
		final Dimension size = measure(graphics, least, most);
		final FontMetrics metrics = graphics.getFontMetrics();
		if (shapes == null || done != shapesDone || !accent.equals(shapesAccent))
		{
			shapes = shapes(metrics, accent);
			shapesAccent = accent;
			shapesDone = done;
		}
		graphics.drawImage(shapes, 0, 0, null);

		final int base = PAD + metrics.getAscent();
		final int left = PAD + face(metrics) + GAP + 1;
		final int right = width - PAD - metrics.stringWidth(count);
		words(graphics, shorten(title, metrics, right - left - GAP), left, base, accent);
		words(graphics, count, right, base, Look.MIST);
		for (Spot spot : spots) { words(graphics, spot.run.text, spot.x, spot.baseline, spot.run.colour); }
		return size;
	}

	/** The box is thin enough to see the game through, so the words carry a shadow. */
	private static void words(Graphics2D graphics, String text, int x, int baseline, Color colour)
	{
		graphics.setColor(Color.BLACK);
		graphics.drawString(text, x + 1, baseline + 1);
		graphics.setColor(colour);
		graphics.drawString(text, x, baseline);
	}

	/** Everything but the words. */
	private BufferedImage shapes(FontMetrics metrics, Color accent)
	{
		final BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		final Graphics2D canvas = image.createGraphics();
		final Graphics2D g = Look.smooth(canvas);
		canvas.dispose();
		g.setColor(Look.fade(Look.NIGHT, BACK_ALPHA));
		g.fillRoundRect(0, 0, width, height, ARC, ARC);
		// How far through the bank, along the bottom edge.
		g.clipRect(0, height - BAR, width, BAR);
		g.setColor(Look.LINE);
		g.fillRoundRect(0, 0, width, height, ARC, ARC);
		g.clipRect(0, height - BAR, (int) Math.round(width * done), BAR);
		g.setColor(accent);
		g.fillRoundRect(0, 0, width, height, ARC, ARC);
		g.setClip(null);
		Penguin.face(g, PAD - 1, PAD - 1, face(metrics));
		g.dispose();
		return image;
	}

	private static int face(FontMetrics metrics)
	{
		return metrics.getAscent() + 2;
	}

	private void layOut(FontMetrics metrics)
	{
		long pixels = 0;
		for (List<Run> paragraph : said)
		{
			for (Run run : paragraph) { pixels += metrics.stringWidth(run.text); }
		}
		width = BoxPlacer.widthFor(pixels, metrics.getHeight(), least, most);
		spots.clear();
		int y = PAD + face(metrics) + GAP;
		for (List<Run> paragraph : said)
		{
			y = flow(paragraph, metrics, y) + GAP;
		}
		height = y + PAD - GAP + BAR;
	}

	/** Greedy word wrap over runs of different colours. Returns where the next line would start. */
	private int flow(List<Run> paragraph, FontMetrics metrics, int from)
	{
		final int across = width - 2 * PAD;
		int y = from;
		int x = 0;
		boolean spaced = false;
		for (List<Run> word : words(paragraph))
		{
			int wide = 0;
			for (Run piece : word) { wide += metrics.stringWidth(piece.text); }
			final int space = spaced ? metrics.charWidth(' ') : 0;
			if (x > 0 && x + space + wide > across)
			{
				y += metrics.getHeight();
				x = 0;
			}
			else
			{
				x += space;
			}
			for (Run piece : word)
			{
				// Only a web address is ever wider than the whole box.
				final String shown = shorten(piece.text, metrics, across - x);
				place(new Run(shown, piece.colour), PAD + x, y + metrics.getAscent(), metrics);
				x += metrics.stringWidth(shown);
			}
			spaced = true;
		}
		return y + metrics.getHeight();
	}

	/** Joined to the words before it when they are on the same line in the same colour: fewer to draw. */
	private void place(Run run, int x, int baseline, FontMetrics metrics)
	{
		final Spot last = spots.isEmpty() ? null : spots.get(spots.size() - 1);
		if (last != null && last.baseline == baseline && last.run.colour.equals(run.colour))
		{
			final int end = last.x + metrics.stringWidth(last.run.text);
			final String between = x > end ? " " : "";
			spots.set(spots.size() - 1,
				new Spot(new Run(last.run.text + between + run.text, run.colour), last.x, baseline));
			return;
		}
		spots.add(new Spot(run, x, baseline));
	}

	/** Each word is in pieces where it changes colour half way, as "Coins," does at its comma. */
	private static List<List<Run>> words(List<Run> paragraph)
	{
		final List<List<Run>> words = new ArrayList<>();
		List<Run> word = new ArrayList<>();
		for (Run run : paragraph)
		{
			int from = 0;
			for (int i = 0; i <= run.text.length(); i++)
			{
				final boolean end = i == run.text.length();
				if (!end && !Character.isWhitespace(run.text.charAt(i))) { continue; }
				if (i > from) { word.add(new Run(run.text.substring(from, i), run.colour)); }
				from = i + 1;
				if (!end && !word.isEmpty())
				{
					words.add(word);
					word = new ArrayList<>();
				}
			}
		}
		if (!word.isEmpty()) { words.add(word); }
		return words;
	}

	private static String shorten(String text, FontMetrics metrics, int across)
	{
		if (metrics.stringWidth(text) <= across) { return text; }
		int end = text.length();
		while (end > 0 && metrics.stringWidth(text.substring(0, end) + "...") > across) { end--; }
		return end == 0 ? "" : text.substring(0, end).trim() + "...";
	}
}
