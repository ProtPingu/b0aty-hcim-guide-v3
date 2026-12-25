package com.b0atyguide.bank;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.Test;

public class ShiftAmountTest
{
	private static final List<String> SHOP = List.of("Cancel", "Examine", "Buy 50", "Buy 10", "Buy 5", "Buy 1", "Value");
	private static final List<String> BANK = List.of("Cancel", "Examine", "Withdraw-All-but-1", "Withdraw-All", "Withdraw-X",
		"Withdraw-10", "Withdraw-5", "Withdraw-1");

	private static String shop(int left)
	{
		final int at = ShiftAmount.pick(SHOP, left, ShiftAmount::bought);
		return at < 0 ? "" : SHOP.get(at);
	}

	private static String bank(int left, int banked, int room)
	{
		final int at = ShiftAmount.pick(BANK, left, option -> WithdrawLimit.asked(option, banked, room));
		return at < 0 ? "" : BANK.get(at);
	}

	@Test
	public void theBiggestThatIsNotTooMany()
	{
		assertEquals("Buy 50", shop(200));
		assertEquals("Buy 50", shop(50));
		assertEquals("Buy 10", shop(49));
		assertEquals("Buy 5", shop(8));
		assertEquals("Buy 1", shop(3));
		assertEquals("nothing left, so the click stays as it was", "", shop(0));
	}

	@Test
	public void theBankTakesAllOnlyWhenAllIsNotTooMany()
	{
		assertEquals("Withdraw-1", bank(1, 500, 28));
		assertEquals("Withdraw-5", bank(8, 500, 28));
		assertEquals("Withdraw-All", bank(454, 454, 28000));
		assertEquals("typed once instead of 45 clicks", "Withdraw-X", bank(454, 9000, Integer.MAX_VALUE));
		assertEquals("", bank(0, 9000, 28));
	}

	@Test
	public void whatIsLeftInTheShopGoesByWhatWasCounted()
	{
		final Step betty = new Gson().fromJson("{'text':'buy 2x Eye of Newt & 200 mind runes','items':["
			+ "{'name':'Eye of Newt','ids':[221],'count':2},{'name':'mind runes','ids':[558],'count':200}]}", Step.class);
		assertEquals(200, ShopOverlay.left(betty, Collections.emptyMap(), Collections.emptyMap(), 558));
		assertEquals(2, ShopOverlay.left(betty, Map.of(558, 120), Collections.emptyMap(), 221));
		assertEquals(80, ShopOverlay.left(betty, Map.of(558, 120), Collections.emptyMap(), 558));
		assertEquals(0, ShopOverlay.left(betty, Collections.emptyMap(), Collections.emptyMap(), 12736));
	}

	@Test
	public void theAmountIsOfferedOnlyWhenTheBankAsksForOne()
	{
		assertTrue(AmountBox.isAsking("Withdraw-X"));
		assertFalse(AmountBox.isAsking("Withdraw-454"));
		assertFalse(AmountBox.isAsking("Deposit-X"));
		assertTrue(AmountBox.isAmount("Enter amount:"));
		assertFalse(AmountBox.isAmount("Show items whose names contain the following text:"));
	}

	@Test
	public void quickClicksAreCountedBeforeTheBagFills()
	{
		final BankHelper.JustTook clicks = new BankHelper.JustTook();
		clicks.took(558, 50, -200, 10);
		assertEquals(150, -clicks.counted(558, -200, 10));
		clicks.took(558, 50, -150, 10);
		assertEquals(100, -clicks.counted(558, -200, 11));
		assertEquals("they arrived", 100, -clicks.counted(558, -100, 12));
		assertEquals("the shop had none left", 200, -clicks.counted(558, -200, 20));
	}
}
