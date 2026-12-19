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

import java.io.Reader;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.WillNotClose;
import com.helger.annotation.concurrent.NotThreadSafe;

/**
 * A special {@link Reader} that does not close the stream. This is e.g. helpful for reading from
 * streams within a ZIP file.
 *
 * @author Philip Helger
 */
@NotThreadSafe
public class NonClosingReader extends WrappedReader
{
  /**
   * @param aSourceReader
   *        The reader to be wrapped. May not be <code>null</code>.
   */
  public NonClosingReader (@NonNull @WillNotClose final Reader aSourceReader)
  {
    super (aSourceReader);
  }

  @Override
  public void close ()
  {
    // do nothing
  }
}
