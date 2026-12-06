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
package com.helger.base.io.nonblocking;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.IOException;

import org.junit.Test;

/**
 * Test class for class {@link NonBlockingStringReader}.
 *
 * @author Philip Helger
 */
public final class NonBlockingStringReaderTest
{
  @Test
  public void testOffsetAndLength () throws IOException
  {
    final char [] aChars = "0123456789".toCharArray ();
    try (final NonBlockingStringReader aReader = new NonBlockingStringReader (aChars, 2, 3))
    {
      assertEquals ('2', aReader.read ());
      assertEquals ('3', aReader.read ());
      assertEquals ('4', aReader.read ());
      assertEquals (-1, aReader.read ());
      assertEquals (0, aReader.skip (5));
    }

    try (final NonBlockingStringReader aReader = new NonBlockingStringReader ("0123456789", 5, 5))
    {
      final char [] aBuf = new char [10];
      assertEquals (5, aReader.read (aBuf, 0, aBuf.length));
      assertEquals ("56789", new String (aBuf, 0, 5));
      assertEquals (-1, aReader.read (aBuf, 0, aBuf.length));
    }

    try (final NonBlockingStringReader aReader = new NonBlockingStringReader ("0123456789", 4, 4))
    {
      assertEquals (2, aReader.skip (2));
      // Skipping is bounded by the end of the data
      assertEquals (2, aReader.skip (10));
      assertEquals (-1, aReader.read ());
    }
  }

  @Test
  public void testStringAndCharArraySourceBehaveEqual () throws IOException
  {
    final String sSrc = "abcdefghij\u00e4\u20ac";
    for (int nSrc = 0; nSrc < 2; ++nSrc)
    {
      try (final NonBlockingStringReader aReader = nSrc == 0 ? new NonBlockingStringReader (sSrc, 1, 11)
                                                             : new NonBlockingStringReader (sSrc.toCharArray (), 1, 11))
      {
        assertTrue (aReader.ready ());
        assertEquals ('b', aReader.read ());
        aReader.mark (0);
        final char [] aBuf = new char [4];
        assertEquals (3, aReader.read (aBuf, 1, 3));
        assertArrayEquals (new char [] { 0, 'c', 'd', 'e' }, aBuf);
        // Skip backwards
        assertEquals (-2, aReader.skip (-2));
        assertEquals ('d', aReader.read ());
        aReader.reset ();
        assertEquals ('c', aReader.read ());
        // Skipping backwards is bounded by the offset
        assertEquals (-2, aReader.skip (-100));
        assertEquals ('b', aReader.read ());
        assertEquals (10, aReader.skip (100));
        assertEquals (-1, aReader.read ());
        assertEquals (-1, aReader.read (aBuf, 0, 4));
        assertEquals (0, aReader.read (aBuf, 0, 0));
      }
    }

    try (final NonBlockingStringReader aReader = new NonBlockingStringReader (sSrc))
    {
      final char [] aBuf = new char [20];
      assertEquals (sSrc.length (), aReader.read (aBuf, 0, aBuf.length));
      assertEquals (sSrc, new String (aBuf, 0, sSrc.length ()));
    }
  }

  @SuppressWarnings ("resource")
  @Test
  public void testInvalidStringOffsetAndLength ()
  {
    try
    {
      new NonBlockingStringReader ("abc", -1, 1);
      fail ();
    }
    catch (final IllegalArgumentException ex)
    {
      // expected
    }
    try
    {
      new NonBlockingStringReader ("abc", 1, -1);
      fail ();
    }
    catch (final IllegalArgumentException ex)
    {
      // expected
    }
    try
    {
      new NonBlockingStringReader ("abc", 2, 2);
      fail ();
    }
    catch (final IllegalArgumentException ex)
    {
      // expected
    }
    try
    {
      new NonBlockingStringReader ((String) null);
      fail ();
    }
    catch (final NullPointerException ex)
    {
      // expected
    }
  }

  @Test
  public void testClosed () throws IOException
  {
    for (int nSrc = 0; nSrc < 2; ++nSrc)
    {
      final NonBlockingStringReader aReader = nSrc == 0 ? new NonBlockingStringReader ("abc")
                                                        : new NonBlockingStringReader ("abc".toCharArray ());
      assertEquals ('a', aReader.read ());
      aReader.close ();
      // Closing twice has no effect
      aReader.close ();
      try
      {
        aReader.read ();
        fail ();
      }
      catch (final IOException ex)
      {
        // expected
      }
      try
      {
        aReader.read (new char [2], 0, 2);
        fail ();
      }
      catch (final IOException ex)
      {
        // expected
      }
      try
      {
        aReader.ready ();
        fail ();
      }
      catch (final IOException ex)
      {
        // expected
      }
    }
  }
}
