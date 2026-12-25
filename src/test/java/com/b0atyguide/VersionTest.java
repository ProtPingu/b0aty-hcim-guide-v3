package com.b0atyguide;

import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.Test;

/** A bug report says which version it is from, so that has to be the real one. */
public class VersionTest
{
	@Test
	public void isTheOneBeingBuilt() throws Exception
	{
		final String build = new String(Files.readAllBytes(Paths.get("build.gradle")), StandardCharsets.UTF_8);
		assertTrue(build.contains("version = '" + B0atyGuidePlugin.VERSION + "'"));
	}
}
