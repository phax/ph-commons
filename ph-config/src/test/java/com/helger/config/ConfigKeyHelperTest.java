/*
 * Copyright (C) 2014-2026 Philip Helger (www.helger.com)
 * philip[at]helger[dot]com
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.helger.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Random;
import java.util.regex.Pattern;

import org.junit.Test;

/**
 * Test class for class {@link ConfigKeyHelper}.
 *
 * @author Philip Helger
 */
public final class ConfigKeyHelperTest
{
  @Test
  public void testIsValidKey ()
  {
    assertTrue (ConfigKeyHelper.isValidKey ("a"));
    assertTrue (ConfigKeyHelper.isValidKey ("ui.help.extended"));
    assertTrue (ConfigKeyHelper.isValidKey ("datatables.page-size"));
    assertTrue (ConfigKeyHelper.isValidKey ("smp.backend"));
    assertTrue (ConfigKeyHelper.isValidKey ("x_int"));
    assertTrue (ConfigKeyHelper.isValidKey ("a.0.-._"));
    assertTrue (ConfigKeyHelper.isValidKey ("a".repeat (ConfigKeyHelper.KEY_MAX_LENGTH)));

    assertFalse (ConfigKeyHelper.isValidKey (null));
    assertFalse (ConfigKeyHelper.isValidKey (""));
    assertFalse (ConfigKeyHelper.isValidKey ("a".repeat (ConfigKeyHelper.KEY_MAX_LENGTH + 1)));
    assertFalse (ConfigKeyHelper.isValidKey ("A"));
    assertFalse (ConfigKeyHelper.isValidKey ("ui.Help"));
    assertFalse (ConfigKeyHelper.isValidKey (" a"));
    assertFalse (ConfigKeyHelper.isValidKey ("a "));
    assertFalse (ConfigKeyHelper.isValidKey ("0a"));
    assertFalse (ConfigKeyHelper.isValidKey ("_a"));
    assertFalse (ConfigKeyHelper.isValidKey ("-a"));
    assertFalse (ConfigKeyHelper.isValidKey (".a"));
    assertFalse (ConfigKeyHelper.isValidKey ("a."));
    assertFalse (ConfigKeyHelper.isValidKey ("a..b"));
    assertFalse (ConfigKeyHelper.isValidKey ("a.b c"));
    assertFalse (ConfigKeyHelper.isValidKey ("a.$count"));
    assertFalse (ConfigKeyHelper.isValidKey ("ä"));
  }

  @Test
  public void testIsValidKeyMatchesRegEx ()
  {
    final Pattern aPattern = Pattern.compile (ConfigKeyHelper.KEY_REGEX);
    final String sAlphabet = "az09_-.A $";
    final Random aRandom = new Random (69);
    for (int nRun = 0; nRun < 100_000; ++nRun)
    {
      final int nLen = aRandom.nextInt (8);
      final StringBuilder aSB = new StringBuilder (nLen);
      for (int nIndex = 0; nIndex < nLen; ++nIndex)
        aSB.append (sAlphabet.charAt (aRandom.nextInt (sAlphabet.length ())));
      final String sKey = aSB.toString ();
      assertTrue ("Key '" + sKey + "'", aPattern.matcher (sKey).matches () == ConfigKeyHelper.isValidKey (sKey));
    }
  }

  @Test
  public void testGetUnifiedKey ()
  {
    assertEquals ("ui.help.extended", ConfigKeyHelper.getUnifiedKey ("ui.help.extended"));
    assertEquals ("ui.help.extended", ConfigKeyHelper.getUnifiedKey ("  UI.Help.Extended\t"));
    assertEquals ("x_int", ConfigKeyHelper.getUnifiedKey ("X_INT"));

    assertNull (ConfigKeyHelper.getUnifiedKey (null));
    assertNull (ConfigKeyHelper.getUnifiedKey (""));
    assertNull (ConfigKeyHelper.getUnifiedKey ("   "));
    assertNull (ConfigKeyHelper.getUnifiedKey ("a..b"));
    assertNull (ConfigKeyHelper.getUnifiedKey ("a b"));
    assertNull (ConfigKeyHelper.getUnifiedKey ("a".repeat (ConfigKeyHelper.KEY_MAX_LENGTH + 1)));
    // Trimming happens before the length check
    assertEquals ("a".repeat (ConfigKeyHelper.KEY_MAX_LENGTH),
                  ConfigKeyHelper.getUnifiedKey (" " + "a".repeat (ConfigKeyHelper.KEY_MAX_LENGTH) + " "));
  }

