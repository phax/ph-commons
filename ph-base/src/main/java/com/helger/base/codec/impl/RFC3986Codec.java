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
import java.io.OutputStream;
import java.util.BitSet;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.Nonnegative;
import com.helger.annotation.WillNotClose;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.base.codec.DecodeException;
import com.helger.base.codec.EncodeException;
import com.helger.base.codec.IByteArrayCodec;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.string.StringHex;

/**
 * Encoder and decoder for URL stuff based on RFC 3986.
 *
 * @author Philip Helger
 */
@NotThreadSafe
public class RFC3986Codec implements IByteArrayCodec
{
  /**
   * By default decoding is strict.
   *
   * @since 12.9.5
   */
  public static final boolean DEFAULT_LENIENT = false;

  private static final byte ESCAPE_CHAR = '%';
  private static final byte SPACE = ' ';
  private static final byte PLUS = '+';

  /**
   * BitSet of RFC 3986 unreserved characters
   */
  private static final BitSet PRINTABLE_CHARS_RFC3986 = new BitSet (256);

  static
  {
    // alpha characters
    for (int i = 'a'; i <= 'z'; i++)
      PRINTABLE_CHARS_RFC3986.set (i);
    for (int i = 'A'; i <= 'Z'; i++)
      PRINTABLE_CHARS_RFC3986.set (i);
    // numeric characters
    for (int i = '0'; i <= '9'; i++)
      PRINTABLE_CHARS_RFC3986.set (i);
    // special chars
    PRINTABLE_CHARS_RFC3986.set ('-');
    PRINTABLE_CHARS_RFC3986.set ('_');
    PRINTABLE_CHARS_RFC3986.set ('.');
    PRINTABLE_CHARS_RFC3986.set ('~');
    // blank to be replaced with +
    PRINTABLE_CHARS_RFC3986.set (SPACE);
    // Apache Http-client also adds "*" to printable chars
  }

  /**
   * @return A copy of the default bit set to be used. Never <code>null</code>.
   */
  @NonNull
  @ReturnsMutableCopy
  public static BitSet getDefaultPrintableChars ()
  {
    return (BitSet) PRINTABLE_CHARS_RFC3986.clone ();
  }

  private final BitSet m_aPrintableChars;
  private boolean m_bLenient = DEFAULT_LENIENT;

  /**
   * Default constructor with the RFC 3986 printable characters.
   */
  public RFC3986Codec ()
  {
    this (PRINTABLE_CHARS_RFC3986);
  }

  /**
   * Constructor with an arbitrary set of printable characters.
   *
   * @param aPrintableChars
   *        The printable character BitSet to use. May not be <code>null</code>.
   */
  public RFC3986Codec (@NonNull final BitSet aPrintableChars)
  {
    m_aPrintableChars = (BitSet) aPrintableChars.clone ();
  }

  /**
   * @return A copy of the default bit set to be used. Never <code>null</code>.
   */
  @NonNull
  @ReturnsMutableCopy
  public BitSet getPrintableChars ()
  {
    return (BitSet) m_aPrintableChars.clone ();
  }

  /**
   * @return <code>true</code> if decoding is lenient, <code>false</code> if it is strict. Default is
   *         {@link #DEFAULT_LENIENT}.
   * @since 12.9.5
   */
  public boolean isLenient ()
  {
    return m_bLenient;
  }

  /**
   * Enable or disable lenient decoding. In lenient mode an escape character that is not followed by
   * two hex digits (because the input ends early or because the following characters are no hex
   * digits) is kept as is, instead of throwing a {@link DecodeException}. The characters following
   * such an escape character are decoded as usual.
   *
   * @param bLenient
   *        <code>true</code> to enable lenient decoding, <code>false</code> to disable it.
   * @return this for chaining
   * @since 12.9.5
   */
  @NonNull
  public RFC3986Codec setLenient (final boolean bLenient)
  {
    m_bLenient = bLenient;
    return this;
  }

  /**
   * Encodes byte into its URL representation.
   *
   * @param b
   *        byte to encode
   * @param aOS
   *        the output stream to write to. May not be <code>null</code>.
   * @throws IOException
   *         In case writing to the OutputStream failed
   */
  public static final void writeEncodedURLByte (final int b,
                                                @NonNull @WillNotClose final OutputStream aOS) throws IOException
  {
    // Hex chars should be upper case as defined in RFC 3986 section 2.1
    final char cHigh = StringHex.getHexCharUpperCase ((b >> 4) & 0xF);
    final char cLow = StringHex.getHexCharUpperCase (b & 0xF);
    aOS.write (ESCAPE_CHAR);
    aOS.write (cHigh);
    aOS.write (cLow);
  }

  /**
   * {@inheritDoc}
   */
  public void encode (final byte @Nullable [] aDecodedBuffer,
                      @Nonnegative final int nOfs,
                      @Nonnegative final int nLen,
                      @NonNull @WillNotClose final OutputStream aOS)
  {
    if (aDecodedBuffer == null || nLen == 0)
      return;

    try
    {
      for (int i = 0; i < nLen; ++i)
      {
        final int b = aDecodedBuffer[nOfs + i] & 0xff;
        if (m_aPrintableChars.get (b))
        {
          if (b == SPACE)
            aOS.write (PLUS);
          else
            aOS.write (b);
        }
        else
        {
          writeEncodedURLByte (b, aOS);
        }
      }
    }
    catch (final IOException ex)
    {
      throw new EncodeException ("Failed to encode URL", ex);
    }
  }

  /**
   * {@inheritDoc}
   */
  public void decode (final byte @Nullable [] aEncodedBuffer,
                      @Nonnegative final int nOfs,
                      @Nonnegative final int nLen,
                      @NonNull @WillNotClose final OutputStream aOS)
  {
    if (aEncodedBuffer == null || nLen == 0)
      return;

    ValueEnforcer.isArrayOfsLen (aEncodedBuffer, nOfs, nLen);

    try
    {
      for (int nIdx = 0; nIdx < nLen; nIdx++)
      {
        final int b = aEncodedBuffer[nOfs + nIdx];
        if (b == PLUS)
          aOS.write (SPACE);
        else
          if (b == ESCAPE_CHAR)
          {
            // Escape char found
            if (nIdx >= nLen - 2)
            {
              // Not enough chars left for decoding
              if (!m_bLenient)
                throw new DecodeException ("Invalid URL encoding. Premature end of input after escape char");

              // Keep the escape char "as is" - a remaining char is handled by the next loop iteration
              aOS.write (b);
            }
            else
            {
              final char cHigh = (char) aEncodedBuffer[nOfs + nIdx + 1];
              final char cLow = (char) aEncodedBuffer[nOfs + nIdx + 2];
              final int nDecodedValue = StringHex.getHexByte (cHigh, cLow);
              if (nDecodedValue < 0)
              {
                // Invalid escape sequence
                if (!m_bLenient)
                  throw new DecodeException ("Invalid URL encoding for " + (int) cHigh + " and " + (int) cLow);

                // Keep the escape char "as is" - the following chars are handled by the next loop
                // iterations
                aOS.write (b);
              }
              else
              {
                nIdx += 2;
                aOS.write (nDecodedValue);
              }
            }
          }
          else
          {
            // Printable char
            aOS.write (b);
          }
      }
    }
    catch (final IOException ex)
    {
      throw new DecodeException ("Failed to decode URL part according to RFC 3986", ex);
    }
  }
}
