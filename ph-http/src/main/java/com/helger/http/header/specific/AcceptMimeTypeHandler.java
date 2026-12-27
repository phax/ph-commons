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
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.style.PresentForCodeCoverage;
import com.helger.base.log.LogEscapeHelper;
import com.helger.base.string.StringHelper;
import com.helger.http.header.QValue;
import com.helger.http.header.Rfc9110HeaderElement;
import com.helger.http.header.Rfc9110HeaderValueParser;
import com.helger.mime.EMimeContentType;
import com.helger.mime.IMimeType;
import com.helger.mime.MimeType;
import com.helger.mime.parse.MimeTypeParser;

/**
 * Handler for the request HTTP header field "Accept"
 *
 * @author Philip Helger
 */
@Immutable
public final class AcceptMimeTypeHandler
{
  /** Any MIME type */
  public static final IMimeType ANY_MIMETYPE = new MimeType (EMimeContentType._STAR, "*");

  private static final Logger LOGGER = LoggerFactory.getLogger (AcceptMimeTypeHandler.class);

  @PresentForCodeCoverage
  private static final AcceptMimeTypeHandler INSTANCE = new AcceptMimeTypeHandler ();

  private AcceptMimeTypeHandler ()
  {}

  /**
   * Parse the Accept HTTP header value and return a structured list.
   *
   * @param sAcceptMimeTypes
   *        The Accept header value. May be <code>null</code> or empty.
   * @return A non-<code>null</code> {@link AcceptMimeTypeList} containing the parsed MIME types. If
   *         the input is empty, all MIME types are accepted.
   */
  @NonNull
  public static AcceptMimeTypeList getAcceptMimeTypes (@Nullable final String sAcceptMimeTypes)
  {
    final AcceptMimeTypeList ret = new AcceptMimeTypeList ();
    if (StringHelper.isEmpty (sAcceptMimeTypes))
    {
      // No definition - access all
      ret.addMimeType (ANY_MIMETYPE, QValue.MAX_QUALITY);
    }
    else
    {
      // Empty list elements are ignored (RFC 9110, 5.6.1)
      for (final String sItem : Rfc9110HeaderValueParser.getListElements (sAcceptMimeTypes))
      {
        final Rfc9110HeaderElement aElement = Rfc9110HeaderValueParser.parseElement (sItem);
        if (!aElement.hasValue ())
          continue;

        final double dQuality = AcceptItemHelper.getQuality (aElement);

        // The parameters before the weight are media type parameters, the ones after it are
        // extension parameters (RFC 9110, 12.5.1)
        if (aElement.hasParameters () && aElement.getFirstParameterIndex (AcceptItemHelper.PARAM_QUALITY) != 0)
          LOGGER.warn ("Ignoring all contained MIME type parameter from '" + LogEscapeHelper.getEscaped (sItem) + "'!");

        final String sMimeType = aElement.getValue ();
        final IMimeType aMimeType = MimeTypeParser.safeParseMimeType (sMimeType);
        if (aMimeType != null)
        {
          // Cannot contain parameters, as they are part of the element parameters
          ret.addMimeType (aMimeType, dQuality);
        }
        else
          if ("*".equals (sMimeType))
            ret.addMimeType (ANY_MIMETYPE, dQuality);
          else
          {
            // Certain invalid MIME types occur often so they are manually
            // ignored
            if (!"xml/xml".equals (sMimeType))
            {
              LOGGER.warn ("Failed to parse Mime type '" +
                           LogEscapeHelper.getEscaped (sMimeType) +
                           "' as part of '" +
                           LogEscapeHelper.getEscaped (sAcceptMimeTypes) +
                           "'!");
            }
          }
      }
    }
    return ret;
  }
}
