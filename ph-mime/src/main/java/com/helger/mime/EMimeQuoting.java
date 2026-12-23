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
package com.helger.mime;

import java.nio.charset.StandardCharsets;
import java.util.BitSet;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.Nonempty;
import com.helger.annotation.style.UnsupportedOperation;
import com.helger.base.codec.impl.QuotedPrintableCodec;
import com.helger.base.codec.impl.RFC3986Codec;
import com.helger.mime.parse.MimeTypeParser;

/**
 * Defines the possible MIME type parameter value quotings
 *
 * @author Philip Helger
 */
public enum EMimeQuoting
{
  /**
   * Create a quoted string according to RFC 822 (surrounding everything in double-quotes and
   * masking using backslash).<br>
   * Example: <code>foo bar</code> results in <code>"foo bar"</code>
   */
  QUOTED_STRING
  {
    @Override
    @NonNull
    @Nonempty
    public String getQuotedString (@NonNull @Nonempty final String sUnquotedString)
    {
      final StringBuilder aSB = new StringBuilder (sUnquotedString.length () * 2);
      aSB.append (QUOTED_STRING_SEPARATOR_CHAR);
      final int nLen = sUnquotedString.length ();
      for (int i = 0; i < nLen; ++i)
      {
        final char c = sUnquotedString.charAt (i);
        if (c == QUOTED_STRING_SEPARATOR_CHAR || c == QUOTED_STRING_MASK_CHAR)
        {
          // Mask char
          aSB.append (QUOTED_STRING_MASK_CHAR).append (c);
        }
        else
          aSB.append (c);
      }
      return aSB.append (QUOTED_STRING_SEPARATOR_CHAR).toString ();
    }

    @Override
    @NonNull
    @Nonempty
    @UnsupportedOperation
    public String getUnquotedString (@NonNull @Nonempty final String sQuotedString)
    {
      throw new UnsupportedOperationException ("This is handled directly inside the MimeTypeParser!");
    }
  },

  /**
   * Create a quoted printable String. Replace all non-printable characters with =XY where XY is the
   * hex encoding of the char.<br>
   * Example: <code>foo bar</code> results in <code>foo=20bar</code>
   */
  QUOTED_PRINTABLE
  {
    @Override
    @NonNull
    @Nonempty
    public String getQuotedString (@NonNull @Nonempty final String sUnquotedString)
    {
      // Use a special BitSet
      return new QuotedPrintableCodec (PRINTABLE_QUOTED_PRINTABLE).getEncodedAsString (sUnquotedString,
                                                                                       StandardCharsets.UTF_8);
    }

    @Override
    @NonNull
    @Nonempty
    public String getUnquotedString (@NonNull @Nonempty final String sQuotedString)
    {
      // Use default BitSet for decoding!
      return new QuotedPrintableCodec ().getDecodedAsString (sQuotedString, StandardCharsets.UTF_8);
    }
  },

  /**
   * Create a URL escaped String. Replace all non-printable characters with %XY where XY is the hex
   * encoding of the char. Special note: space (ASCII 20) should be escaped as "%20" and not as
   * "+".<br>
   * Example: <code>foo bar</code> results in <code>foo%20bar</code>
   */
  URL_ESCAPE
  {
    @Override
    @NonNull
    @Nonempty
    public String getQuotedString (@NonNull @Nonempty final String sUnquotedString)
    {
      // Use a special BitSet
      return new RFC3986Codec (PRINTABLE_URL).getEncodedAsString (sUnquotedString, StandardCharsets.UTF_8);
    }

    @Override
    @NonNull
    @Nonempty
    public String getUnquotedString (@NonNull @Nonempty final String sQuotedString)
    {
      return new RFC3986Codec (PRINTABLE_URL).getDecodedAsString (sQuotedString, StandardCharsets.UTF_8);
    }
  };

  public static final char QUOTED_STRING_SEPARATOR_CHAR = '"';
  public static final char QUOTED_STRING_MASK_CHAR = '\\';

  private static final BitSet PRINTABLE_QUOTED_PRINTABLE = QuotedPrintableCodec.getDefaultPrintableChars ();
  private static final BitSet PRINTABLE_URL = RFC3986Codec.getDefaultPrintableChars ();

  static
  {
    // Modify BitSets
    PRINTABLE_QUOTED_PRINTABLE.set ('\t', false);
    PRINTABLE_QUOTED_PRINTABLE.set (' ', false);
    PRINTABLE_URL.set (' ', false);

    for (final char c : MimeTypeParser.getAllTSpecialChars ())
    {
      PRINTABLE_QUOTED_PRINTABLE.set (c, false);
      PRINTABLE_URL.set (c, false);
    }
  }

  /**
   * Get the quoted representation of the provided string.
   *
   * @param sUnquotedString
   *        The unquoted string. May neither be <code>null</code> nor empty.
   * @return The quoted string. Never <code>null</code> nor empty.
   */
  @NonNull
  @Nonempty
  public abstract String getQuotedString (@NonNull @Nonempty String sUnquotedString);

  /**
   * Get the unquoted representation of the provided quoted string.
   *
   * @param sQuotedString
   *        The quoted string. May neither be <code>null</code> nor empty.
   * @return The unquoted string. Never <code>null</code> nor empty.
   */
  @NonNull
  @Nonempty
  public abstract String getUnquotedString (@NonNull @Nonempty String sQuotedString);

  /**
   * @return <code>true</code> if this == {@link #QUOTED_STRING}, <code>false</code> otherwise.
   */
  public boolean isQuotedString ()
  {
    return this == EMimeQuoting.QUOTED_STRING;
  }

  /**
   * Check if a value that is a valid token must still be quoted. This is the case if the value
   * contains characters that the unquoting of this algorithm interprets, because the parser unquotes
   * every value except for {@link #QUOTED_STRING}.
   *
   * @param sValue
   *        The token value to check. May not be <code>null</code>.
   * @return <code>true</code> if the value must be quoted.
   */
  boolean isTokenQuotingRequired (@NonNull final String sValue)
  {
    // '%' starts an escape sequence and '+' is decoded to a space - both are token chars. The escape
    // char of quoted printable ('=') is no token char, so such values are always quoted.
    return this == EMimeQuoting.URL_ESCAPE && (sValue.indexOf ('%') >= 0 || sValue.indexOf ('+') >= 0);
  }
}
