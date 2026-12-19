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
import java.io.InputStream;
import java.nio.channels.Channels;
import java.nio.charset.Charset;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.WillClose;
import com.helger.annotation.concurrent.NotThreadSafe;

/**
 * @author Apache Abdera
 */
@NotThreadSafe
public class CodepointIteratorInputStream extends CodepointIteratorReadableByteChannel
{
  /**
   * Constructor.
   *
   * @param aIS
   *        The input stream to iterate. Will be closed. May not be <code>null</code>.
   * @param aCharset
   *        The charset to decode the bytes. May not be <code>null</code>.
   * @throws IOException
   *         In case of an I/O error reading from the stream.
   */
  public CodepointIteratorInputStream (@NonNull @WillClose final InputStream aIS,
                                       @NonNull final Charset aCharset) throws IOException
  {
    super (Channels.newChannel (aIS), aCharset);
  }
}
