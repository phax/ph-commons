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

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.BitSet;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.junit.Test;

import com.helger.base.codec.DecodeException;
import com.helger.unittest.property.Generators;
import com.helger.unittest.property.IGenerator;
import com.helger.unittest.property.PropertyChecker;

/**
 * Property based tests for the URL escaping and unescaping of {@link RFC3986Codec}, in strict and in
 * lenient mode.
 *
 * @author Philip Helger
 */
public final class RFC3986CodecPropertyTest
{
  /**
   * Input with many escape chars, hex digits, non-hex characters and '+', so that valid, invalid and
   * incomplete escape sequences are all frequent.
   */
  private static final IGenerator <byte []> ESCAPE_HEAVY_INPUT = Generators.strings ("%+0123456789abcdefABCDEFGxyz \u00e4",
                                                                                     0,
                                                                                     40)
                                                                           .map (s -> s.getBytes (StandardCharsets.ISO_8859_1));

  private static int _getHexValue (final int b)
  {
    if (b >= '0' && b <= '9')
      return b - '0';
    if (b >= 'a' && b <= 'f')
      return b - 'a' + 10;
    if (b >= 'A' && b <= 'F')
      return b - 'A' + 10;
    return -1;
  }

  /**
   * Simple reference implementation of the decoding, used as an oracle.
   *
   * @param aEncoded
   *        The encoded bytes. May not be <code>null</code>.
   * @param bLenient
   *        <code>true</code> to keep an escape char that is not followed by two hex digits,
   *        <code>false</code> to reject such input.
   * @return The decoded bytes or <code>null</code> if strict decoding found an invalid escape
   *         sequence.
   */
  private static byte @Nullable [] _referenceDecode (final byte @NonNull [] aEncoded, final boolean bLenient)
  {
    final byte [] aResult = new byte [aEncoded.length];
    int nResultLen = 0;
    int nIdx = 0;
    while (nIdx < aEncoded.length)
    {
      final byte b = aEncoded[nIdx];
      if (b == '+')
      {
        aResult[nResultLen++] = ' ';
        nIdx++;
      }
      else
        if (b == '%')
        {
          final int nHigh = nIdx + 1 < aEncoded.length ? _getHexValue (aEncoded[nIdx + 1] & 0xff) : -1;
          final int nLow = nIdx + 2 < aEncoded.length ? _getHexValue (aEncoded[nIdx + 2] & 0xff) : -1;
          if (nHigh >= 0 && nLow >= 0)
          {
            aResult[nResultLen++] = (byte) (nHigh * 16 + nLow);
            nIdx += 3;
          }
          else
          {
            if (!bLenient)
              return null;
            aResult[nResultLen++] = b;
            nIdx++;
          }
        }
        else
        {
          aResult[nResultLen++] = b;
          nIdx++;
        }
    }
    return Arrays.copyOf (aResult, nResultLen);
  }

  private static byte @Nullable [] _decodeOrNull (@NonNull final RFC3986Codec aCodec, final byte @NonNull [] aEncoded)
  {
    try
    {
      return aCodec.getDecoded (aEncoded);
    }
    catch (final DecodeException ex)
    {
      return null;
    }
  }

  /**
   * Model property: lenient decoding gives the same result as the reference implementation.
   */
  @Test
  public void testLenientMatchesReference ()
  {
    final RFC3986Codec aLenient = new RFC3986Codec ().setLenient (true);
    new PropertyChecker ().setTries (1000)
                          .forAll (ESCAPE_HEAVY_INPUT,
                                   aEncoded -> assertArrayEquals (_referenceDecode (aEncoded, true),
                                                                  aLenient.getDecoded (aEncoded)));
  }

  /**
   * Model property: strict decoding fails exactly when the reference implementation finds an
   * invalid escape sequence, and otherwise gives the same result.
   */
  @Test
  public void testStrictMatchesReference ()
  {
    final RFC3986Codec aStrict = new RFC3986Codec ();
    new PropertyChecker ().setTries (1000).forAll (ESCAPE_HEAVY_INPUT, aEncoded -> {
      final byte [] aExpected = _referenceDecode (aEncoded, false);
      if (aExpected == null)
        assertNull (_decodeOrNull (aStrict, aEncoded));
      else
        assertArrayEquals (aExpected, _decodeOrNull (aStrict, aEncoded));
    });
  }

  /**
   * Whenever strict decoding works, lenient decoding gives the same result.
   */
  @Test
  public void testLenientEqualsStrictIfStrictWorks ()
  {
    final RFC3986Codec aStrict = new RFC3986Codec ();
    final RFC3986Codec aLenient = new RFC3986Codec ().setLenient (true);
    new PropertyChecker ().setTries (1000).forAll (ESCAPE_HEAVY_INPUT, aEncoded -> {
      final byte [] aStrictDecoded = _decodeOrNull (aStrict, aEncoded);
      if (aStrictDecoded != null)
        assertArrayEquals (aStrictDecoded, aLenient.getDecoded (aEncoded));
    });
  }

  /**
   * Lenient decoding is the inverse of encoding, like strict decoding.
   */
  @Test
  public void testLenientRoundTrip ()
  {
    final RFC3986Codec aCodec = new RFC3986Codec ().setLenient (true);
    new PropertyChecker ().forAll (Generators.byteArrays (),
                                   aBytes -> assertArrayEquals (aBytes, aCodec.getDecoded (aCodec.getEncoded (aBytes))));
  }

