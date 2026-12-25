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

import com.b0atyguide.look.Look;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import javax.swing.JPanel;

/** A panel with round corners, and an outline when it has one. */
class Slab extends JPanel
{
	private static final int ARC = 12;

	private Color fill;
	private Color edge;

	Slab(LayoutManager layout, Color fill)
	{
		super(layout);
		this.fill = fill;
		setOpaque(false);
	}

	void setFill(Color fill)
	{
		if (this.fill == fill) { return; }
		this.fill = fill;
		repaint();
	}

	/** Null for none. */
	void setEdge(Color edge)
	{
		if (this.edge == edge) { return; }
		this.edge = edge;
		repaint();
	}

	@Override
	protected void paintComponent(Graphics graphics)
	{
		if (fill == null && edge == null) { return; }
		final Graphics2D g = Look.smooth(graphics);
		if (fill != null)
		{
			g.setColor(fill);
			g.fillRoundRect(0, 0, getWidth(), getHeight(), ARC, ARC);
		}
		if (edge != null)
		{
			g.setColor(edge);
			g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
		}
		g.dispose();
	}
}
