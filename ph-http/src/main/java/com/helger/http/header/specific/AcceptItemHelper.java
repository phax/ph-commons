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
import com.helger.http.header.Rfc9110HeaderElement;

/**
 * Common parsing of the items of the Accept* headers.
 */
@Immutable
public final class AcceptItemHelper
{
  /** The name of the weight parameter (RFC 9110, 12.4.2) */
  static final String PARAM_QUALITY = "q";

  private AcceptItemHelper ()
  {}

  /**
   * @param aElement
   *        The parsed element of an Accept* header.
   * @return The value of the first "q" parameter (case-insensitive), wherever it is, or the maximum
   *         quality without one or with an invalid one.
   */
  public static double getQuality (@NonNull final Rfc9110HeaderElement aElement)
  {
    final String sQuality = aElement.getFirstParameterValue (PARAM_QUALITY);
    if (sQuality == null)
      return QValue.MAX_QUALITY;

    final double dQuality = StringParser.parseDouble (sQuality, QValue.MAX_QUALITY);
    // "NaN" is parsed as a double but cannot be compared
    return Double.isNaN (dQuality) ? QValue.MAX_QUALITY : dQuality;
  }
}
