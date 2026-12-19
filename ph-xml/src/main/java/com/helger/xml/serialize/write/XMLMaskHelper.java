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
package com.helger.xml.serialize.write;

import java.io.IOException;
import java.io.Writer;
import java.util.Set;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.Nonempty;
import com.helger.annotation.Nonnegative;
import com.helger.annotation.WillNotClose;
import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.misc.DevelopersNote;
import com.helger.annotation.style.PresentForCodeCoverage;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.annotation.style.ReturnsMutableObject;
import com.helger.base.CGlobal;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.string.MultiCharReplacer;
import com.helger.base.string.StringHelper;
import com.helger.base.string.StringReplace;
import com.helger.collection.commons.ICommonsOrderedSet;
import com.helger.collection.commons.ICommonsSet;
import com.helger.xml.EXMLVersion;

/**
 * This class contains all the methods for masking XML content.
 *
 * @author Philip Helger
 */
@Immutable
public final class XMLMaskHelper
{
  private static final char TAB = '\t';
  private static final char CR = '\r';
  private static final char LF = '\n';
  private static final char DOUBLE_QUOTE = '"';
  private static final char AMPERSAND = '&';
  private static final char LT = '<';
  private static final char GT = '>';
  private static final char APOS = '\'';

  // XML 1.0
  private static final char [] MASK_ATTRIBUTE_VALUE_XML10_DQ = { TAB, LF, CR, DOUBLE_QUOTE, AMPERSAND, LT };
  private static final char [] MASK_ATTRIBUTE_VALUE_XML10_SQ = { TAB, LF, CR, APOS, AMPERSAND, LT };
  private static final char [] MASK_TEXT_XML10 = { CR,
                                                   AMPERSAND,
                                                   LT,
                                                   GT,
                                                   0x7f,
                                                   0x80,
                                                   0x81,
                                                   0x82,
                                                   0x83,
                                                   0x84,
                                                   0x85,
                                                   0x86,
                                                   0x87,
                                                   0x88,
                                                   0x89,
                                                   0x8a,
                                                   0x8b,
                                                   0x8c,
                                                   0x8d,
                                                   0x8e,
                                                   0x8f,
                                                   0x90,
                                                   0x91,
                                                   0x92,
                                                   0x93,
                                                   0x94,
                                                   0x95,
                                                   0x96,
                                                   0x97,
                                                   0x98,
                                                   0x99,
                                                   0x9a,
                                                   0x9b,
                                                   0x9c,
                                                   0x9d,
                                                   0x9e,
                                                   0x9f };

