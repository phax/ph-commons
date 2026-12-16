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
package com.helger.base.log;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Test class for class {@link LogEscapeHelper}.
 *
 * @author Philip Helger
 */
public final class LogEscapeHelperTest
{
  @Test
  public void testIsCharToEscape ()
  {
    for (final char c : "aZ09 .-_:/\\'\"\u00e4\u00e9\u20ac".toCharArray ())
      assertFalse (LogEscapeHelper.isCharToEscape (c));
    for (final char c : "\r\n\t\0\u001b\u007f\u0085\u2028\u2029".toCharArray ())
      assertTrue (LogEscapeHelper.isCharToEscape (c));
  }

  @Test
  public void testContainsCharToEscape ()
  {
    assertFalse (LogEscapeHelper.containsCharToEscape (null));
    assertFalse (LogEscapeHelper.containsCharToEscape (""));
    assertFalse (LogEscapeHelper.containsCharToEscape ("0b6c5c7e-4d3e-4a7f-9d1e-2b3c4d5e6f70"));
    assertFalse (LogEscapeHelper.containsCharToEscape ("smp$https://smp.example.org"));
    assertTrue (LogEscapeHelper.containsCharToEscape ("abc\n"));
    assertTrue (LogEscapeHelper.containsCharToEscape ("\rabc"));
    assertTrue (LogEscapeHelper.containsCharToEscape ("a\u2028b"));
  }

  @Test
  public void testGetEscaped ()
  {
    assertNull (LogEscapeHelper.getEscaped (null));
    assertEquals ("", LogEscapeHelper.getEscaped (""));

    // No copy if nothing needs to be escaped
    final String sClean = "Nothing to escape - '\u00e4\u20ac' \\n";
    assertSame (sClean, LogEscapeHelper.getEscaped (sClean));

    assertEquals ("ok\\n2026-12-16 INFO Fake log entry",
                  LogEscapeHelper.getEscaped ("ok\n2026-12-16 INFO Fake log entry"));
    assertEquals ("a\\r\\nb", LogEscapeHelper.getEscaped ("a\r\nb"));
    assertEquals ("\\tx\\t", LogEscapeHelper.getEscaped ("\tx\t"));
    assertEquals ("a\\u0000b\\u001bc\\u007f", LogEscapeHelper.getEscaped ("a\0b\u001bc\u007f"));
    assertEquals ("\\u0085\\u2028\\u2029", LogEscapeHelper.getEscaped ("\u0085\u2028\u2029"));

    // The result never contains a character to escape
    for (char c = 0; c < 0x3000; ++c)
      assertFalse (LogEscapeHelper.containsCharToEscape (LogEscapeHelper.getEscaped ("x" + c + "y")));
  }
}
