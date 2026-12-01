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
package com.helger.config.value.parser;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import com.helger.base.wrapper.Wrapper;

/**
 * Test class for class {@link ConfigByteSizeParser}.
 *
 * @author Philip Helger
 */
public final class ConfigByteSizeParserTest
{
  private static void _assertValue (final long nExpected, final String sValue)
  {
    final Wrapper <String> aErr = new Wrapper <> ();
    assertEquals (sValue, Long.valueOf (nExpected), ConfigByteSizeParser.parseByteSize (sValue, aErr::set));
    assertFalse (sValue, aErr.isSet ());
  }

  private static void _assertError (final String sValue)
  {
    final Wrapper <String> aErr = new Wrapper <> ();
    assertNull (sValue, ConfigByteSizeParser.parseByteSize (sValue, aErr::set));
    assertNotNull (sValue, aErr.get ());
  }

  @Test
  public void testNullAndBlank ()
  {
    final Wrapper <String> aErr = new Wrapper <> ();
    assertNull (ConfigByteSizeParser.parseByteSize (null, aErr::set));
    assertNull (ConfigByteSizeParser.parseByteSize ("", aErr::set));
    assertNull (ConfigByteSizeParser.parseByteSize ("   ", aErr::set));
    assertNull (ConfigByteSizeParser.parseByteSize ("\t\n  ", aErr::set));
    // null/blank input must NOT invoke the error handler
    assertFalse (aErr.isSet ());
  }

  @Test
  public void testByteUnits ()
  {
    _assertValue (5, "5B");
    _assertValue (5_000L, "5kB");
    _assertValue (5_000L, "5KB");
    _assertValue (5_000_000L, "5MB");
    _assertValue (5_000_000_000L, "5GB");
    _assertValue (5_000_000_000_000L, "5TB");
    _assertValue (5_000_000_000_000_000L, "5PB");
    _assertValue (5L << 10, "5KiB");
    _assertValue (5L << 20, "5MiB");
    _assertValue (5L << 30, "5GiB");
    _assertValue (5L << 40, "5TiB");
    _assertValue (5L << 50, "5PiB");
    _assertValue (0, "0B");
  }

  @Test
  public void testBitUnits ()
  {
    _assertValue (1, "8b");
    _assertValue (1_000L, "8kb");
    _assertValue (1_000_000L, "8Mb");
    _assertValue (1_000_000_000L, "8Gb");
    _assertValue (1_000_000_000_000L, "8Tb");
    _assertValue (1_000_000_000_000_000L, "8Pb");
    _assertValue (1L << 10, "8Kib");
    _assertValue (1L << 20, "8Mib");
    _assertValue (1L << 30, "8Gib");
    _assertValue (1L << 40, "8Tib");
    _assertValue (1L << 50, "8Pib");
    _assertValue (12_500_000L, "100Mb");
    // Rounded down to whole bytes
    _assertValue (0, "7b");
    _assertValue (1, "15b");
  }

  @Test
  public void testCaseSensitive ()
  {
    _assertError ("5mb");
    _assertError ("5gb");
    _assertError ("5Kb");
    _assertError ("5kiB");
    _assertError ("5MIB");
    _assertError ("5mib");
    _assertError ("5tb");
    _assertError ("5pb");
  }

  @Test
  public void testBareNumber ()
  {
    _assertValue (1024, "1024");
    _assertValue (1024, "  1024  ");
    _assertValue (1024, "+1024");
    _assertValue (1, "1.9");
    // Only allowed as the only segment
    _assertError ("1024 1024");
    _assertError ("1GB 5");
    _assertError ("5 1GB");
    _assertError ("5!");
  }

  @Test
  public void testDecimals ()
  {
    _assertValue (1_500_000_000L, "1.5GB");
    _assertValue (3L << 29, "1.5GiB");
    _assertValue (512, "0.5KiB");
    _assertValue (1, "1.5B");
    _assertValue (1, "1.999B");
    _assertValue (0, "0.0001kB");
    // Rounding is applied on the total, not per segment
    _assertValue (1, "0.5B 0.5B");
    _assertValue (1, "4b 4b");
    // Lots of fraction digits
    _assertValue (1_234_567_891L, "1.234567891234567891GB");

    _assertError ("1.GB");
    _assertError (".5GB");
    _assertError ("1..5GB");
    _assertError ("1.5.5GB");
    _assertError ("1,5GB");
    _assertError ("1e3B");
  }

