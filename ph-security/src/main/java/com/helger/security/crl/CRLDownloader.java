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
package com.helger.security.crl;

import java.security.cert.CRL;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.concurrent.ThreadSafe;
import com.helger.annotation.style.ReturnsMutableObject;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.timing.StopWatch;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.base.url.IURLDownloader;
import com.helger.url.protocol.EURLProtocol;

/**
 * A class for downloading CRL data. This class is as thread-safe as the used {@link IURLDownloader}
 *
 * @author Philip Helger
 * @since 11.2.0
 */
@ThreadSafe
public class CRLDownloader
{
  private static final Logger LOGGER = LoggerFactory.getLogger (CRLDownloader.class);

  private final IURLDownloader m_aURLDownloader;
  private final CRLAllowList m_aAllowList = new CRLAllowList ();

  /**
   * Use the system default URL downloader.
   */
  public CRLDownloader ()
  {
    this (IURLDownloader.createDefault ());
  }

  /**
   * Constructor using the provided URL downloader.
   *
   * @param aUrlDownloader
   *        The URL downloader to use. May not be <code>null</code>.
   */
  public CRLDownloader (@NonNull final IURLDownloader aUrlDownloader)
  {
    ValueEnforcer.notNull (aUrlDownloader, "UrlDownloader");
    m_aURLDownloader = aUrlDownloader;
  }

  /**
   * @return The internal URL downloader used. Never <code>null</code>.
   */
  @NonNull
  public final IURLDownloader getURLDownloader ()
  {
    return m_aURLDownloader;
  }

  /**
   * @return The mutable allow list that restricts which CRL URLs may be downloaded. By default the
   *         allow list is empty which means every HTTP/HTTPS URL is allowed (legacy behaviour). Add
   *         entries to opt in to URL filtering. Never <code>null</code>.
   * @since 12.2.4
   */
  @NonNull
  @ReturnsMutableObject
  public final CRLAllowList allowList ()
  {
    return m_aAllowList;
  }

  /**
   * Download a CRL from the provided URL. Only HTTP and HTTPS URLs are supported.
   *
   * @param sCRLURL
   *        The URL to download the CRL from. May not be <code>null</code>.
   * @return The downloaded and parsed CRL, or <code>null</code> if the download or parsing failed
   *         or if the URL protocol is not HTTP/HTTPS.
   */
  @Nullable
  public CRL downloadCRL (@NonNull final String sCRLURL)
  {
    if (EURLProtocol.HTTP.isUsedInURL (sCRLURL) || EURLProtocol.HTTPS.isUsedInURL (sCRLURL))
    {
      if (!m_aAllowList.isAllowed (sCRLURL))
      {
        LOGGER.warn ("Refused to download CRL from URL '" +
                     sCRLURL +
                     "' because it is not allowed by the configured CRLAllowList");
        return null;
      }

      // Try to download from remote URL
      LOGGER.info ("Downloading CRL from URL '" + sCRLURL + "'");
      final StopWatch aSW = StopWatch.createdStarted ();
      int nByteCount = 0;
      try
      {
        // Main download
        final byte [] aCRLBytes = getURLDownloader ().downloadURL (sCRLURL);
        if (aCRLBytes != null)
        {
          nByteCount = aCRLBytes.length;
          if (LOGGER.isDebugEnabled ())
            LOGGER.debug ("Finished downloading CRL and received " + nByteCount + " bytes");

          final CRL ret = CRLHelper.convertToCRL (aCRLBytes);
          if (LOGGER.isDebugEnabled ())
            LOGGER.debug ("Downloaded CRL is of type '" + ret.getType () + "'");
          return ret;
        }

        LOGGER.error ("Failed to download CRL from URL '" + sCRLURL + "' - null array returned");
      }
      catch (final Exception ex)
      {
        LOGGER.error ("Error downloading CRL from URL '" + sCRLURL + "'", ex);
      }
      finally
      {
        aSW.stop ();
        if (aSW.getMillis () > 1_000)
          LOGGER.warn ("Downloading the CRL from '" +
                       sCRLURL +
                       "' took " +
                       aSW.getMillis () +
                       " milliseconds for " +
                       nByteCount +
                       " bytes");
      }
    }
    else
    {
      LOGGER.warn ("Skipping CRL URL '" +
                   sCRLURL +
                   "' because the protocol is not supported - only HTTP and HTTPS are supported");
    }

    return null;
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (null).append ("URLDownloader", m_aURLDownloader)
                                       .append ("AllowList", m_aAllowList)
                                       .getToString ();
  }
}
