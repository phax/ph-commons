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

import java.nio.ByteBuffer;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.annotation.style.ReturnsMutableObject;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.io.iface.IHasInputStreamAndReader;
import com.helger.base.io.stream.ByteBufferInputStream;
import com.helger.base.tostring.ToStringGenerator;

/**
 * An {@link java.io.InputStream} provider based on a {@link java.nio.ByteBuffer}.
 *
 * @author Philip Helger
 */
@NotThreadSafe ("Hands out the mutable ByteBuffer passed in")
public class ByteBufferInputStreamProvider implements IHasInputStreamAndReader
{
  private final ByteBuffer m_aBuffer;

  /**
   * Constructor.
   *
   * @param aBuffer
   *        The byte buffer to use. May not be <code>null</code>.
   */
  public ByteBufferInputStreamProvider (@NonNull final ByteBuffer aBuffer)
  {
    m_aBuffer = ValueEnforcer.notNull (aBuffer, "Buffer");
  }

  /**
   * @return The byte buffer provided in the constructor. Never <code>null</code>.
   */
  @NonNull
  @ReturnsMutableObject
  public final ByteBuffer getByteBuffer ()
  {
    return m_aBuffer;
  }

  /** {@inheritDoc} */
  @NonNull
  public final ByteBufferInputStream getInputStream ()
  {
    return new ByteBufferInputStream (m_aBuffer);
  }

  /** {@inheritDoc} */
  public final boolean isReadMultiple ()
  {
    return true;
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (null).append ("Buffer", m_aBuffer).getToString ();
  }
}
