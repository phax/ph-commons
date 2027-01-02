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
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.nio.charset.StandardCharsets;

import org.jspecify.annotations.NonNull;
import org.junit.Test;

import com.helger.base.codec.DecodeException;

/**
 * Test class for class {@link RFC3986Codec}.
 *
 * @author Philip Helger
 */
public final class RFC3986CodecTest
{
  @Test
  public void testDecode ()
  {
    final String sEncoded = "https://staging-smp.nymus.eu/iso6523-actorid-upis%3A%3A9925%3Abe0758688864/services/busdox-docid-qns%3A%3Aurn%3Aoasis%3Anames%3Aspecification%3Aubl%3Aschema%3Axsd%3ACreditNote-2%3A%3ACreditNote%23%23urn%3Acen.eu%3Aen16931%3A2017%23compliant%23urn%3Afdc%3Apeppol.eu%3A2017%3Apoacc%3Abilling%3A3.0%3A%3A2.1";
    final String sDecoded = new RFC3986Codec ().getDecodedAsString (sEncoded, StandardCharsets.ISO_8859_1);
    assertEquals ("https://staging-smp.nymus.eu/iso6523-actorid-upis::9925:be0758688864/services/busdox-docid-qns::urn:oasis:names:specification:ubl:schema:xsd:CreditNote-2::CreditNote##urn:cen.eu:en16931:2017#compliant#urn:fdc:peppol.eu:2017:poacc:billing:3.0::2.1",
                  sDecoded);
  }

  @Test
  public void testLenientDefault ()
  {
    final RFC3986Codec aCodec = new RFC3986Codec ();
    assertTrue (RFC3986Codec.DEFAULT_LENIENT == aCodec.isLenient ());
    assertFalse (aCodec.isLenient ());

    assertSame (aCodec, aCodec.setLenient (true));
    assertTrue (aCodec.isLenient ());
    assertSame (aCodec, aCodec.setLenient (false));
    assertFalse (aCodec.isLenient ());
  }

  private static void _assertDecodeFails (@NonNull final RFC3986Codec aCodec, @NonNull final String sEncoded)
  {
    try
    {
      aCodec.getDecodedAsString (sEncoded, StandardCharsets.ISO_8859_1);
      fail ("Expected a DecodeException for '" + sEncoded + "'");
    }
    catch (final DecodeException ex)
    {
      // expected
    }
  }

  @Test
  public void testStrictPrematureEnd ()
  {
    final RFC3986Codec aCodec = new RFC3986Codec ();
    _assertDecodeFails (aCodec, "%");
    _assertDecodeFails (aCodec, "%%");
    _assertDecodeFails (aCodec, "%%%");
    _assertDecodeFails (aCodec, "%4");
    _assertDecodeFails (aCodec, "abc%");
    _assertDecodeFails (aCodec, "abc%4");
    _assertDecodeFails (aCodec, "a%41%");
  }

  @Test
  public void testLenientPrematureEnd ()
  {
    final RFC3986Codec aCodec = new RFC3986Codec ().setLenient (true);
    assertEquals ("%", aCodec.getDecodedAsString ("%", StandardCharsets.ISO_8859_1));
    assertEquals ("%4", aCodec.getDecodedAsString ("%4", StandardCharsets.ISO_8859_1));
    assertEquals ("%%", aCodec.getDecodedAsString ("%%", StandardCharsets.ISO_8859_1));
    assertEquals ("%%%", aCodec.getDecodedAsString ("%%%", StandardCharsets.ISO_8859_1));
    assertEquals ("abc%", aCodec.getDecodedAsString ("abc%", StandardCharsets.ISO_8859_1));
    assertEquals ("abc%4", aCodec.getDecodedAsString ("abc%4", StandardCharsets.ISO_8859_1));
    assertEquals ("a A%", aCodec.getDecodedAsString ("a+%41%", StandardCharsets.ISO_8859_1));
    assertEquals ("a A%4", aCodec.getDecodedAsString ("a+%41%4", StandardCharsets.ISO_8859_1));
    assertEquals ("%%", aCodec.getDecodedAsString ("%25%", StandardCharsets.ISO_8859_1));
    // A remaining char after the escape char is decoded like any other char
    assertEquals ("a% ", aCodec.getDecodedAsString ("a%+", StandardCharsets.ISO_8859_1));
  }