  /**
   * Lenient decoding never throws, neither for arbitrary bytes nor for slightly broken encodings.
   */
  @Test
  public void testLenientNeverThrows ()
  {
    final RFC3986Codec aCodec = new RFC3986Codec ().setLenient (true);
    new PropertyChecker ().forAll (Generators.byteArrays (), aBytes -> assertNotNull (aCodec.getDecoded (aBytes)));
    new PropertyChecker ().setTries (1000)
                          .forAll (Generators.mutatedByteArrays (Generators.byteArrays ().map (aCodec::getEncoded)),
                                   aBytes -> assertNotNull (aCodec.getDecoded (aBytes)));
  }

  /**
   * Lenient decoding of a slice (offset and length) gives the same result as decoding a copy of that
   * slice. This matters, because an escape sequence may be cut at the end of the slice although the
   * buffer continues.
   */
  @Test
  public void testLenientSliceMatchesCopy ()
  {
    final RFC3986Codec aCodec = new RFC3986Codec ().setLenient (true);
    new PropertyChecker ().forAll (ESCAPE_HEAVY_INPUT,
                                   Generators.ints (0, Integer.MAX_VALUE),
                                   Generators.ints (0, Integer.MAX_VALUE),
                                   (aBytes, aOfs, aLen) -> {
                                     final int nOfs = aOfs.intValue () % (aBytes.length + 1);
                                     final int nLen = aLen.intValue () % (aBytes.length - nOfs + 1);
                                     assertArrayEquals (aCodec.getDecoded (Arrays.copyOfRange (aBytes, nOfs, nOfs + nLen)),
                                                        aCodec.getDecoded (aBytes, nOfs, nLen));
                                   });
  }

  /**
   * Lenient decoding keeps every escape char that does not start a valid escape sequence: an input
   * without '+' and without a valid escape sequence stays unchanged.
   */
  @Test
  public void testLenientKeepsInputWithoutValidEscapes ()
  {
    final RFC3986Codec aCodec = new RFC3986Codec ().setLenient (true);
    // '%' is never followed by two hex digits, because the alphabet contains no hex digits
    new PropertyChecker ().forAll (Generators.strings ("%Gxyz", 0, 40),
                                   sEncoded -> assertEquals (sEncoded,
                                                             aCodec.getDecodedAsString (sEncoded,
                                                                                        StandardCharsets.ISO_8859_1)));
  }

  /**
   * With an arbitrary set of printable chars (except '%' and '+', which would be ambiguous), the
   * encoded output only contains printable chars, '+' for a printable space and upper case escape
   * sequences, and decoding gives the original bytes.
   */
  @Test
  public void testRoundTripWithCustomPrintableChars ()
  {
    final IGenerator <BitSet> aPrintableChars = Generators.byteArrays (0, 100).map (aBytes -> {
      final BitSet aBS = new BitSet (256);
      for (final byte b : aBytes)
        aBS.set (b & 0xff);
      aBS.clear ('%');
      aBS.clear ('+');
      return aBS;
    });
    new PropertyChecker ().forAll (aPrintableChars, Generators.byteArrays (), (aPrintable, aBytes) -> {
      final RFC3986Codec aCodec = new RFC3986Codec (aPrintable);
      final byte [] aEncoded = aCodec.getEncoded (aBytes);
      int nIdx = 0;
      while (nIdx < aEncoded.length)
      {
        final int b = aEncoded[nIdx] & 0xff;
        if (b == '%')
        {
          assertTrue (nIdx + 2 < aEncoded.length);
          for (int i = 1; i <= 2; i++)
          {
            final int c = aEncoded[nIdx + i];
            assertTrue ("Not an upper case hex digit: " + c, (c >= '0' && c <= '9') || (c >= 'A' && c <= 'F'));
          }
          // A printable char is never escaped
          assertFalse (aPrintable.get (_getHexValue (aEncoded[nIdx + 1]) * 16 + _getHexValue (aEncoded[nIdx + 2])));
          nIdx += 3;
        }
        else
        {
          if (b == '+')
            assertTrue (aPrintable.get (' '));
          else
            assertTrue ("Not printable: " + b, aPrintable.get (b) && b != ' ');
          nIdx++;
        }
      }
      assertArrayEquals (aBytes, aCodec.getDecoded (aEncoded));
      assertArrayEquals (aBytes, new RFC3986Codec (aPrintable).setLenient (true).getDecoded (aEncoded));
    });
  }

  /**
   * Strict decoding of an escape heavy input either works or throws a {@link DecodeException}, and
   * lenient decoding of the same input never throws.
   */
  @Test
  public void testStrictOnlyThrowsDecodeException ()
  {
    final RFC3986Codec aStrict = new RFC3986Codec ();
    final RFC3986Codec aLenient = new RFC3986Codec ().setLenient (true);
    new PropertyChecker ().forAll (ESCAPE_HEAVY_INPUT, aEncoded -> {
      try
      {
        aStrict.getDecoded (aEncoded);
      }
      catch (final DecodeException ex)
      {
        try
        {
          aLenient.getDecoded (aEncoded);
        }
        catch (final DecodeException ex2)
        {
          fail ("Lenient decoding failed: " + ex2.getMessage ());
        }
      }
    });
  }
}
