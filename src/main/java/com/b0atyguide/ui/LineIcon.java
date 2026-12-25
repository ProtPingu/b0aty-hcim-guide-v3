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
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import javax.swing.Icon;

/** The small line drawings of the sidebar. */
class LineIcon implements Icon
{
	enum Kind { SEARCH, DOWN, UP, RIGHT }

	private final Kind kind;
	private final int size;
	private final Color colour;

	LineIcon(Kind kind, int size, Color colour)
	{
		this.kind = kind;
		this.size = size;
		this.colour = colour;
	}

	@Override
	public void paintIcon(Component c, Graphics graphics, int x, int y)
	{
		final Graphics2D g = Look.smooth(graphics);
		g.translate(x, y);
		g.scale(size / 12.0, size / 12.0);
		g.setColor(colour);
		g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		final Path2D path = new Path2D.Double();
		switch (kind)
		{
			case SEARCH:
				g.drawOval(1, 1, 7, 7);
				path.moveTo(7.4, 7.4);
				path.lineTo(11, 11);
				break;
			case DOWN:
				path.moveTo(2, 4);
				path.lineTo(6, 8);
				path.lineTo(10, 4);
				break;
			case UP:
				path.moveTo(2, 8);
				path.lineTo(6, 4);
				path.lineTo(10, 8);
				break;
			default:
				path.moveTo(4, 2);
				path.lineTo(8, 6);
				path.lineTo(4, 10);
				break;
		}
		g.draw(path);
		g.dispose();
	}

	@Override
	public int getIconWidth() { return size; }

	@Override
	public int getIconHeight() { return size; }
}
