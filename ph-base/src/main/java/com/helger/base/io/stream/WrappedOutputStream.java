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
package com.helger.base.io.stream;

import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.WillCloseWhenClosed;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.tostring.ToStringGenerator;

/**
 * A wrapper around another {@link FilterOutputStream} to make the wrapped {@link OutputStream}
 * accessible.
 *
 * @author Philip Helger
 */
@NotThreadSafe
public class WrappedOutputStream extends FilterOutputStream
{
  /**
   * @param aWrappedOS
   *        The output stream to be wrapped. May not be <code>null</code>.
   */
  public WrappedOutputStream (@NonNull @WillCloseWhenClosed final OutputStream aWrappedOS)
  {
    super (ValueEnforcer.notNull (aWrappedOS, "WrappedOutputStream"));
  }

  /**
   * @return The output stream provided in the constructor. Never <code>null</code>.
   */
  @NonNull
  public final OutputStream getWrappedOutputStream ()
  {
    return out;
  }

  @Override
  public void write (final byte @NonNull [] aBuf, final int nOfs, final int nLen) throws IOException
  {
    ValueEnforcer.isArrayOfsLen (aBuf, nOfs, nLen);
    out.write (aBuf, nOfs, nLen);
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).append ("WrappedOS", out).getToString ();
  }
}
