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

import org.jspecify.annotations.Nullable;

import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.style.PresentForCodeCoverage;
import com.helger.base.string.StringHex;

/**
 * Helper class to safely write values that are not under the control of the application (e.g.
 * HTTP request parameters or values from received messages) into log messages, so that they cannot
 * forge additional log entries (CWE-117 - Improper Output Neutralization for Logs).
 * <p>
 * A character needs escaping if it is an ISO control character (U+0000 to U+001F and U+007F to
 * U+009F) or one of the Unicode line and paragraph separators (U+2028, U+2029), because all of them
 * may be interpreted as a line break or may manipulate the output of a log viewer.
 * </p>
 *
 * @author Philip Helger
 * @since 12.9.3
 */
@Immutable
public final class LogEscapeHelper
{
  @PresentForCodeCoverage
  private static final LogEscapeHelper INSTANCE = new LogEscapeHelper ();

  private LogEscapeHelper ()
  {}

  /**
   * Check if the passed character must not be written unchanged into a log message.
   *
   * @param c
   *        The character to check.
   * @return <code>true</code> if it is an ISO control character or a Unicode line or paragraph
   *         separator.
   */
  public static boolean isCharToEscape (final char c)
  {
    return Character.isISOControl (c) || c == '\u2028' || c == '\u2029';
  }

  /**
   * Check if the passed value contains at least one character that must not be written unchanged
   * into a log message. This can e.g. be used to reject single line values like identifiers that
   * contain such characters.
   *
   * @param sValue
   *        The value to check. May be <code>null</code>.
   * @return <code>true</code> if at least one such character is contained, <code>false</code> if
   *         not or if the value is <code>null</code>.
   * @see #isCharToEscape(char)
   */
  public static boolean containsCharToEscape (@Nullable final String sValue)
  {
    if (sValue != null)
    {
      final int nLen = sValue.length ();
      for (int i = 0; i < nLen; ++i)
        if (isCharToEscape (sValue.charAt (i)))
          return true;
    }
    return false;
  }

  /**
   * Escape all characters that must not be written unchanged into a log message. CR, LF and TAB are
   * escaped as <code>\r</code>, <code>\n</code> and <code>\t</code>, all other such characters as
   * <code>\\uXXXX</code>. Everything else is left unchanged. A backslash is not escaped, so the
   * result is meant to be read by humans and is not reversible.
   *
   * @param sValue
   *        The value to be escaped. May be <code>null</code>.
   * @return <code>null</code> if the passed value is <code>null</code>, the passed value itself if
   *         it contains no character to escape, the escaped value otherwise.
   * @see #isCharToEscape(char)
   */
  @Nullable
  public static String getEscaped (@Nullable final String sValue)
  {
    if (sValue == null)
      return null;

    StringBuilder aSB = null;
    final int nLen = sValue.length ();
    for (int i = 0; i < nLen; ++i)
    {
      final char c = sValue.charAt (i);
      if (isCharToEscape (c))
      {
        if (aSB == null)
          aSB = new StringBuilder (nLen + 16).append (sValue, 0, i);
        switch (c)
        {
          case '\r':
            aSB.append ("\\r");
            break;
          case '\n':
            aSB.append ("\\n");
            break;
          case '\t':
            aSB.append ("\\t");
            break;
          default:
            aSB.append ("\\u").append (StringHex.getHexStringLeadingZero (c, 4));
            break;
        }
      }
      else
        if (aSB != null)
          aSB.append (c);
    }
    return aSB == null ? sValue : aSB.toString ();
  }
}
