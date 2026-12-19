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
package com.helger.text.codepoint;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.WritableByteChannel;
import java.nio.charset.Charset;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.WillClose;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.base.io.nonblocking.NonBlockingByteArrayOutputStream;

/**
 * @author Apache Abdera
 */
@NotThreadSafe
public class CodepointIteratorReadableByteChannel extends CodepointIteratorByteBuffer
{
  @NonNull
  private static ByteBuffer _convert (@NonNull @WillClose final ReadableByteChannel aChannel) throws IOException
  {
    try (final NonBlockingByteArrayOutputStream aBAOS = new NonBlockingByteArrayOutputStream ();
         final WritableByteChannel aOutChannel = Channels.newChannel (aBAOS))
    {
      final ByteBuffer buf = ByteBuffer.allocate (1024);
      while (aChannel.read (buf) > 0)
      {
        buf.flip ();
        aOutChannel.write (buf);
      }
      return ByteBuffer.wrap (aBAOS.toByteArray ());
    }
  }

  /**
   * Constructor.
   *
   * @param aChannel
   *        The readable byte channel to iterate. Will be closed. May not be <code>null</code>.
   * @param aCharset
   *        The charset to decode the bytes. May not be <code>null</code>.
   * @throws IOException
   *         In case of an I/O error reading from the channel.
   */
  public CodepointIteratorReadableByteChannel (@NonNull @WillClose final ReadableByteChannel aChannel,
                                               @NonNull final Charset aCharset) throws IOException
  {
    super (_convert (aChannel), aCharset);
  }
}
