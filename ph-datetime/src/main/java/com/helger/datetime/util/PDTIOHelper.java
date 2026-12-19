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
package com.helger.datetime.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.style.PresentForCodeCoverage;
import com.helger.datetime.format.PDTToString;
import com.helger.datetime.helper.PDTFactory;

/**
 * Some date time specific routines especially helpful for IO.
 *
 * @author Philip Helger
 */
@Immutable
public final class PDTIOHelper
{
  /** Date pattern suitable for generic sorting */
  public static final String PATTERN_DATE = "uuuuMMdd";
  /** Time pattern suitable for generic sorting */
  public static final String PATTERN_TIME = "HHmmss";
  /** Date and time pattern suitable for generic sorting */
  public static final String PATTERN_DATETIME = PATTERN_DATE + '_' + PATTERN_TIME;

  @PresentForCodeCoverage
  private static final PDTIOHelper INSTANCE = new PDTIOHelper ();

  private PDTIOHelper ()
  {}

  /**
   * @return The current local date time formatted for usage in a file name. It uses the pattern
   *         <code>YYYYMMDD_HHMMSS</code>.
   */
  @NonNull
  public static String getCurrentLocalDateTimeForFilename ()
  {
    return getLocalDateTimeForFilename (PDTFactory.getCurrentLocalDateTime ());
  }

  /**
   * Get the passed local date time formatted suitable for a file name. It uses the pattern
   * <code>YYYYMMDD_HHMMSS</code>.
   *
   * @param aDT
   *        The local date time to be formatted. May not be <code>null</code>.
   * @return The formatted string.
   */
  @NonNull
  public static String getLocalDateTimeForFilename (@NonNull final LocalDateTime aDT)
  {
    return PDTToString.getAsString (PATTERN_DATETIME, aDT);
  }

  /**
   * @return The current date formatted for usage in a file name. It uses the pattern
   *         <code>YYYYMMDD</code>.
   */
  @NonNull
  public static String getCurrentDateForFilename ()
  {
    return getDateForFilename (PDTFactory.getCurrentLocalDate ());
  }

  /**
   * Get the passed date formatted suitable for a file name. It uses the pattern
   * <code>YYYYMMDD</code>.
   *
   * @param aLocalDate
   *        The date to be formatted. May not be <code>null</code>.
   * @return The formatted string.
   */
  @NonNull
  public static String getDateForFilename (@NonNull final LocalDate aLocalDate)
  {
    return PDTToString.getAsString (PATTERN_DATE, aLocalDate);
  }

  /**
   * @return The current time formatted for usage in a file name. It uses the pattern
   *         <code>HHMMSS</code>.
   */
  @NonNull
  public static String getCurrentTimeForFilename ()
  {
    return getTimeForFilename (PDTFactory.getCurrentLocalTime ());
  }

  /**
   * Get the passed time formatted suitable for a file name. It uses the pattern
   * <code>HHMMSS</code>.
   *
   * @param aLocalTime
   *        The time to be formatted. May not be <code>null</code>.
   * @return The formatted string.
   */
  @NonNull
  public static String getTimeForFilename (@NonNull final LocalTime aLocalTime)
  {
    return PDTToString.getAsString (PATTERN_TIME, aLocalTime);
  }
}
