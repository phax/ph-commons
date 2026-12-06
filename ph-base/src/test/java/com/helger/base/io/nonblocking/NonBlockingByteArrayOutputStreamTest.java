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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ThreadLocalRandom;

import org.junit.Test;

/**
 * Test class for class {@link NonBlockingByteArrayOutputStream}.
 *
 * @author Philip Helger
 */
public final class NonBlockingByteArrayOutputStreamTest
{
  @Test
  public void testAll () throws IOException
  {
    try
    {
      new NonBlockingByteArrayOutputStream (-1).close ();
      fail ();
    }
    catch (final IllegalArgumentException ex)
    {}

    final NonBlockingByteArrayOutputStream b = new NonBlockingByteArrayOutputStream ();
    final byte [] buf = new byte [100];
    ThreadLocalRandom.current ().nextBytes (buf);
    try
    {
      b.write (null, 0, 10);
      b.close ();
      fail ();
    }
    catch (final NullPointerException ex)
    {}
    try
    {
      b.write (buf, -1, 100);
      b.close ();
      fail ();
    }
    catch (final IllegalArgumentException | ArrayIndexOutOfBoundsException ex)
    {}
    try
    {
      b.write (buf, 101, 100);
      b.close ();
      fail ();
    }
    catch (final IllegalArgumentException | ArrayIndexOutOfBoundsException ex)
    {}
    try
    {
      b.write (buf, 0, -1);
      b.close ();
      if (false)
        fail ();
    }
    catch (final IllegalArgumentException ex)
    {}
    try
    {
      b.write (buf, 90, 11);
      b.close ();
      fail ();
    }
    catch (final IllegalArgumentException | ArrayIndexOutOfBoundsException ex)
    {}

    b.write (buf);

    final NonBlockingByteArrayOutputStream baos = new NonBlockingByteArrayOutputStream ();
    b.writeTo (baos);

    try
    {
      b.writeTo (null);
      b.close ();
      fail ();
    }
    catch (final NullPointerException ex)
    {}
  }

  @Test
  public void testReadFromAndGetAsString () throws IOException
  {
    try (final NonBlockingByteArrayOutputStream aBAOS = new NonBlockingByteArrayOutputStream ())
    {
      // Read from an InputStream
      try (final NonBlockingByteArrayInputStream aBAIS = new NonBlockingByteArrayInputStream ("abc".getBytes (StandardCharsets.ISO_8859_1)))
      {
        aBAOS.readFrom (aBAIS);
      }
      assertEquals ("abc", aBAOS.getAsString (StandardCharsets.ISO_8859_1));
      assertEquals ("bc", aBAOS.getAsString (1, 2, StandardCharsets.ISO_8859_1));
      assertEquals (3, aBAOS.size ());
      assertFalse (aBAOS.isEmpty ());
      assertTrue (aBAOS.isNotEmpty ());
      assertNotNull (aBAOS.toString ());
    }
  }

  @Test
  public void testGrowFromEmptyBuffer ()
  {
    try (final NonBlockingByteArrayOutputStream aBAOS = new NonBlockingByteArrayOutputStream (0))
    {
      assertEquals (0, aBAOS.getBufferSize ());
      for (int i = 0; i < 1000; ++i)
        aBAOS.write (i);
      assertEquals (1000, aBAOS.size ());
      assertTrue (aBAOS.getBufferSize () >= 1000);
      for (int i = 0; i < 1000; ++i)
        assertEquals ((byte) i, aBAOS.getByteAt (i));

      aBAOS.writeBytes (new byte [] { 1, 2, 3 });
      aBAOS.write (new byte [5000], 0, 5000);
      assertEquals (6003, aBAOS.size ());
      assertEquals (3, aBAOS.getByteAt (1002));
      assertEquals (0, aBAOS.getByteAt (6002));
    }
  }

  @Test
  public void testReadFromWithEmptyBuffer () throws IOException
  {
    final byte [] aSrc = "Hello world".getBytes (StandardCharsets.ISO_8859_1);
    try (final NonBlockingByteArrayOutputStream aBAOS = new NonBlockingByteArrayOutputStream (0);
         final NonBlockingByteArrayInputStream aBAIS = new NonBlockingByteArrayInputStream (aSrc))
    {
      aBAOS.readFrom (aBAIS);
      assertEquals ("Hello world", aBAOS.getAsString (StandardCharsets.ISO_8859_1));
    }
  }

  @Test
  public void testGetAsStringOfsLenOutOfBounds ()
  {
    try (final NonBlockingByteArrayOutputStream aBAOS = new NonBlockingByteArrayOutputStream (100))
    {
      aBAOS.write ('a');
      aBAOS.write ('b');
      aBAOS.write ('c');
      assertEquals ("c", aBAOS.getAsString (2, 1, StandardCharsets.ISO_8859_1));
      assertEquals ("", aBAOS.getAsString (3, 0, StandardCharsets.ISO_8859_1));
      try
      {
        // Would read beyond the written bytes
        aBAOS.getAsString (2, 2, StandardCharsets.ISO_8859_1);
        fail ();
      }
      catch (final IllegalArgumentException ex)
      {
        // expected
      }
      try
      {
        aBAOS.getAsString (Integer.MAX_VALUE, 2, StandardCharsets.ISO_8859_1);
        fail ();
      }
      catch (final IllegalArgumentException ex)
      {
        // expected
      }
    }
  }
}
