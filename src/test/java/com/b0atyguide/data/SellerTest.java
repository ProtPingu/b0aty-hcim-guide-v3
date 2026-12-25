package com.b0atyguide.data;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;
import net.runelite.api.coords.WorldPoint;
import org.junit.Test;

public class SellerTest
{
	@Test
	public void aNamesakeOnTheSameSpotSellsItToo()
	{
		final Step.Seller seller = new Gson().fromJson(
			"{'name':'Gerrant (Port Sarim)','ids':[2891],'points':[[3014,3226,0]]}", Step.Seller.class);
		assertTrue(seller.isAt("Gerrant", new WorldPoint(3016, 3224, 0), 15));
		assertFalse("somebody else", seller.isAt("Wydin", new WorldPoint(3014, 3226, 0), 15));
		assertFalse("too far", seller.isAt("Gerrant", new WorldPoint(3050, 3226, 0), 15));
		assertFalse("upstairs", seller.isAt("Gerrant", new WorldPoint(3014, 3226, 1), 15));
	}
}