  // XML 1.1
  private static final char [] MASK_ATTRIBUTE_VALUE_XML11_DQ = { 0x1,
                                                                 0x2,
                                                                 0x3,
                                                                 0x4,
                                                                 0x5,
                                                                 0x6,
                                                                 0x7,
                                                                 0x8,
                                                                 0x9,
                                                                 0xa,
                                                                 0xb,
                                                                 0xc,
                                                                 0xd,
                                                                 0xe,
                                                                 0xf,
                                                                 0x10,
                                                                 0x11,
                                                                 0x12,
                                                                 0x13,
                                                                 0x14,
                                                                 0x15,
                                                                 0x16,
                                                                 0x17,
                                                                 0x18,
                                                                 0x19,
                                                                 0x1a,
                                                                 0x1b,
                                                                 0x1c,
                                                                 0x1d,
                                                                 0x1e,
                                                                 0x1f,
                                                                 0x7f,
                                                                 0x80,
                                                                 0x81,
                                                                 0x82,
                                                                 0x83,
                                                                 0x84,
                                                                 0x85,
                                                                 0x86,
                                                                 0x87,
                                                                 0x88,
                                                                 0x89,
                                                                 0x8a,
                                                                 0x8b,
                                                                 0x8c,
                                                                 0x8d,
                                                                 0x8e,
                                                                 0x8f,
                                                                 0x90,
                                                                 0x91,
                                                                 0x92,
                                                                 0x93,
                                                                 0x94,
                                                                 0x95,
                                                                 0x96,
                                                                 0x97,
                                                                 0x98,
                                                                 0x99,
                                                                 0x9a,
                                                                 0x9b,
                                                                 0x9c,
                                                                 0x9d,
                                                                 0x9e,
                                                                 0x9f,
                                                                 0x2028,
                                                                 DOUBLE_QUOTE,
                                                                 AMPERSAND,
                                                                 LT };
  private static final char [] MASK_ATTRIBUTE_VALUE_XML11_SQ = { 0x1,
                                                                 0x2,
                                                                 0x3,
                                                                 0x4,
                                                                 0x5,
                                                                 0x6,
                                                                 0x7,
                                                                 0x8,
                                                                 0x9,
                                                                 0xa,
                                                                 0xb,
                                                                 0xc,
                                                                 0xd,
                                                                 0xe,
                                                                 0xf,
                                                                 0x10,
                                                                 0x11,
                                                                 0x12,
                                                                 0x13,
                                                                 0x14,
                                                                 0x15,
                                                                 0x16,
                                                                 0x17,
                                                                 0x18,
                                                                 0x19,
                                                                 0x1a,
                                                                 0x1b,
                                                                 0x1c,
                                                                 0x1d,
                                                                 0x1e,
                                                                 0x1f,
                                                                 0x7f,
                                                                 0x80,
                                                                 0x81,
                                                                 0x82,
                                                                 0x83,
                                                                 0x84,
                                                                 0x85,
                                                                 0x86,
                                                                 0x87,
                                                                 0x88,
                                                                 0x89,
                                                                 0x8a,
                                                                 0x8b,
                                                                 0x8c,
                                                                 0x8d,
                                                                 0x8e,
                                                                 0x8f,
                                                                 0x90,
                                                                 0x91,
                                                                 0x92,
                                                                 0x93,
                                                                 0x94,
                                                                 0x95,
                                                                 0x96,
                                                                 0x97,
                                                                 0x98,
                                                                 0x99,
                                                                 0x9a,
                                                                 0x9b,
                                                                 0x9c,
                                                                 0x9d,
                                                                 0x9e,
                                                                 0x9f,
                                                                 0x2028,
                                                                 APOS,
                                                                 AMPERSAND,
                                                                 LT };
  private static final char [] MASK_TEXT_XML11 = { 0x1,
                                                   0x2,
                                                   0x3,
                                                   0x4,
                                                   0x5,
                                                   0x6,
                                                   0x7,
                                                   0x8,
                                                   0xb,
                                                   0xc,
                                                   0xd,
                                                   0xe,
                                                   0xf,
                                                   0x10,
                                                   0x11,
                                                   0x12,
                                                   0x13,
                                                   0x14,
                                                   0x15,
                                                   0x16,
                                                   0x17,
                                                   0x18,
                                                   0x19,
                                                   0x1a,
                                                   0x1b,
                                                   0x1c,
                                                   0x1d,
                                                   0x1e,
                                                   0x1f,
                                                   AMPERSAND,
                                                   LT,
                                                   GT,
                                                   0x7f,
                                                   0x80,
                                                   0x81,
                                                   0x82,
                                                   0x83,
                                                   0x84,
                                                   0x85,
                                                   0x86,
                                                   0x87,
                                                   0x88,
                                                   0x89,
                                                   0x8a,
                                                   0x8b,
                                                   0x8c,
                                                   0x8d,
                                                   0x8e,
                                                   0x8f,
                                                   0x90,
                                                   0x91,
                                                   0x92,
                                                   0x93,
                                                   0x94,
                                                   0x95,
                                                   0x96,
                                                   0x97,
                                                   0x98,
                                                   0x99,
                                                   0x9a,
                                                   0x9b,
                                                   0x9c,
                                                   0x9d,
                                                   0x9e,
                                                   0x9f,
                                                   0x2028 };

  // HTML
  private static final char [] MASK_TEXT_HTML_DQ = { AMPERSAND,
                                                     DOUBLE_QUOTE,
                                                     LT,
                                                     GT,
                                                     APOS,
                                                     0x80,
                                                     0x81,
                                                     0x82,
                                                     0x83,
                                                     0x84,
                                                     0x85,
                                                     0x86,
                                                     0x87,
                                                     0x88,
                                                     0x89,
                                                     0x8a,
                                                     0x8b,
                                                     0x8c,
                                                     0x8d,
                                                     0x8e,
                                                     0x8f,
                                                     0x90,
                                                     0x91,
                                                     0x92,
                                                     0x93,
                                                     0x94,
                                                     0x95,
                                                     0x96,
                                                     0x97,
                                                     0x98,
                                                     0x99,
                                                     0x9a,
                                                     0x9b,
                                                     0x9c,
                                                     0x9d,
                                                     0x9e,
                                                     0x9f };
  private static final char [] MASK_TEXT_HTML_SQ = { AMPERSAND,
                                                     LT,
                                                     GT,
                                                     APOS,
                                                     0x80,
                                                     0x81,
                                                     0x82,
                                                     0x83,
                                                     0x84,
                                                     0x85,
                                                     0x86,
                                                     0x87,
                                                     0x88,
                                                     0x89,
                                                     0x8a,
                                                     0x8b,
                                                     0x8c,
                                                     0x8d,
                                                     0x8e,
                                                     0x8f,
                                                     0x90,
                                                     0x91,
                                                     0x92,
                                                     0x93,
                                                     0x94,
                                                     0x95,
                                                     0x96,
                                                     0x97,
                                                     0x98,
                                                     0x99,
                                                     0x9a,
                                                     0x9b,
                                                     0x9c,
                                                     0x9d,
                                                     0x9e,
                                                     0x9f };

