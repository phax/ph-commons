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
package com.helger.io.stream;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.statistics.api.IMutableStatisticsHandlerCounter;
import com.helger.statistics.api.IMutableStatisticsHandlerSize;
import com.helger.statistics.impl.StatisticsManager;

/**
 * A special {@link FileInputStream} sub class that keeps track of all read bytes for the statistics
 * handler.
 *
 * @author Philip Helger
 */
@NotThreadSafe
public class CountingFileInputStream extends FileInputStream
{
  private static final IMutableStatisticsHandlerSize STATS_READ_SIZE = StatisticsManager.getSizeHandler (CountingFileInputStream.class.getName () +
                                                                                                         "$read.bytes");
  private static final IMutableStatisticsHandlerCounter STATS_READ_FILES = StatisticsManager.getCounterHandler (CountingFileInputStream.class.getName () +
                                                                                                                "$read.files");

  /**
   * Create a counting file input stream for the passed file.
   *
   * @param aFile
   *        The file to read from. May not be <code>null</code>.
   * @throws FileNotFoundException
   *         If the file does not exist.
   */
  public CountingFileInputStream (@NonNull final File aFile) throws FileNotFoundException
  {
    super (aFile);
    STATS_READ_FILES.increment ();
  }

  /**
   * Create a counting file input stream for the passed filename.
   *
   * @param sFilename
   *        The name of the file to read from. May not be <code>null</code>.
   * @throws FileNotFoundException
   *         If the file does not exist.
   */
  public CountingFileInputStream (@NonNull final String sFilename) throws FileNotFoundException
  {
    super (sFilename);
    STATS_READ_FILES.increment ();
  }

  @Override
  public int read () throws IOException
  {
    final int ret = super.read ();
    if (ret != -1)
      STATS_READ_SIZE.addSize (1L);
    return ret;
  }

  @Override
  public int read (final byte [] b) throws IOException
  {
    final int ret = super.read (b);
    if (ret > -1)
      STATS_READ_SIZE.addSize (ret);
    return ret;
  }

  @Override
  public int read (final byte [] b, final int nOffset, final int nLength) throws IOException
  {
    final int ret = super.read (b, nOffset, nLength);
    if (ret > -1)
      STATS_READ_SIZE.addSize (ret);
    return ret;
  }
}