  @Test
  public void testCompound ()
  {
    _assertValue (3L << 29, "1GiB 512MiB");
    _assertValue (3L << 29, "1GiB512MiB");
    _assertValue (3L << 29, "1 GiB + 512 MiB");
    _assertValue (3L << 29, "  1GiB\t+512MiB  ");
    _assertValue (1_000_000_001L, "1GB + 1B");
    _assertValue (3, "1B 1B 1B");
    _assertValue (3, "1B1B1B");
    _assertValue (1_000_000 + 1, "1MB 8b");
  }

  @Test
  public void testSigns ()
  {
    _assertValue (5, "+5B");
    _assertValue (5, "+ 5B");
    _assertValue (0, "+0B");

    // Negative values are not supported
    _assertError ("-5B");
    _assertError ("-0B");
    _assertError ("5B -1B");
    _assertError ("- 5B");
    _assertError ("-1024");

    // Only one sign per segment
    _assertError ("++5B");
    _assertError ("+-5B");

    // Trailing sign
    _assertError ("5B +");
    _assertError ("+");
  }

  @Test
  public void testNoErrorHandler ()
  {
    // Must not throw NPE when error handler is null and input is malformed
    assertNull (ConfigByteSizeParser.parseByteSize ("nonsense", null));
    assertNull (ConfigByteSizeParser.parseByteSize ("5x", null));
    assertNull (ConfigByteSizeParser.parseByteSize ("5x"));
    assertEquals (Long.valueOf (5), ConfigByteSizeParser.parseByteSize ("5B"));
  }

  @Test
  public void testParseErrorsInvokeHandler ()
  {
    // Unknown unit
    _assertError ("5x");
    _assertError ("5Byte");
    _assertError ("5EB");
    // Unit without number
    _assertError ("MB");
    // Trailing garbage after a valid segment
    _assertError ("5B!");
    // Crap only is rejected
    _assertError (" phi lip ");
    // Non-ASCII digits are rejected
    _assertError ("٥B");
  }

  @Test
  public void testOverflow ()
  {
    _assertValue (Long.MAX_VALUE, "9223372036854775807B");
    _assertValue (Long.MAX_VALUE, "9223372036854775807.9B");
    _assertError ("9223372036854775808B");
    _assertError ("9223372036854775807B +1B");
    _assertError ("99999999999999999999999999999999999999PiB");
    // 8 EiB does not fit into a long
    _assertError ("8192PiB");
    _assertValue (8191L << 50, "8191PiB");
  }

  @Test
  public void testMaxLength ()
  {
    // Exactly MAX_VALUE_LENGTH characters is still valid
    final StringBuilder aBoundary = new StringBuilder ();
    while (aBoundary.length () + 2 <= ConfigByteSizeParser.MAX_VALUE_LENGTH)
      aBoundary.append ("1B");
    // Pad with whitespace to exactly MAX_VALUE_LENGTH if needed
    while (aBoundary.length () < ConfigByteSizeParser.MAX_VALUE_LENGTH)
      aBoundary.insert (0, ' ');
    assertEquals (ConfigByteSizeParser.MAX_VALUE_LENGTH, aBoundary.length ());
    assertNotNull (ConfigByteSizeParser.parseByteSize (aBoundary.toString ()));

    // One character beyond the limit must be rejected
    final String sTooLong = "0".repeat (ConfigByteSizeParser.MAX_VALUE_LENGTH) + "B";
    assertEquals (ConfigByteSizeParser.MAX_VALUE_LENGTH + 1, sTooLong.length ());
    _assertError (sTooLong);

    // Even pure whitespace beyond the limit is rejected (no expensive trim is performed first)
    final String sLongBlank = " ".repeat (ConfigByteSizeParser.MAX_VALUE_LENGTH + 1);
    final Wrapper <String> aErr = new Wrapper <> ();
    assertNull (ConfigByteSizeParser.parseByteSize (sLongBlank, aErr::set));
    assertTrue (aErr.isSet ());
  }
}
