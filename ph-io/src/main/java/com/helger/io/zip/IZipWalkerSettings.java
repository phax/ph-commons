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
package com.helger.io.zip;

import com.helger.annotation.Nonnegative;

/**
 * Read-only API of the limits applied by the {@link ZipWalker} while walking a ZIP archive.
 *
 * @author Philip Helger
 * @since 12.9.4
 * @see ZipWalkerSettings
 */
public interface IZipWalkerSettings
{
  /**
   * @return The maximum nesting depth of archives inside an archive. 0 means that nested archives
   *         are not allowed.
   */
  @Nonnegative
  int getMaxNestingDepth ();

  /**
   * @return The maximum number of entries (files and directories), including all nested archives.
   *         Always &gt; 0.
   */
  @Nonnegative (zeroAllowed = false)
  int getMaxEntryCount ();

  /**
   * @return The maximum total uncompressed size in bytes of all entries that are not nested
   *         archives, including the entries of all nested archives. Always &gt; 0.
   */
  @Nonnegative (zeroAllowed = false)
  long getMaxTotalUncompressedBytes ();
}