  // XML 1.0
  private static final char [] [] MASK_ATTRIBUTE_VALUE_XML10_DQ_REPLACE = new char [MASK_ATTRIBUTE_VALUE_XML10_DQ.length] [];
  private static final char [] [] MASK_ATTRIBUTE_VALUE_XML10_SQ_REPLACE = new char [MASK_ATTRIBUTE_VALUE_XML10_SQ.length] [];
  private static final char [] [] MASK_TEXT_XML10_REPLACE = new char [MASK_TEXT_XML10.length] [];

  // XML 1.1
  private static final char [] [] MASK_ATTRIBUTE_VALUE_XML11_DQ_REPLACE = new char [MASK_ATTRIBUTE_VALUE_XML11_DQ.length] [];
  private static final char [] [] MASK_ATTRIBUTE_VALUE_XML11_SQ_REPLACE = new char [MASK_ATTRIBUTE_VALUE_XML11_SQ.length] [];
  private static final char [] [] MASK_TEXT_XML11_REPLACE = new char [MASK_TEXT_XML11.length] [];

  // HTML
  private static final char [] [] MASK_TEXT_HTML_DQ_REPLACE = new char [MASK_TEXT_HTML_DQ.length] [];
  private static final char [] [] MASK_TEXT_HTML_SQ_REPLACE = new char [MASK_TEXT_HTML_SQ.length] [];

  private static final char [] INT_HEX_UC = "0123456789ABCDEF".toCharArray ();

  /**
   * Per XML version (first index) and character mode (second index): the ASCII characters that are
   * valid and not masked, so that they can be written as they are. <code>null</code> for modes
   * without a source map.
   */
  private static final boolean [] [] [] PLAIN_ASCII_CHARS = _createPlainASCIIChars ();

  /**
   * Per XML version (first index) and character mode (second index): the precomputed replacer for
   * the characters to be masked. <code>null</code> for modes without a source map. Initialised at
   * the end of the static initialiser, after the replacement maps were filled.
   */
  private static final MultiCharReplacer [] [] REPLACERS;

  /**
   * Get the XML numeric character reference for the specified character (e.g.
   * <code>&amp;#xA;</code>).
   *
   * @param n
   *        The character to convert.
   * @return The XML numeric reference string. Never <code>null</code>.
   */
  @NonNull
  public static String getXMLNumericReference (final char n)
  {
    final StringBuilder aSB = new StringBuilder (16);
    aSB.append ("&#x");
    // Don't use Integer.toString because it delivers lowercase chars
    if (n > 0xfff)
      aSB.append (INT_HEX_UC[(n >> 12) & 0xf]);
    if (n > 0xff)
      aSB.append (INT_HEX_UC[(n >> 8) & 0xf]);
    if (n > 0xf)
      aSB.append (INT_HEX_UC[(n >> 4) & 0xf]);
    aSB.append (INT_HEX_UC[n & 0xf]);
    aSB.append (';');
    return aSB.toString ();
  }

  /**
   * Get the entity reference for the specified character. This returns e.g. &amp;lt; for '&lt;'
   * etc. This method has special handling for &lt;, &gt;, &amp;, &quot; and '. All other chars are
   * encoded by their numeric value (e.g. &amp;#200;)
   *
   * @param c
   *        Character to use.
   * @return The entity reference string. Never <code>null</code> nor empty.
   */
  @NonNull
  @Nonempty
  public static String getXML10EntityReferenceString (final char c)
  {
    if (c == LT)
      return "&lt;";
    if (c == GT)
      return "&gt;";
    if (c == AMPERSAND)
      return "&amp;";
    if (c == DOUBLE_QUOTE)
      return "&quot;";
    if (c == APOS)
      return "&apos;";
    return getXMLNumericReference (c);
  }

  /**
   * Get the entity reference for the specified character. This returns e.g. &amp;lt; for '&lt;'
   * etc. This method has special handling for &lt;, &gt;, &amp;, &quot; and '. All other chars are
   * encoded by their numeric value (e.g. &amp;#200;)
   *
   * @param c
   *        Character to use.
   * @return The entity reference string. Never <code>null</code> nor empty.
   * @deprecated XML 1.1 is deprecated
   */
  @Deprecated (since = "12.5.1")
  @DevelopersNote ("See https://github.com/w3ctag/obsoletion/issues/6 for details")
  @NonNull
  @Nonempty
  public static String getXML11EntityReferenceString (final char c)
  {
    if (c == LT)
      return "&lt;";
    if (c == GT)
      return "&gt;";
    if (c == AMPERSAND)
      return "&amp;";
    if (c == DOUBLE_QUOTE)
      return "&quot;";
    if (c == APOS)
      return "&apos;";
    return getXMLNumericReference (c);
  }

