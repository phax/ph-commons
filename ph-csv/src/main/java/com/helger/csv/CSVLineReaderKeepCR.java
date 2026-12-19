/*
 * Copyright 2005 Bytecode Pty Ltd.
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
package com.helger.csv;

import java.io.IOException;
import java.io.Reader;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.WillNotClose;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.base.enforce.ValueEnforcer;

/**
 * This class was created for issue #106 (https://sourceforge.net/p/opencsv/bugs/106/) where
 * carriage returns were being removed. This class allows the user to determine if they wish to keep
 * or remove them from the data being read.
 *
 * @author scott on 2/19/15.
 * @author Philip Helger
 */
@NotThreadSafe
public class CSVLineReaderKeepCR implements ICSVLineReader
{
  private final Reader m_aReader;

  /**
   * Constructor.
   *
   * @param aReader
   *        Reader that data will be read from. May not be <code>null</code>. Will not be closed in
   *        this class.
   */
  public CSVLineReaderKeepCR (@NonNull @WillNotClose final Reader aReader)
  {
    m_aReader = ValueEnforcer.notNull (aReader, "Reader");
  }

  /** {@inheritDoc} */
  @Nullable
  public String readLine () throws IOException
  {
    int c = m_aReader.read ();
    // Only the end of the input ends reading - an empty line is returned as an empty String, like
    // BufferedReader.readLine does. Otherwise reading stops at the first empty line, or inside a
    // quoted field with consecutive line breaks.
    if (c < 0)
      return null;

    final StringBuilder aSB = new StringBuilder (CCSV.INITIAL_STRING_SIZE);
    while (c > -1 && c != '\n')
    {
      aSB.append ((char) c);
      c = m_aReader.read ();
    }
    return aSB.toString ();
  }
}
