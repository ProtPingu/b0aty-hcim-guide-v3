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

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** The plugin's own colours and type, shared by the sidebar and what is drawn over the game. */
public final class Look
{
	/** Behind everything. */
	public static final Color NIGHT = new Color(0x0D141C);
	/** What lies on it: banks, the search box, the step you are on. */
	public static final Color FLOE = new Color(0x17222D);
	public static final Color FLOE_HOVER = new Color(0x20303E);
	/** The part of the route still to walk, and outlines. */
	public static final Color LINE = new Color(0x34495A);
	public static final Color SNOW = new Color(0xEAF2F7);
	public static final Color MIST = new Color(0x93A7B6);
	/** Where you are, and what to press. */
	public static final Color ICE = new Color(0x5CE1F0);
	/** Still to get. */
	public static final Color BEAK = new Color(0xFFA24A);
	public static final Color DONE = new Color(0x4FB58A);
	/** Text of a step that is behind you. */
	public static final Color PAST = new Color(0x71879A);

	private static final String FACE = face();

	private Look()
	{
	}

	/** Windows' own reading face where there is one, else whatever the system reads with. */
	private static String face()
	{
		final String wanted = "Segoe UI";
		return wanted.equals(new Font(wanted, Font.PLAIN, 12).getFamily()) ? wanted : Font.SANS_SERIF;
	}

	public static Font font(int size)
	{
		return new Font(FACE, Font.PLAIN, Math.max(size, 9));
	}

	public static Font bold(int size)
	{
		return new Font(FACE, Font.BOLD, Math.max(size, 9));
	}

	/** A copy to draw smooth shapes with. The caller disposes of it. */
	public static Graphics2D smooth(Graphics graphics)
	{
		final Graphics2D copy = (Graphics2D) graphics.create();
		copy.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		copy.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
		return copy;
	}

	public static Color fade(Color colour, int alpha)
	{
		return new Color(colour.getRed(), colour.getGreen(), colour.getBlue(), alpha);
	}
}