  /**
   * Get the entity reference for the specified character. This returns e.g. <code>&amp;lt;</code>
   * for '<code>&lt;</code>' etc. This method has special handling for &lt;, &gt;, &amp; and &quot;.
   * All other chars are encoded by their numeric value (e.g. <code>&amp;#200;</code>). In contrast
   * to {@link #getXML10EntityReferenceString(char)} this method does not handle
   * <code>&amp;apos;</code>
   *
   * @param c
   *        Character to use.
   * @return The entity reference string. Never <code>null</code> nor empty.
   */
  @NonNull
  @Nonempty
  public static String getHTMLEntityReferenceString (final char c)
  {
    if (c == LT)
      return "&lt;";
    if (c == GT)
      return "&gt;";
    if (c == AMPERSAND)
      return "&amp;";
    if (c == DOUBLE_QUOTE)
      return "&quot;";
    // Use of &apos; in XHTML should generally be avoided for compatibility
    // reasons. &#39; or &#x0027; may be used instead.
    return "&#" + (int) c + ";";
  }

  static
  {
    // XML 1.0
    for (int i = 0; i < MASK_ATTRIBUTE_VALUE_XML10_DQ.length; ++i)
      MASK_ATTRIBUTE_VALUE_XML10_DQ_REPLACE[i] = getXML10EntityReferenceString (MASK_ATTRIBUTE_VALUE_XML10_DQ[i]).toCharArray ();
    for (int i = 0; i < MASK_ATTRIBUTE_VALUE_XML10_SQ.length; ++i)
      MASK_ATTRIBUTE_VALUE_XML10_SQ_REPLACE[i] = getXML10EntityReferenceString (MASK_ATTRIBUTE_VALUE_XML10_SQ[i]).toCharArray ();
    for (int i = 0; i < MASK_TEXT_XML10.length; ++i)
      MASK_TEXT_XML10_REPLACE[i] = getXML10EntityReferenceString (MASK_TEXT_XML10[i]).toCharArray ();

    // XML 1.1
    for (int i = 0; i < MASK_ATTRIBUTE_VALUE_XML11_DQ.length; ++i)
      MASK_ATTRIBUTE_VALUE_XML11_DQ_REPLACE[i] = getXML11EntityReferenceString (MASK_ATTRIBUTE_VALUE_XML11_DQ[i]).toCharArray ();
    for (int i = 0; i < MASK_ATTRIBUTE_VALUE_XML11_SQ.length; ++i)
      MASK_ATTRIBUTE_VALUE_XML11_SQ_REPLACE[i] = getXML11EntityReferenceString (MASK_ATTRIBUTE_VALUE_XML11_SQ[i]).toCharArray ();
    for (int i = 0; i < MASK_TEXT_XML11.length; ++i)
      MASK_TEXT_XML11_REPLACE[i] = getXML11EntityReferenceString (MASK_TEXT_XML11[i]).toCharArray ();

    // HTML
    for (int i = 0; i < MASK_TEXT_HTML_DQ.length; ++i)
      MASK_TEXT_HTML_DQ_REPLACE[i] = getHTMLEntityReferenceString (MASK_TEXT_HTML_DQ[i]).toCharArray ();
    for (int i = 0; i < MASK_TEXT_HTML_SQ.length; ++i)
      MASK_TEXT_HTML_SQ_REPLACE[i] = getHTMLEntityReferenceString (MASK_TEXT_HTML_SQ[i]).toCharArray ();

    REPLACERS = _createReplacers ();
  }

  @PresentForCodeCoverage
  private static final XMLMaskHelper INSTANCE = new XMLMaskHelper ();

  private XMLMaskHelper ()
  {}

  @SuppressWarnings ("removal")
  @ReturnsMutableObject ("internal use only")
  private static char @Nullable [] _findSourceMap (@NonNull final EXMLSerializeVersion eXMLVersion,
                                                   @NonNull final EXMLCharMode eXMLCharMode)
  {
    switch (eXMLVersion)
    {
      case XML_10:
        switch (eXMLCharMode)
        {
          case ATTRIBUTE_VALUE_DOUBLE_QUOTES:
            return MASK_ATTRIBUTE_VALUE_XML10_DQ;
          case ATTRIBUTE_VALUE_SINGLE_QUOTES:
            return MASK_ATTRIBUTE_VALUE_XML10_SQ;
          case TEXT:
            return MASK_TEXT_XML10;
          default:
            break;
        }
        break;
      case XML_11:
        switch (eXMLCharMode)
        {
          case ATTRIBUTE_VALUE_DOUBLE_QUOTES:
            return MASK_ATTRIBUTE_VALUE_XML11_DQ;
          case ATTRIBUTE_VALUE_SINGLE_QUOTES:
            return MASK_ATTRIBUTE_VALUE_XML11_SQ;
          case TEXT:
            return MASK_TEXT_XML11;
          default:
            break;
        }
        break;
      case HTML:
        switch (eXMLCharMode)
        {
          case ATTRIBUTE_VALUE_SINGLE_QUOTES:
            return MASK_TEXT_HTML_SQ;
          case ATTRIBUTE_VALUE_DOUBLE_QUOTES:
          case TEXT:
            return MASK_TEXT_HTML_DQ;
          default:
            break;
        }
        break;
      default:
        throw new IllegalArgumentException ("Unsupported XML version " + eXMLVersion + "!");
    }
    return null;
  }

