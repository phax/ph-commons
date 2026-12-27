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
package com.helger.http.header;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.style.PresentForCodeCoverage;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.log.LogEscapeHelper;
import com.helger.base.string.StringHelper;
import com.helger.collection.commons.CommonsArrayList;
import com.helger.collection.commons.ICommonsList;
import com.helger.http.RFC7230Helper;

/**
 * Parser for the common syntax of HTTP header field values according to RFC 9110:
 * <ul>
 * <li>comma separated lists, where empty list elements are ignored (section 5.6.1)</li>
 * <li>quoted strings with quoted pairs (section 5.6.4)</li>
 * <li>"<code>;</code>" separated parameters (section 5.6.6)</li>
 * </ul>
 * Separators inside quoted strings are not treated as separators. Parsing is lenient, as header
 * values are client input: invalid parameters are skipped with a warning instead of failing the
 * whole element, and whitespace around the "<code>=</code>" of a parameter is accepted.
 *
 * @author Philip Helger
 * @since 12.9.5
 */
@Immutable
public final class Rfc9110HeaderValueParser
{
  /** The separator of list elements */
  public static final char LIST_SEPARATOR = ',';
  /** The separator of parameters */
  public static final char PARAMETER_SEPARATOR = ';';

  private static final Logger LOGGER = LoggerFactory.getLogger (Rfc9110HeaderValueParser.class);

  private static final char DQUOTE = '"';
  private static final char BACKSLASH = '\\';

  @PresentForCodeCoverage
  private static final Rfc9110HeaderValueParser INSTANCE = new Rfc9110HeaderValueParser ();

  private Rfc9110HeaderValueParser ()
  {}

  private static boolean _isObsText (final char c)
  {
    // obs-text = %x80-FF
    return c >= 0x80 && c <= 0xff;
  }

  /**
   * Check if the provided character may occur unescaped inside a quoted string ("qdtext").
   *
   * <pre>
   * qdtext = HTAB / SP / %x21 / %x23-5B / %x5D-7E / obs-text
   * </pre>
   *
   * @param c
   *        The character to check.
   * @return <code>true</code> if it is valid, <code>false</code> if not.
   */
  public static boolean isValidQuotedStringChar (final char c)
  {
    return c == '\t' || c == ' ' || c == 0x21 || (c >= 0x23 && c <= 0x5b) || (c >= 0x5d && c <= 0x7e) || _isObsText (c);
  }

  /**
   * Check if the provided character may follow a backslash inside a quoted string ("quoted-pair").
   *
   * <pre>
   * quoted-pair = "\" ( HTAB / SP / VCHAR / obs-text )
   * </pre>
   *
   * @param c
   *        The character to check.
   * @return <code>true</code> if it is valid, <code>false</code> if not.
   */
  public static boolean isValidQuotedPairChar (final char c)
  {
    return c == '\t' || (c >= 0x20 && c <= 0x7e) || _isObsText (c);
  }

  /**
   * Find the next occurrence of a separator that is not part of a quoted string.
   *
   * @param sText
   *        The text to search. May not be <code>null</code>.
   * @param nStart
   *        The index to start searching. Must be outside of a quoted string.
   * @param cSep
   *        The separator to search.
   * @return The index of the separator or the length of the text if there is none.
   */
  private static int _getNextUnquotedIndex (@NonNull final String sText, final int nStart, final char cSep)
  {
    final int nLen = sText.length ();
    boolean bInQuotes = false;
    for (int i = nStart; i < nLen; ++i)
    {
      final char c = sText.charAt (i);
      if (bInQuotes)
      {
        if (c == BACKSLASH)
        {
          // Skip the escaped character
          ++i;
        }
        else
          if (c == DQUOTE)
            bInQuotes = false;
      }
      else
        if (c == DQUOTE)
          bInQuotes = true;
        else
          if (c == cSep)
            return i;
    }
    return nLen;
  }

  /**
   * Get the content of a quoted string, with all quoted pairs resolved.
   *
   * @param sQuotedString
   *        The quoted string including the surrounding double quotes, without leading or trailing
   *        whitespace. May be <code>null</code>.
   * @return <code>null</code> if the provided string is not exactly one valid quoted string (e.g.
   *         unterminated, with invalid characters or with content after the closing double quote).
   */
  @Nullable
  public static String getUnquoted (@Nullable final String sQuotedString)
  {
    if (sQuotedString == null || sQuotedString.length () < 2 || sQuotedString.charAt (0) != DQUOTE)
      return null;

    final int nLen = sQuotedString.length ();
    final StringBuilder aSB = new StringBuilder (nLen - 2);
    int i = 1;
    while (i < nLen)
    {
      final char c = sQuotedString.charAt (i);
      if (c == DQUOTE)
      {
        // Must be the closing double quote
        return i == nLen - 1 ? aSB.toString () : null;
      }

      if (c == BACKSLASH)
      {
        ++i;
        if (i >= nLen || !isValidQuotedPairChar (sQuotedString.charAt (i)))
          return null;
        aSB.append (sQuotedString.charAt (i));
      }
      else
        if (isValidQuotedStringChar (c))
          aSB.append (c);
        else
          return null;
      ++i;
    }
    // Unterminated
    return null;
  }