  @Test
  public void testGetUnifiedKeyOrThrow ()
  {
    assertEquals ("smp.backend", ConfigKeyHelper.getUnifiedKeyOrThrow ("SMP.Backend"));
    try
    {
      ConfigKeyHelper.getUnifiedKeyOrThrow ("smp..backend");
      fail ();
    }
    catch (final IllegalArgumentException ex)
    {
      // expected
    }
    try
    {
      ConfigKeyHelper.getUnifiedKeyOrThrow (null);
      fail ();
    }
    catch (final IllegalArgumentException ex)
    {
      // expected
    }
  }

  @Test
  public void testWarnOnceOnInvalidKey ()
  {
    // Valid and empty keys never warn
    assertFalse (ConfigKeyHelper.warnOnceOnInvalidKey ("config-key-helper-test.valid", "test"));
    assertFalse (ConfigKeyHelper.warnOnceOnInvalidKey (null, "test"));
    assertFalse (ConfigKeyHelper.warnOnceOnInvalidKey ("", "test"));

    // Only differs in case - never warns
    assertFalse (ConfigKeyHelper.warnOnceOnInvalidKey ("ConfigKeyHelperTest.Mixed", "test"));
    assertFalse (ConfigKeyHelper.warnOnceOnInvalidKey ("http.useDNSClientCache", "test"));

    // Not trimmed - only once
    assertTrue (ConfigKeyHelper.warnOnceOnInvalidKey (" config-key-helper-test.untrimmed ", "test"));
    assertFalse (ConfigKeyHelper.warnOnceOnInvalidKey (" config-key-helper-test.untrimmed ", "test"));

    // Invalid - only once
    assertTrue (ConfigKeyHelper.warnOnceOnInvalidKey ("config-key-helper-test..invalid", "test"));
    assertFalse (ConfigKeyHelper.warnOnceOnInvalidKey ("config-key-helper-test..invalid", "other"));
  }

  @Test
  public void testIsValidValueLength ()
  {
    assertEquals (4_194_304, ConfigKeyHelper.VALUE_MAX_LENGTH);
    assertTrue (ConfigKeyHelper.isValidValueLength (null));
    assertTrue (ConfigKeyHelper.isValidValueLength (""));
    assertTrue (ConfigKeyHelper.isValidValueLength ("x".repeat (ConfigKeyHelper.VALUE_MAX_LENGTH)));
    assertFalse (ConfigKeyHelper.isValidValueLength ("x".repeat (ConfigKeyHelper.VALUE_MAX_LENGTH + 1)));
  }

  @Test
  public void testWarnOnceOnTooLongValue ()
  {
    final String sMaxValue = "x".repeat (ConfigKeyHelper.VALUE_MAX_LENGTH);
    final String sTooLongValue = sMaxValue + "x";

    // Not too long or no key - never warns
    assertFalse (ConfigKeyHelper.warnOnceOnTooLongValue ("config-key-helper-test.value", null, "test"));
    assertFalse (ConfigKeyHelper.warnOnceOnTooLongValue ("config-key-helper-test.value", sMaxValue, "test"));
    assertFalse (ConfigKeyHelper.warnOnceOnTooLongValue (null, sTooLongValue, "test"));
    assertFalse (ConfigKeyHelper.warnOnceOnTooLongValue ("", sTooLongValue, "test"));

    // Too long - only once per key
    assertTrue (ConfigKeyHelper.warnOnceOnTooLongValue ("config-key-helper-test.value", sTooLongValue, "test"));
    assertFalse (ConfigKeyHelper.warnOnceOnTooLongValue ("config-key-helper-test.value", sTooLongValue, "other"));

    // Independent of the key warning
    assertTrue (ConfigKeyHelper.warnOnceOnInvalidKey ("config-key-helper-test..long-value", "test"));
    assertTrue (ConfigKeyHelper.warnOnceOnTooLongValue ("config-key-helper-test..long-value", sTooLongValue, "test"));
  }
}