  @ReturnsMutableCopy
  private static boolean @NonNull [] [] [] _createPlainASCIIChars ()
  {
    final EXMLSerializeVersion [] aVersions = EXMLSerializeVersion.values ();
    final EXMLCharMode [] aModes = EXMLCharMode.values ();
    final boolean [] [] [] ret = new boolean [aVersions.length] [aModes.length] [];
    for (final EXMLSerializeVersion eVersion : aVersions)
      for (final EXMLCharMode eMode : aModes)
      {
        final char [] aSrcMap = _findSourceMap (eVersion, eMode);
        if (aSrcMap != null)
        {
          // Tab, line feed, carriage return and printable ASCII are valid in all XML versions and
          // character modes
          final boolean [] aPlain = new boolean [128];
          aPlain[TAB] = true;
          aPlain[LF] = true;
          aPlain[CR] = true;
          for (int c = 0x20; c <= 0x7e; ++c)
            aPlain[c] = true;
          for (final char c : aSrcMap)
            if (c < aPlain.length)
              aPlain[c] = false;
          ret[eVersion.ordinal ()][eMode.ordinal ()] = aPlain;
        }
      }
    return ret;
  }

  /**
   * Get the number of leading characters that are neither invalid nor masked, so that they can be
   * written as they are.
   *
   * @param eXMLVersion
   *        The XML serialization version. May not be <code>null</code>.
   * @param eXMLCharMode
   *        The XML character mode. May not be <code>null</code>.
   * @param aChars
   *        The source text as a char array. May not be <code>null</code>.
   * @param nOfs
   *        The offset into the char array to start reading.
   * @param nLen
   *        The number of chars to read from the char array.
   * @return The number of plain leading characters. Always &ge; 0 and &le; nLen.
   */
  @Nonnegative
  private static int _getPlainASCIILength (@NonNull final EXMLSerializeVersion eXMLVersion,
                                           @NonNull final EXMLCharMode eXMLCharMode,
                                           final char @NonNull [] aChars,
                                           @Nonnegative final int nOfs,
                                           @Nonnegative final int nLen)
  {
    final boolean [] aPlain = PLAIN_ASCII_CHARS[eXMLVersion.ordinal ()][eXMLCharMode.ordinal ()];
    if (aPlain == null)
      return 0;

    final int nEnd = nOfs + nLen;
    int i = nOfs;
    while (i < nEnd)
    {
      final char c = aChars[i];
      if (c >= aPlain.length || !aPlain[c])
        break;
      ++i;
    }
    return i - nOfs;
  }

  @SuppressWarnings ("removal")
  @ReturnsMutableObject ("internal use only")
  private static char @Nullable [] [] _findReplaceMap (@NonNull final EXMLSerializeVersion eXMLVersion,
                                                       @NonNull final EXMLCharMode eXMLCharMode)
  {
    switch (eXMLVersion)
    {
      case XML_10:
        switch (eXMLCharMode)
        {
          case ATTRIBUTE_VALUE_DOUBLE_QUOTES:
            return MASK_ATTRIBUTE_VALUE_XML10_DQ_REPLACE;
          case ATTRIBUTE_VALUE_SINGLE_QUOTES:
            return MASK_ATTRIBUTE_VALUE_XML10_SQ_REPLACE;
          case TEXT:
            return MASK_TEXT_XML10_REPLACE;
          default:
            break;
        }
        break;
      case XML_11:
        switch (eXMLCharMode)
        {
          case ATTRIBUTE_VALUE_DOUBLE_QUOTES:
            return MASK_ATTRIBUTE_VALUE_XML11_DQ_REPLACE;
          case ATTRIBUTE_VALUE_SINGLE_QUOTES:
            return MASK_ATTRIBUTE_VALUE_XML11_SQ_REPLACE;
          case TEXT:
            return MASK_TEXT_XML11_REPLACE;
          default:
            break;
        }
        break;
      case HTML:
        switch (eXMLCharMode)
        {
          case ATTRIBUTE_VALUE_SINGLE_QUOTES:
            return MASK_TEXT_HTML_SQ_REPLACE;
          case ATTRIBUTE_VALUE_DOUBLE_QUOTES:
          case TEXT:
            return MASK_TEXT_HTML_DQ_REPLACE;
          default:
            break;
        }
        break;
      default:
        throw new IllegalArgumentException ("Unsupported XML version " + eXMLVersion + "!");
    }
    return null;
  }

