package com.b0atyguide.overlay;

import static org.junit.Assert.*;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import org.junit.Test;

/** Yes is only ever marked for the item the step says to be rid of. */
public class DestroyPromptTest
{
	private static Step step(String json)
	{
		return new Gson().fromJson(json.replace('\'', '"'), Step.class);
	}

	@Test
	public void onlyWhatTheStepSaysToDestroyOrDrop()
	{
		final Step destroy = step("{'text':'Destroy the lamp.','inventoryAction':{'kind':'interact','highlightIds':[23072]}}");
		assertTrue(InterfaceOverlay.isToBeDestroyed(destroy, 23072));
		assertFalse(InterfaceOverlay.isToBeDestroyed(destroy, 995));
		assertFalse("a lamp to use is not one to destroy", InterfaceOverlay.isToBeDestroyed(
			step("{'text':'Use lamp on Herblore','inventoryAction':{'kind':'interact','highlightIds':[23072]}}"), 23072));
		assertTrue(InterfaceOverlay.isToBeDestroyed(step("{'text':'Drop it','drops':[{'name':'Key','ids':[788]}]}"), 788));
		assertFalse(InterfaceOverlay.isToBeDestroyed(null, 23072));
	}
}