  @Test
  public void testStrictInvalidEscape ()
  {
    final RFC3986Codec aCodec = new RFC3986Codec ();
    _assertDecodeFails (aCodec, "%XY");
    _assertDecodeFails (aCodec, "%4G");
    _assertDecodeFails (aCodec, "%G4");
    _assertDecodeFails (aCodec, "%%41");
    _assertDecodeFails (aCodec, "100%+sure");
  }

  @Test
  public void testLenientInvalidEscape ()
  {
    final RFC3986Codec aCodec = new RFC3986Codec ().setLenient (true);
    assertEquals ("%XY", aCodec.getDecodedAsString ("%XY", StandardCharsets.ISO_8859_1));
    assertEquals ("%4G", aCodec.getDecodedAsString ("%4G", StandardCharsets.ISO_8859_1));
    assertEquals ("%G4", aCodec.getDecodedAsString ("%G4", StandardCharsets.ISO_8859_1));

    // The chars after an invalid escape char are decoded as usual
    assertEquals ("%A", aCodec.getDecodedAsString ("%%41", StandardCharsets.ISO_8859_1));
    assertEquals ("%GA", aCodec.getDecodedAsString ("%G%41", StandardCharsets.ISO_8859_1));
    assertEquals ("100% sure", aCodec.getDecodedAsString ("100%+sure", StandardCharsets.ISO_8859_1));
    assertEquals ("a%zzA b", aCodec.getDecodedAsString ("a%zz%41+b", StandardCharsets.ISO_8859_1));
    assertEquals ("%%%", aCodec.getDecodedAsString ("%%%", StandardCharsets.ISO_8859_1));

    // Non-ASCII bytes after the escape char
    final byte [] aNonAscii = { '%', (byte) 0xE4, (byte) 0xF6 };
    assertArrayEquals (aNonAscii, aCodec.getDecoded (aNonAscii));
  }

  @Test
  public void testLenientValidInputUnchanged ()
  {
    final RFC3986Codec aStrict = new RFC3986Codec ();
    final RFC3986Codec aLenient = new RFC3986Codec ().setLenient (true);
    for (final String s : new String [] { "", "abc", "Hello+World", "a%20b", "%41%42%43", "%C3%B6" })
      assertEquals (aStrict.getDecodedAsString (s, StandardCharsets.ISO_8859_1),
                    aLenient.getDecodedAsString (s, StandardCharsets.ISO_8859_1));
  }

  @Test
  public void testLenientWithOffsetAndLength ()
  {
    final byte [] aEncoded = "x%41%42y".getBytes (StandardCharsets.ISO_8859_1);

    // The range ends one char after the escape char, although the buffer continues
    final RFC3986Codec aStrict = new RFC3986Codec ();
    try
    {
      aStrict.getDecoded (aEncoded, 1, 5);
      fail ();
    }
    catch (final DecodeException ex)
    {
      // expected
    }

    final RFC3986Codec aLenient = new RFC3986Codec ().setLenient (true);
    assertEquals ("A%4", aLenient.getDecodedAsString (aEncoded, 1, 5, StandardCharsets.ISO_8859_1));
    // The range ends directly after the escape char
    assertEquals ("A%", aLenient.getDecodedAsString (aEncoded, 1, 4, StandardCharsets.ISO_8859_1));
    // The full range
    assertEquals ("xABy", aLenient.getDecodedAsString (aEncoded, StandardCharsets.ISO_8859_1));
  }
}