  @ReturnsMutableCopy
  private static MultiCharReplacer @NonNull [] [] _createReplacers ()
  {
    final EXMLSerializeVersion [] aVersions = EXMLSerializeVersion.values ();
    final EXMLCharMode [] aModes = EXMLCharMode.values ();
    final MultiCharReplacer [] [] ret = new MultiCharReplacer [aVersions.length] [aModes.length];
    for (final EXMLSerializeVersion eVersion : aVersions)
      for (final EXMLCharMode eMode : aModes)
      {
        final char [] aSrcMap = _findSourceMap (eVersion, eMode);
        if (aSrcMap != null)
          ret[eVersion.ordinal ()][eMode.ordinal ()] = new MultiCharReplacer (aSrcMap,
                                                                              _findReplaceMap (eVersion, eMode));
      }
    return ret;
  }

  @Nullable
  private static MultiCharReplacer _findReplacer (@NonNull final EXMLSerializeVersion eXMLVersion,
                                                  @NonNull final EXMLCharMode eXMLCharMode)
  {
    return REPLACERS[eXMLVersion.ordinal ()][eXMLCharMode.ordinal ()];
  }

  /**
   * Convert the passed set to an array
   *
   * @param aChars
   *        Character set to use. May not be <code>null</code>.
   * @return A new array with the same length as the source set.
   */
  @ReturnsMutableCopy
  private static char @NonNull [] _getAsCharArray (@NonNull final Set <Character> aChars)
  {
    ValueEnforcer.notNull (aChars, "Chars");

    final char [] ret = new char [aChars.size ()];
    int nIndex = 0;
    for (final Character aChar : aChars)
      ret[nIndex++] = aChar.charValue ();
    return ret;
  }

  @ReturnsMutableCopy
  private static char @NonNull [] [] _createEmptyReplacement (final char @NonNull [] aSrcMap)
  {
    final char [] [] ret = new char [aSrcMap.length] [];
    for (int i = 0; i < aSrcMap.length; ++i)
      ret[i] = CGlobal.EMPTY_CHAR_ARRAY;
    return ret;
  }

  /**
   * Get the masked (escaped) XML text as a char array.
   *
   * @param eXMLVersion
   *        The XML serialization version. May not be <code>null</code>.
   * @param eXMLCharMode
   *        The XML character mode (text, attribute value, etc.). May not be <code>null</code>.
   * @param eIncorrectCharHandling
   *        How to handle incorrect characters. May not be <code>null</code>.
   * @param s
   *        The string to mask. May be <code>null</code> or empty.
   * @return The masked text as a char array. Never <code>null</code>.
   */
  public static char @NonNull [] getMaskedXMLText (@NonNull final EXMLSerializeVersion eXMLVersion,
                                                   @NonNull final EXMLCharMode eXMLCharMode,
                                                   @NonNull final EXMLIncorrectCharacterHandling eIncorrectCharHandling,
                                                   @Nullable final String s)
  {
    if (StringHelper.isEmpty (s))
      return CGlobal.EMPTY_CHAR_ARRAY;

    char [] aChars = s.toCharArray ();

    // 1. do incorrect character handling
    if (eIncorrectCharHandling.isTestRequired ())
    {
      if (XMLCharHelper.containsInvalidXMLChar (eXMLVersion, eXMLCharMode, aChars))
      {
        final ICommonsSet <Character> aAllInvalidChars = XMLCharHelper.getAllInvalidXMLChars (eXMLVersion,
                                                                                              eXMLCharMode,
                                                                                              aChars);
        eIncorrectCharHandling.notifyOnInvalidXMLCharacter (s, aAllInvalidChars);
        if (eIncorrectCharHandling.isReplaceWithNothing ())
        {
          final char [] aSrcMap = _getAsCharArray (aAllInvalidChars);
          final char [] [] aDstMap = _createEmptyReplacement (aSrcMap);
          aChars = StringReplace.replaceMultiple (s, aSrcMap, aDstMap);
        }
      }
    }

    // 2. perform entity replacements if necessary
    final MultiCharReplacer aReplacer = _findReplacer (eXMLVersion, eXMLCharMode);
    if (aReplacer == null)
    {
      // Nothing to replace
      return aChars;
    }
    return aReplacer.replace (aChars);
  }

