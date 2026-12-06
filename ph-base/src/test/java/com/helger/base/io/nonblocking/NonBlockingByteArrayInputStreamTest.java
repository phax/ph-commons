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
import java.util.Arrays;
import java.util.concurrent.ThreadLocalRandom;

import org.junit.Test;

/**
 * Test class for class {@link NonBlockingByteArrayInputStream}.
 *
 * @author Philip Helger
 */
public final class NonBlockingByteArrayInputStreamTest
{
  @SuppressWarnings ("resource")
  @Test
  public void testAll () throws IOException
  {
    final byte [] buf = new byte [100];
    ThreadLocalRandom.current ().nextBytes (buf);
    try
    {
      new NonBlockingByteArrayInputStream (null);
      fail ();
    }
    catch (final NullPointerException ex)
    {}
    try
    {
      new NonBlockingByteArrayInputStream (null, 0, 100);
      fail ();
    }
    catch (final NullPointerException ex)
    {}
    try
    {
      new NonBlockingByteArrayInputStream (buf, -1, 100);
      fail ();
    }
    catch (final IllegalArgumentException ex)
    {}
    try
    {
      new NonBlockingByteArrayInputStream (buf, 0, 101);
      fail ();
    }
    catch (final IllegalArgumentException ex)
    {}
    try
    {
      new NonBlockingByteArrayInputStream (buf, 0, -1);
      fail ();
    }
    catch (final IllegalArgumentException ex)
    {}
    try
    {
      new NonBlockingByteArrayInputStream (buf, 90, 20);
      fail ();
    }
    catch (final IllegalArgumentException ex)
    {}

    final NonBlockingByteArrayInputStream bais = new NonBlockingByteArrayInputStream (buf);
    assertEquals (100, bais.available ());
    bais.read ();
    assertEquals (1, bais.skip (1));
    assertEquals (98, bais.available ());
    bais.read (new byte [9]);
    bais.read (new byte [0]);
    bais.read (new byte [91]);
    assertEquals (-1, bais.read ());
    assertEquals (0, bais.skip (10));

    try
    {
      bais.read ((byte []) null);
      bais.close ();
      fail ();
    }
    catch (final NullPointerException ex)
    {}
    try
    {
      bais.read ((byte []) null, 0, 10);
      bais.close ();
      fail ();
    }
    catch (final NullPointerException ex)
    {}
    final byte [] x = new byte [100];
    try
    {
      bais.read (x, -1, 1);
      bais.close ();
      fail ();
    }
    catch (final IllegalArgumentException ex)
    {}
    try
    {
      bais.read (x, 1, -1);
      bais.close ();
      fail ();
    }
    catch (final IllegalArgumentException ex)
    {}
    try
    {
      assertEquals (0, bais.read (x, 90, 20));
      bais.close ();
      fail ();
    }
    catch (final IllegalArgumentException ex)
    {}

    assertTrue (bais.markSupported ());
    bais.mark (0);
    bais.reset ();
  }

  @Test
  public void testSkipHuge ()
  {
    try (final NonBlockingByteArrayInputStream aIS = new NonBlockingByteArrayInputStream (new byte [] { 1, 2, 3, 4 }))
    {
      assertEquals (1, aIS.read ());
      // "position + n" would overflow
      assertEquals (3, aIS.skip (Long.MAX_VALUE));
      assertEquals (-1, aIS.read ());
      assertEquals (0, aIS.skip (Long.MAX_VALUE));
    }
  }

  @Test
  public void testReadAllBytes ()
  {
    final byte [] aSrc = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 };
    try (final NonBlockingByteArrayInputStream aIS = new NonBlockingByteArrayInputStream (aSrc, 2, 6))
    {
      assertEquals (2, aIS.read ());
      assertArrayEquals (new byte [] { 3, 4, 5, 6, 7 }, aIS.readAllBytes ());
      assertEquals (0, aIS.available ());
      assertEquals (0, aIS.readAllBytes ().length);
      assertEquals (-1, aIS.read ());
    }
  }

  @Test
  public void testReadNBytes ()
  {
    final byte [] aSrc = { 0, 1, 2, 3, 4 };
    try (final NonBlockingByteArrayInputStream aIS = new NonBlockingByteArrayInputStream (aSrc))
    {
      final byte [] aBuf = new byte [4];
      assertEquals (3, aIS.readNBytes (aBuf, 1, 3));
      assertArrayEquals (new byte [] { 0, 0, 1, 2 }, aBuf);
      assertEquals (2, aIS.readNBytes (aBuf, 0, 4));
      assertEquals (3, aBuf[0]);
      assertEquals (4, aBuf[1]);
      // End of stream returns 0 and not -1
      assertEquals (0, aIS.readNBytes (aBuf, 0, 4));
    }
  }

  @Test
  public void testTransferTo () throws IOException
  {
    // Larger than one transfer chunk of 128 KiB
    final byte [] aSrc = new byte [300 * 1024];
    ThreadLocalRandom.current ().nextBytes (aSrc);
    try (final NonBlockingByteArrayInputStream aIS = new NonBlockingByteArrayInputStream (aSrc, 7, aSrc.length - 10);
         final NonBlockingByteArrayOutputStream aOS = new NonBlockingByteArrayOutputStream ())
    {
      assertEquals (aSrc[7] & 0xff, aIS.read ());
      assertEquals (aSrc.length - 11, aIS.transferTo (aOS));
      assertEquals (aSrc.length - 11, aOS.size ());
      assertArrayEquals (Arrays.copyOfRange (aSrc, 8, aSrc.length - 3), aOS.toByteArray ());
      assertEquals (0, aIS.available ());
      assertEquals (0, aIS.transferTo (aOS));
    }
  }
}