  /**
   * Split a list based header value into its elements (RFC 9110, section 5.6.1). Commas inside
   * quoted strings do not separate elements. The elements are trimmed and empty elements are
   * ignored. The elements themselves are not modified otherwise, so quoted strings are not
   * unquoted.
   *
   * @param sHeaderValue
   *        The header value to split. May be <code>null</code>.
   * @return A list with all non-empty elements. Never <code>null</code> but maybe empty.
   */
  @NonNull
  @ReturnsMutableCopy
  public static ICommonsList <String> getListElements (@Nullable final String sHeaderValue)
  {
    final ICommonsList <String> ret = new CommonsArrayList <> ();
    if (StringHelper.isNotEmpty (sHeaderValue))
    {
      final int nLen = sHeaderValue.length ();
      int nStart = 0;
      while (nStart < nLen)
      {
        final int nEnd = _getNextUnquotedIndex (sHeaderValue, nStart, LIST_SEPARATOR);
        final String sElement = sHeaderValue.substring (nStart, nEnd).trim ();
        if (!sElement.isEmpty ())
          ret.add (sElement);
        nStart = nEnd + 1;
      }
    }
    return ret;
  }

  private static void _warnInvalidParameter (@NonNull final String sParam,
                                             @NonNull final String sElement,
                                             @NonNull final String sReason)
  {
    LOGGER.warn ("Ignoring invalid parameter '" +
                 LogEscapeHelper.getEscaped (sParam) +
                 "' of HTTP header element '" +
                 LogEscapeHelper.getEscaped (sElement) +
                 "': " +
                 sReason);
  }

  /**
   * Parse a single parameter.
   *
   * @param sParam
   *        The trimmed, non-empty parameter text between two separators.
   * @param sElement
   *        The whole element for logging.
   * @return <code>null</code> if the parameter is invalid.
   */
  @Nullable
  private static Rfc9110HeaderParameter _parseParameter (@NonNull final String sParam, @NonNull final String sElement)
  {
    // A token cannot contain "=", so the first one separates name and value
    final int nEquals = sParam.indexOf ('=');
    if (nEquals < 0)
    {
      _warnInvalidParameter (sParam, sElement, "missing '='");
      return null;
    }

    final String sName = sParam.substring (0, nEquals).trim ();
    if (!RFC7230Helper.isValidToken (sName))
    {
      _warnInvalidParameter (sParam, sElement, "the name is not a valid token");
      return null;
    }

    final String sRawValue = sParam.substring (nEquals + 1).trim ();
    final String sValue;
    if (sRawValue.length () > 0 && sRawValue.charAt (0) == DQUOTE)
    {
      sValue = getUnquoted (sRawValue);
      if (sValue == null)
      {
        _warnInvalidParameter (sParam, sElement, "the value is not a valid quoted string");
        return null;
      }
    }
    else
    {
      if (!RFC7230Helper.isValidToken (sRawValue))
      {
        _warnInvalidParameter (sParam, sElement, "the value is neither a token nor a quoted string");
        return null;
      }
      sValue = sRawValue;
    }
    return new Rfc9110HeaderParameter (sName, sValue);
  }

  /**
   * Parse a single list element into its value and parameters (RFC 9110, section 5.6.6). The value
   * is everything before the first "<code>;</code>" outside of a quoted string. Empty parameters
   * (as in "<code>a;;b=c</code>") are ignored, and invalid parameters are skipped with a warning.
   *
   * @param sElement
   *        The element to parse, e.g. as returned by {@link #getListElements(String)}. May not be
   *        <code>null</code>.
   * @return The parsed element. Never <code>null</code>. The value may be empty.
   */
  @NonNull
  public static Rfc9110HeaderElement parseElement (@NonNull final String sElement)
  {
    ValueEnforcer.notNull (sElement, "Element");

    final int nLen = sElement.length ();
    int nEnd = _getNextUnquotedIndex (sElement, 0, PARAMETER_SEPARATOR);
    final String sValue = sElement.substring (0, nEnd).trim ();

    final ICommonsList <Rfc9110HeaderParameter> aParameters = new CommonsArrayList <> ();
    while (nEnd < nLen)
    {
      final int nStart = nEnd + 1;
      nEnd = _getNextUnquotedIndex (sElement, nStart, PARAMETER_SEPARATOR);
      final String sParam = sElement.substring (nStart, nEnd).trim ();
      if (!sParam.isEmpty ())
      {
        final Rfc9110HeaderParameter aParameter = _parseParameter (sParam, sElement);
        if (aParameter != null)
          aParameters.add (aParameter);
      }
    }
    return new Rfc9110HeaderElement (sValue, aParameters);
  }

  /**
   * Split a list based header value into its elements and parse each of them. This is a shortcut
   * for {@link #getListElements(String)} and {@link #parseElement(String)}.
   *
   * @param sHeaderValue
   *        The header value to parse. May be <code>null</code>.
   * @return A list with all parsed non-empty elements. Never <code>null</code> but maybe empty.
   */
  @NonNull
  @ReturnsMutableCopy
  public static ICommonsList <Rfc9110HeaderElement> parseList (@Nullable final String sHeaderValue)
  {
    final ICommonsList <Rfc9110HeaderElement> ret = new CommonsArrayList <> ();
    for (final String sElement : getListElements (sHeaderValue))
      ret.add (parseElement (sElement));
    return ret;
  }
}