  /**
   * Get the length of the masked (escaped) XML text.
   *
   * @param eXMLVersion
   *        The XML version. May not be <code>null</code>.
   * @param eXMLCharMode
   *        The XML character mode. May not be <code>null</code>.
   * @param eIncorrectCharHandling
   *        How to handle incorrect characters. May not be <code>null</code>.
   * @param s
   *        The string to check. May be <code>null</code> or empty.
   * @return The length of the masked text. Always &ge; 0.
   */
  @Nonnegative
  public static int getMaskedXMLTextLength (@NonNull final EXMLVersion eXMLVersion,
                                            @NonNull final EXMLCharMode eXMLCharMode,
                                            @NonNull final EXMLIncorrectCharacterHandling eIncorrectCharHandling,
                                            @Nullable final String s)
  {
    return getMaskedXMLTextLength (EXMLSerializeVersion.getFromXMLVersionOrThrow (eXMLVersion),
                                   eXMLCharMode,
                                   eIncorrectCharHandling,
                                   s);
  }

  /**
   * Get the length of the masked (escaped) XML text.
   *
   * @param eXMLVersion
   *        The XML serialization version. May not be <code>null</code>.
   * @param eXMLCharMode
   *        The XML character mode. May not be <code>null</code>.
   * @param eIncorrectCharHandling
   *        How to handle incorrect characters. May not be <code>null</code>.
   * @param s
   *        The string to check. May be <code>null</code> or empty.
   * @return The length of the masked text. Always &ge; 0.
   */
  @Nonnegative
  public static int getMaskedXMLTextLength (@NonNull final EXMLSerializeVersion eXMLVersion,
                                            @NonNull final EXMLCharMode eXMLCharMode,
                                            @NonNull final EXMLIncorrectCharacterHandling eIncorrectCharHandling,
                                            @Nullable final String s)
  {
    if (StringHelper.isEmpty (s))
      return 0;

    // Only set, if invalid characters were removed - otherwise the String is used without a copy
    char [] aCleanedChars = null;

    // 1. do incorrect character handling
    if (eIncorrectCharHandling.isTestRequired () && XMLCharHelper.containsInvalidXMLChar (eXMLVersion, eXMLCharMode, s))
    {
      final ICommonsSet <Character> aAllInvalidChars = XMLCharHelper.getAllInvalidXMLChars (eXMLVersion,
                                                                                            eXMLCharMode,
                                                                                            s);
      eIncorrectCharHandling.notifyOnInvalidXMLCharacter (s, aAllInvalidChars);
      if (eIncorrectCharHandling.isReplaceWithNothing ())
      {
        final char [] aSrcMap = _getAsCharArray (aAllInvalidChars);
        final char [] [] aDstMap = _createEmptyReplacement (aSrcMap);
        aCleanedChars = StringReplace.replaceMultiple (s, aSrcMap, aDstMap);
      }
    }

    // 2. perform entity replacements if necessary
    final int nInputLen = aCleanedChars != null ? aCleanedChars.length : s.length ();
    final MultiCharReplacer aReplacer = _findReplacer (eXMLVersion, eXMLCharMode);
    final int ret;
    if (aReplacer != null)
    {
      ret = aCleanedChars != null ? aReplacer.getResultLength (aCleanedChars) : aReplacer.getResultLength (s);
    }
    else
    {
      // Nothing to replace
      ret = nInputLen;
    }
    // Reminder: Surrogate characters count as 2
    return ret;
  }

  /**
   * Perform the entity replacements of the specified XML text from a char array and write it to the
   * given {@link Writer}. Invalid characters must have been handled before.
   *
   * @param eXMLVersion
   *        The XML serialization version. May not be <code>null</code>.
   * @param eXMLCharMode
   *        The XML character mode. May not be <code>null</code>.
   * @param aChars
   *        The source text as a char array. May not be <code>null</code>.
   * @param nOfs
   *        The offset into the char array to start reading.
   * @param nLen
   *        The number of chars to read from the char array.
   * @param aWriter
   *        The writer to write to. May not be <code>null</code>.
   * @throws IOException
   *         In case of a write error
   */
  private static void _maskXMLTextTo (@NonNull final EXMLSerializeVersion eXMLVersion,
                                      @NonNull final EXMLCharMode eXMLCharMode,
                                      final char @NonNull [] aChars,
                                      @Nonnegative final int nOfs,
                                      @Nonnegative final int nLen,
                                      @NonNull final Writer aWriter) throws IOException
  {
    final MultiCharReplacer aReplacer = _findReplacer (eXMLVersion, eXMLCharMode);
    if (aReplacer == null)
    {
      // Nothing to replace
      // TODO write code points as XML entities
      aWriter.write (aChars, nOfs, nLen);
    }
    else
    {
      // TODO write code points as XML entities
      aReplacer.replaceTo (aChars, nOfs, nLen, aWriter);
    }
  }

