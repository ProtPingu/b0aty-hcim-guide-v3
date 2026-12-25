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
package com.b0atyguide.look;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

/**
 * The penguin that marks where you are, in a hardcore's red helm.
 *
 * <p>Drawn rather than loaded, so it is sharp at every size it is used at. The
 * icon files are pictures of the same drawing.
 */
public final class Penguin
{
	private static final Color COAT = new Color(0x26394C);
	private static final Color COAT_EDGE = new Color(0x4A6580);
	private static final Color BELLY = new Color(0xF4F9FC);
	private static final Color EYE = new Color(0x10181F);
	private static final Color HELM = new Color(0xD23B45);
	private static final Color HELM_DARK = new Color(0x8E2029);
	private static final Color BEAK = Look.BEAK;

	private Penguin()
	{
	}

	/** The face, filling a square. */
	public static void face(Graphics graphics, double x, double y, double size)
	{
		final Graphics2D g = Look.smooth(graphics);
		try
		{
			g.translate(x, y);
			g.scale(size / 100, size / 100);
			final Shape head = new Ellipse2D.Double(6, 8, 88, 88);
			g.setColor(COAT);
			g.fill(head);

			final Area cheeks = new Area(new Ellipse2D.Double(14, 34, 42, 46));
			cheeks.add(new Area(new Ellipse2D.Double(44, 34, 42, 46)));
			cheeks.add(new Area(new Ellipse2D.Double(20, 50, 60, 42)));
			g.setColor(BELLY);
			g.fill(cheeks);

			g.setColor(EYE);
			g.fill(new Ellipse2D.Double(27, 47, 13, 16));
			g.fill(new Ellipse2D.Double(60, 47, 13, 16));

			final Path2D beak = new Path2D.Double();
			beak.moveTo(36, 65);
			beak.quadTo(50, 55, 64, 65);
			beak.quadTo(50, 86, 36, 65);
			g.setColor(BEAK);
			g.fill(beak);

			final Area dome = new Area(new Ellipse2D.Double(2, 2, 96, 96));
			dome.intersect(new Area(new Rectangle2D.Double(0, 0, 100, 38)));
			g.setColor(HELM);
			g.fill(dome);
			g.setColor(HELM_DARK);
			g.fill(new RoundRectangle2D.Double(2, 32, 96, 10, 8, 8));
			g.fill(new RoundRectangle2D.Double(45, 32, 10, 24, 6, 6));

			g.setStroke(new BasicStroke(4));
			g.setColor(COAT_EDGE);
			g.draw(new Arc2D.Double(6, 8, 88, 88, 185, 170, Arc2D.OPEN));
		}
		finally
		{
			g.dispose();
		}
	}

	/** How long the sliding one is for its height. */
	public static double slideWidth(double height)
	{
		return height * 1.9;
	}

	/** On its belly, heading right. */
	public static void slide(Graphics graphics, double x, double y, double height)
	{
		final Graphics2D g = Look.smooth(graphics);
		try
		{
			g.translate(x, y);
			g.scale(height / 100, height / 100);
			g.setColor(BEAK);
			g.fill(new Ellipse2D.Double(0, 52, 34, 16));
			g.fill(new Ellipse2D.Double(2, 72, 32, 16));

			final Shape body = new Ellipse2D.Double(16, 30, 130, 66);
			g.setColor(COAT);
			g.fill(body);
			final Area belly = new Area(new Ellipse2D.Double(24, 60, 130, 52));
			belly.intersect(new Area(body));
			g.setColor(BELLY);
			g.fill(belly);

			final Path2D beak = new Path2D.Double();
			beak.moveTo(160, 38);
			beak.lineTo(190, 50);
			beak.lineTo(158, 58);
			beak.closePath();
			g.setColor(BEAK);
			g.fill(beak);
			g.setColor(COAT);
			g.fill(new Ellipse2D.Double(98, 6, 72, 72));
			g.setColor(BELLY);
			g.fill(new Ellipse2D.Double(126, 30, 40, 42));
			g.setColor(EYE);
			g.fill(new Ellipse2D.Double(142, 38, 12, 14));

			final Area dome = new Area(new Ellipse2D.Double(94, 0, 80, 80));
			dome.intersect(new Area(new Rectangle2D.Double(90, 0, 90, 28)));
			g.setColor(HELM);
			g.fill(dome);
			g.setColor(HELM_DARK);
			g.fill(new RoundRectangle2D.Double(96, 24, 78, 9, 8, 8));

			// A flipper held back.
			final Path2D flipper = new Path2D.Double();
			flipper.moveTo(100, 52);
			flipper.quadTo(66, 36, 44, 18);
			flipper.quadTo(60, 56, 92, 64);
			flipper.closePath();
			g.setColor(COAT_EDGE);
			g.fill(flipper);
		}
		finally
		{
			g.dispose();
		}
	}
}
