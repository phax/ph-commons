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
package com.helger.base.codec.impl;

import java.io.IOException;
import java.io.Writer;
import java.nio.CharBuffer;
import java.util.BitSet;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.Nonnegative;
import com.helger.annotation.WillNotClose;
import com.helger.annotation.concurrent.Immutable;
import com.helger.base.codec.DecodeException;
import com.helger.base.codec.EncodeException;
import com.helger.base.codec.ICharArrayCodec;
import com.helger.base.codec.RFC5234Helper;
import com.helger.base.string.StringHelper;

/**
 * Codec for RFC 2616 (HTTP/1.1) HTTP header values.
 *
 * @author Philip Helger
 * @since 9.3.6
 */
@Immutable
public class RFC2616Codec implements ICharArrayCodec
{
  private static final char QUOTE_CHAR = '"';
  private static final char ESCAPE_CHAR = '\\';

  // Non-token chars according to RFC 2616
  private static final BitSet NON_TOKEN_RFC2616 = new BitSet (256);

  static
  {
    for (int i = RFC5234Helper.CHECK_RANGE_MIN_INCL; i <= RFC5234Helper.CHECK_RANGE_MAX_INCL; ++i)
      if (RFC5234Helper.isCtl (i) || RFC5234Helper.isSP (i) || RFC5234Helper.isHTab (i))
        NON_TOKEN_RFC2616.set (i);
    NON_TOKEN_RFC2616.set ('(');
    NON_TOKEN_RFC2616.set (')');
    NON_TOKEN_RFC2616.set ('<');
    NON_TOKEN_RFC2616.set ('>');
    NON_TOKEN_RFC2616.set ('@');
    NON_TOKEN_RFC2616.set (',');
    NON_TOKEN_RFC2616.set (';');
    NON_TOKEN_RFC2616.set (':');
    NON_TOKEN_RFC2616.set ('\\');
    NON_TOKEN_RFC2616.set ('"');
    NON_TOKEN_RFC2616.set ('/');
    NON_TOKEN_RFC2616.set ('[');
    NON_TOKEN_RFC2616.set (']');
    NON_TOKEN_RFC2616.set ('?');
    NON_TOKEN_RFC2616.set ('=');
    NON_TOKEN_RFC2616.set ('{');
    NON_TOKEN_RFC2616.set ('}');
  }

  private static boolean _isToken (@NonNull final CharSequence aChars)
  {
    // May not be empty
    final int nLen = aChars.length ();
    if (nLen == 0)
      return false;

    // No forbidden chars may be present
    for (int i = 0; i < nLen; ++i)
      if (NON_TOKEN_RFC2616.get (aChars.charAt (i)))
        return false;
    return true;
  }

  /**
   * Check if the passed string is a valid RFC 2616 token (i.e. contains no non-token characters).
   *
   * @param s
   *        The string to check. May be <code>null</code>.
   * @return <code>true</code> if the string is a valid token, <code>false</code> otherwise.
   */
  public static boolean isToken (@Nullable final String s)
  {
    // May not be empty
    if (s == null)
      return false;

    return _isToken (s);
  }

  /**
   * Check if the passed char array is a valid RFC 2616 token.
   *
   * @param aChars
   *        The char array to check. May be <code>null</code>.
   * @return <code>true</code> if the char array is a valid token, <code>false</code> otherwise.
   */
  public static boolean isToken (final char @Nullable [] aChars)
  {
    // May not be empty
    if (aChars == null)
      return false;

    return _isToken (CharBuffer.wrap (aChars));
  }

  /**
   * Check if the passed string looks like it might be RFC 2616 encoded (starts and ends with a
   * double quote character).
   *
   * @param s
   *        The string to check. May be <code>null</code>.
   * @return <code>true</code> if the string might be encoded, <code>false</code> otherwise.
   */
  public static boolean isMaybeEncoded (@Nullable final String s)
  {
    return s != null && s.length () >= 2 && s.charAt (0) == QUOTE_CHAR && StringHelper.getLastChar (s) == QUOTE_CHAR;
  }

  /**
   * Check if the passed char array looks like it might be RFC 2616 encoded (starts and ends with a
   * double quote character).
   *
   * @param s
   *        The char array to check. May be <code>null</code>.
   * @return <code>true</code> if the char array might be encoded, <code>false</code> otherwise.
   */
  public static boolean isMaybeEncoded (final char @Nullable [] s)
  {
    return s != null && s.length >= 2 && s[0] == QUOTE_CHAR && s[s.length - 1] == QUOTE_CHAR;
  }

  /**
   * Constructor.
   */
  public RFC2616Codec ()
  {}

  @Nonnegative
  @Override
  public int getMaximumEncodedLength (@Nonnegative final int nDecodedLen)
  {
    // Worst case: each char needs quoting
    return 1 + 2 * nDecodedLen + 1;
  }

  /**
   * {@inheritDoc}
   */
  public void encode (final char @Nullable [] aDecodedBuffer,
                      @Nonnegative final int nOfs,
                      @Nonnegative final int nLen,
                      @NonNull @WillNotClose final Writer aWriter)
  {
    // Length 0 is okay, because it results in an empty string
    if (aDecodedBuffer == null)
      return;

    try
    {
      // Opening quote
      aWriter.write (QUOTE_CHAR);

      for (int i = 0; i < nLen; ++i)
      {
        final char b = aDecodedBuffer[nOfs + i];
        if (b == ESCAPE_CHAR || b == QUOTE_CHAR)
          aWriter.write (ESCAPE_CHAR);
        aWriter.write (b);
      }

      // closing quote
      aWriter.write (QUOTE_CHAR);
    }
    catch (final IOException ex)
    {
      throw new EncodeException ("Failed to encode RFC2616", ex);
    }
  }

  @Nonnegative
  @Override
  public int getMaximumDecodedLength (@Nonnegative final int nEncodedLen)
  {
    if (nEncodedLen < 2)
      return 0;
    // Without leading and trailing quote
    return nEncodedLen - 2;
  }

  /**
   * {@inheritDoc}
   */
  public void decode (final char @Nullable [] aEncodedBuffer,
                      @Nonnegative final int nOfs,
                      @Nonnegative final int nLen,
                      @NonNull @WillNotClose final Writer aWriter)
  {
    if (aEncodedBuffer == null)
      return;

    if (nLen < 2)
      throw new DecodeException ("At least the 2 quote characters must be present. Provided length is only " + nLen);

    if (aEncodedBuffer[nOfs] != QUOTE_CHAR)
      throw new DecodeException ("The provided bytes does not seem to be encoded. The first byte is not the double quote character.");
    final int nLastOfs = nOfs + nLen - 1;
    if (aEncodedBuffer[nLastOfs] != QUOTE_CHAR)
      throw new DecodeException ("The provided bytes does not seem to be encoded. The last byte is not the double quote character.");

    try
    {
      for (int i = nOfs + 1; i < nLastOfs; ++i)
      {
        final char c = aEncodedBuffer[i];
        if (c == ESCAPE_CHAR)
        {
          if (i == nLastOfs - 1)
            throw new DecodeException ("The encoded string seems to be cut. The second last character cannot be an escape character.");
          ++i;
          aWriter.write (aEncodedBuffer[i]);
        }
        else
          aWriter.write (c);
      }
    }
    catch (final IOException ex)
    {
      throw new DecodeException ("Failed to decode RFC2616", ex);
    }
  }
}