  /**
   * Mask (escape) the specified XML text and write it to the given {@link Writer}.
   *
   * @param eXMLVersion
   *        The XML serialization version. May not be <code>null</code>.
   * @param eXMLCharMode
   *        The XML character mode. May not be <code>null</code>.
   * @param eIncorrectCharHandling
   *        How to handle incorrect characters. May not be <code>null</code>.
   * @param s
   *        The string to mask. May be <code>null</code> or empty.
   * @param aWriter
   *        The writer to write to. May not be <code>null</code>.
   * @throws IOException
   *         In case of a write error
   */
  public static void maskXMLTextTo (@NonNull final EXMLSerializeVersion eXMLVersion,
                                    @NonNull final EXMLCharMode eXMLCharMode,
                                    @NonNull final EXMLIncorrectCharacterHandling eIncorrectCharHandling,
                                    @Nullable final String s,
                                    @NonNull @WillNotClose final Writer aWriter) throws IOException
  {
    if (StringHelper.isEmpty (s))
      return;

    // Copy the characters once, so that the character check and the replacement both work on an
    // array, which is much faster than accessing the String char by char
    final char [] aChars = s.toCharArray ();
    maskXMLTextTo (eXMLVersion, eXMLCharMode, eIncorrectCharHandling, aChars, 0, aChars.length, aWriter);
  }

  /**
   * Mask (escape) the specified XML text from a char array and write it to the given
   * {@link Writer}.
   *
   * @param eXMLVersion
   *        The XML serialization version. May not be <code>null</code>.
   * @param eXMLCharMode
   *        The XML character mode. May not be <code>null</code>.
   * @param eIncorrectCharHandling
   *        How to handle incorrect characters. May not be <code>null</code>.
   * @param aSrcText
   *        The source text as a char array. May not be <code>null</code>.
   * @param nOfs
   *        The offset into the char array to start reading.
   * @param nLen
   *        The number of chars to read from the char array.
   * @param aWriter
   *        The writer to write to. May not be <code>null</code>.
   * @throws IOException
   *         In case of a write error
   */
  public static void maskXMLTextTo (@NonNull final EXMLSerializeVersion eXMLVersion,
                                    @NonNull final EXMLCharMode eXMLCharMode,
                                    @NonNull final EXMLIncorrectCharacterHandling eIncorrectCharHandling,
                                    final char @NonNull [] aSrcText,
                                    @Nonnegative final int nOfs,
                                    @Nonnegative final int nLen,
                                    @NonNull @WillNotClose final Writer aWriter) throws IOException
  {
    if (nLen == 0)
      return;

    // Leading characters that are neither invalid nor masked (usually all of them) are written
    // as they are, so they are scanned only once
    final int nPlainLen = _getPlainASCIILength (eXMLVersion, eXMLCharMode, aSrcText, nOfs, nLen);
    if (nPlainLen == nLen)
    {
      aWriter.write (aSrcText, nOfs, nLen);
      return;
    }

    // 1. do incorrect character handling
    if (eIncorrectCharHandling.isTestRequired () &&
        XMLCharHelper.containsInvalidXMLChar (eXMLVersion,
                                              eXMLCharMode,
                                              aSrcText,
                                              nOfs + nPlainLen,
                                              nLen - nPlainLen))
    {
      final ICommonsOrderedSet <Character> aAllInvalidChars = XMLCharHelper.getAllInvalidXMLChars (eXMLVersion,
                                                                                                   eXMLCharMode,
                                                                                                   aSrcText,
                                                                                                   nOfs,
                                                                                                   nLen);
      // Here we can convert, because this part should not be called very
      // often
      final String s = new String (aSrcText, nOfs, nLen);
      eIncorrectCharHandling.notifyOnInvalidXMLCharacter (s, aAllInvalidChars);
      if (eIncorrectCharHandling.isReplaceWithNothing ())
      {
        final char [] aSrcMap = _getAsCharArray (aAllInvalidChars);
        final char [] [] aDstMap = _createEmptyReplacement (aSrcMap);

        final char [] aChars = StringReplace.replaceMultiple (s, aSrcMap, aDstMap);
        // Something left after replacement?
        if (aChars.length > 0)
          _maskXMLTextTo (eXMLVersion, eXMLCharMode, aChars, 0, aChars.length, aWriter);
        return;
      }
    }

    // 2. perform entity replacements if necessary
    if (nPlainLen > 0)
      aWriter.write (aSrcText, nOfs, nPlainLen);
    _maskXMLTextTo (eXMLVersion, eXMLCharMode, aSrcText, nOfs + nPlainLen, nLen - nPlainLen, aWriter);
  }
}
