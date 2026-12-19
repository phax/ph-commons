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

import java.io.FilterWriter;
import java.io.Writer;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.WillCloseWhenClosed;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.tostring.ToStringGenerator;

/**
 * A wrapper around another {@link FilterWriter} to make the wrapped {@link Writer} accessible.
 *
 * @author Philip Helger
 */
@NotThreadSafe
public class WrappedWriter extends FilterWriter
{
  /**
   * @param aWrappedWriter
   *        The wrapped writer to use. May not be <code>null</code>.
   */
  public WrappedWriter (@NonNull @WillCloseWhenClosed final Writer aWrappedWriter)
  {
    super (ValueEnforcer.notNull (aWrappedWriter, "WrappedWriter"));
  }

  /**
   * @return The wrapped writer passed in the constructor. Never <code>null</code>.
   */
  @NonNull
  public final Writer getWrappedWriter ()
  {
    return out;
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).append ("WrappedWriter", out).getToString ();
  }
}
