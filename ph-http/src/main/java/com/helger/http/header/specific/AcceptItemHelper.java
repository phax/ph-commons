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
package com.helger.http.header.specific;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.concurrent.Immutable;
import com.helger.base.string.StringParser;
import com.helger.http.header.QValue;

/**
 * Common parsing of the items of the Accept* headers.
 */
@Immutable
final class AcceptItemHelper
{
  private AcceptItemHelper ()
  {}

  /**
   * @param aParts
   *        The ";" separated parts of an item. The first one is the value, the others are its
   *        parameters.
   * @return The value of the "q" parameter, wherever it is, or the maximum quality without one.
   */
  static double getQuality (@NonNull final String [] aParts)
  {
    for (int i = 1; i < aParts.length; ++i)
    {
      final String sParam = aParts[i].trim ();
      if (sParam.regionMatches (true, 0, "q=", 0, 2))
        return StringParser.parseDouble (sParam.substring (2), QValue.MAX_QUALITY);
    }
    return QValue.MAX_QUALITY;
  }
}
