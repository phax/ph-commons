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
package com.helger.base.io.streamprovider;

import java.nio.charset.Charset;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.base.io.EAppend;
import com.helger.base.io.iface.IHasOutputStreamAndWriter;
import com.helger.base.io.nonblocking.NonBlockingByteArrayOutputStream;
import com.helger.base.tostring.ToStringGenerator;

/**
 * An {@link java.io.OutputStream} provider based on a byte array.
 *
 * @author Philip Helger
 */
@NotThreadSafe ("Hands out the internal mutable output stream")
public class ByteArrayOutputStreamProvider implements IHasOutputStreamAndWriter
{
  private final NonBlockingByteArrayOutputStream m_aOS = new NonBlockingByteArrayOutputStream ();

  /**
   * Create a new empty instance.
   */
  public ByteArrayOutputStreamProvider ()
  {}

  /** {@inheritDoc} */
  @NonNull
  public final NonBlockingByteArrayOutputStream getOutputStream (@NonNull final EAppend eAppend)
  {
    if (eAppend.isTruncate ())
      m_aOS.reset ();
    return m_aOS;
  }

  /** {@inheritDoc} */
  public final boolean isWriteMultiple ()
  {
    return true;
  }

  /**
   * @return All bytes already written
   */
  @ReturnsMutableCopy
  public final byte @NonNull [] getBytes ()
  {
    return m_aOS.toByteArray ();
  }

  /**
   * @param aCharset
   *        The charset to use for converting the bytes to a String. May not be <code>null</code>.
   * @return All bytes already written as a String. Never <code>null</code>.
   */
  @NonNull
  public final String getAsString (@NonNull final Charset aCharset)
  {
    return m_aOS.getAsString (aCharset);
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).append ("Os", m_aOS).getToString ();
  }
}
