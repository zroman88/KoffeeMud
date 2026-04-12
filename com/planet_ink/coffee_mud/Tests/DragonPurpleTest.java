package com.planet_ink.coffee_mud.Tests;
import com.planet_ink.coffee_mud.core.interfaces.*;
import com.planet_ink.coffee_mud.core.*;
import com.planet_ink.coffee_mud.core.CMath.*;
import com.planet_ink.coffee_mud.core.collections.*;
import com.planet_ink.coffee_mud.core.exceptions.*;
import com.planet_ink.coffee_mud.Abilities.interfaces.*;
import com.planet_ink.coffee_mud.Areas.interfaces.*;
import com.planet_ink.coffee_mud.Behaviors.interfaces.*;
import com.planet_ink.coffee_mud.CharClasses.interfaces.*;
import com.planet_ink.coffee_mud.Commands.interfaces.*;
import com.planet_ink.coffee_mud.Common.interfaces.*;
import com.planet_ink.coffee_mud.Exits.interfaces.*;
import com.planet_ink.coffee_mud.Items.interfaces.*;
import com.planet_ink.coffee_mud.Libraries.interfaces.*;
import com.planet_ink.coffee_mud.Locales.interfaces.*;
import com.planet_ink.coffee_mud.MOBS.interfaces.*;
import com.planet_ink.coffee_mud.MOBS.Dragon;
import com.planet_ink.coffee_mud.Races.interfaces.*;
import com.planet_ink.coffee_mud.WebMacros.interfaces.*;
import com.planet_ink.coffee_web.http.HTTPMethod;
import com.planet_ink.coffee_web.http.MultiPartData;
import com.planet_ink.coffee_web.interfaces.HTTPRequest;

import java.io.*;
import java.net.*;
import java.text.*;
import java.util.*;

/*
Copyright 2024-2026 Bo Zimmerman

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

	   http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
*/
public class DragonPurpleTest extends StdTest
{
	@Override
	public String ID()
	{
		return "DragonPurpleTest";
	}

	@Override
	public String[] getTestGroups()
	{
		return new String[] {"info_all"};
	}

	@Override
	public String doTest(final MOB mob, final int metaFlags, final String what, final List<String> commands)
	{
		// Test 1: PURPLE constant equals 10
		if(Dragon.PURPLE != 10)
			return "Fail: Dragon.PURPLE should be 10, got " + Dragon.PURPLE;

		// Test 2: DRAGONCOLORCOUNT equals 11
		if(Dragon.DRAGONCOLORCOUNT != 11)
			return "Fail: Dragon.DRAGONCOLORCOUNT should be 11, got " + Dragon.DRAGONCOLORCOUNT;

		// Test 3: Create a purple dragon and verify color description
		final Dragon purpleDragon = new Dragon(Dragon.PURPLE);
		try
		{
			if(purpleDragon.name() == null || !purpleDragon.name().contains("Purple"))
				return "Fail: Purple dragon name should contain 'Purple', got '" + purpleDragon.name() + "'";

			// Test 4: Verify STAT_SAVE_UNDEAD is boosted by +100
			final int undeadSave = purpleDragon.charStats().getStat(CharStats.STAT_SAVE_UNDEAD);
			if(undeadSave < 100)
				return "Fail: Purple dragon STAT_SAVE_UNDEAD should be >= 100, got " + undeadSave;

			// Test 5: Verify Dragonbreath resolves PURPLE to 'u' breath type
			final Ability breath = CMClass.getAbility("Dragonbreath");
			if(breath != null)
			{
				// The dragonbreath getBreathColor resolves mob name containing "Purple" to 'u'
				// We verify the DragonColors array contains the PURPLE entry
				// by checking that a mob named "Purple Dragon" gets the undead breath
				final MOB testMob = CMClass.getMOB("StdMOB");
				try
				{
					testMob.setName("Purple Dragon");
					testMob.baseCharStats().setMyRace(CMClass.getRace("Dragon"));
					testMob.recoverCharStats();
					breath.setInvoker(testMob);
					// The breath ability should recognize "Purple" in the mob name
					// and map it to the 'u' (undead) breath type via the DragonColors array
					final long flags = breath.flags();
					if((flags & Ability.FLAG_UNHOLY) == 0)
						return "Fail: Dragonbreath for Purple dragon should have FLAG_UNHOLY";
				}
				finally
				{
					testMob.destroy();
				}
			}
		}
		finally
		{
			purpleDragon.destroy();
		}

		// Test 6: Verify existing colors are unaffected
		final int[] expectedConstants = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9};
		final String[] expectedNames = {"White", "Black", "Blue", "Green", "Red", "Brass", "Copper", "Bronze", "Silver", "Gold"};
		for(int i = 0; i < expectedConstants.length; i++)
		{
			final Dragon d = new Dragon(expectedConstants[i]);
			try
			{
				if(d.name() == null || !d.name().contains(expectedNames[i]))
					return "Fail: Dragon(" + expectedConstants[i] + ") name should contain '" + expectedNames[i] + "', got '" + d.name() + "'";
			}
			finally
			{
				d.destroy();
			}
		}

		return null;
	}
}
